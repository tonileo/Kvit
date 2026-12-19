package hr.kvit.ui.expenseform

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hr.kvit.data.local.AppDatabase
import hr.kvit.data.local.entity.ExpenseEntity
import hr.kvit.data.local.entity.ExpenseShareEntity
import hr.kvit.data.local.entity.MemberEntity
import hr.kvit.data.repository.ExpenseRepository
import hr.kvit.data.repository.MemberRepository
import hr.kvit.domain.splitEqually
import hr.kvit.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset

enum class SplitMode { EQUAL, MANUAL }

data class ExpenseFormUiState(
    val isLoading: Boolean = true,
    val description: String = "",
    val amountInput: String = "",
    val members: List<MemberEntity> = emptyList(),
    val paidByMemberId: Long? = null,
    val participantIds: Set<Long> = emptySet(),
    val splitMode: SplitMode = SplitMode.EQUAL,
    val manualShareInputs: Map<Long, String> = emptyMap(),
    val dateMillis: Long = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    val showErrors: Boolean = false,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val isEditing: Boolean = false,
    val showDeleteDialog: Boolean = false,
) {
    val errors: ExpenseFormErrors
        get() = if (showErrors) validateExpenseForm(this) else ExpenseFormErrors()
}

class ExpenseFormViewModel(
    private val memberRepository: MemberRepository,
    private val expenseRepository: ExpenseRepository,
    private val groupId: Long,
    private val expenseId: Long?,
) : ViewModel() {

    private var existingExpense: ExpenseEntity? = null

    private val _uiState = MutableStateFlow(ExpenseFormUiState())
    val uiState: StateFlow<ExpenseFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val members = memberRepository.observeByGroup(groupId).first()
            val existing = expenseId?.let { expenseRepository.getById(it) }
            existingExpense = existing?.expense
            _uiState.update {
                if (existing == null) {
                    it.copy(
                        isLoading = false,
                        members = members,
                        paidByMemberId = members.firstOrNull()?.id,
                        participantIds = members.map { m -> m.id }.toSet(),
                    )
                } else {
                    val shares = existing.shares.associate { s -> s.memberId to s.shareCents }
                    it.copy(
                        isLoading = false,
                        members = members,
                        isEditing = true,
                        description = existing.expense.description,
                        amountInput = formatCents(existing.expense.amountCents),
                        paidByMemberId = existing.expense.paidByMemberId,
                        participantIds = shares.keys,
                        splitMode = resolveSplitMode(
                            existing.expense.amountCents,
                            existing.expense.paidByMemberId,
                            shares,
                        ),
                        manualShareInputs = shares.mapValues { (_, cents) -> formatCents(cents) },
                        dateMillis = existing.expense.date,
                    )
                }
            }
        }
    }

    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }

    fun onAmountChange(value: String) {
        if (isValidAmountInput(value)) {
            _uiState.update { it.copy(amountInput = value) }
        }
    }

    fun onSplitModeChange(mode: SplitMode) = _uiState.update { it.copy(splitMode = mode) }

    fun onManualShareChange(memberId: Long, value: String) {
        if (isValidAmountInput(value)) {
            _uiState.update { it.copy(manualShareInputs = it.manualShareInputs + (memberId to value)) }
        }
    }

    private fun isValidAmountInput(value: String): Boolean =
        value.all { it.isDigit() || it == ',' || it == '.' } && value.count { it == ',' || it == '.' } <= 1

    fun onPaidByChange(memberId: Long) = _uiState.update { it.copy(paidByMemberId = memberId) }

    fun onParticipantToggle(memberId: Long) = _uiState.update {
        val updated = if (memberId in it.participantIds) it.participantIds - memberId else it.participantIds + memberId
        it.copy(participantIds = updated)
    }

    fun onDateChange(millis: Long) = _uiState.update { it.copy(dateMillis = millis) }

    fun onSaveClick() {
        _uiState.update { it.copy(showErrors = true) }
        val state = _uiState.value
        if (state.isSaving || validateExpenseForm(state).hasErrors) return

        val amountCents = parseAmountToCents(state.amountInput) ?: return
        val payerId = state.paidByMemberId ?: return
        val shares = calculateShares(state, amountCents, payerId)

        val expense = ExpenseEntity(
            id = existingExpense?.id ?: 0,
            groupId = groupId,
            description = state.description.trim(),
            amountCents = amountCents,
            paidByMemberId = payerId,
            date = state.dateMillis,
        )
        val shareEntities = shares.map { (memberId, cents) ->
            ExpenseShareEntity(expenseId = 0, memberId = memberId, shareCents = cents)
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            if (existingExpense != null) {
                expenseRepository.update(expense, shareEntities)
            } else {
                expenseRepository.add(expense, shareEntities)
            }
            _uiState.update { it.copy(isSaving = false, saved = true) }
        }
    }

    fun onDeleteRequest() = _uiState.update { it.copy(showDeleteDialog = true) }

    fun onDeleteDismiss() = _uiState.update { it.copy(showDeleteDialog = false) }

    fun onDeleteConfirm() {
        val expense = existingExpense ?: return
        _uiState.update { it.copy(showDeleteDialog = false, isSaving = true) }
        viewModelScope.launch {
            expenseRepository.delete(expense)
            _uiState.update { it.copy(isSaving = false, saved = true) }
        }
    }

    private fun calculateShares(state: ExpenseFormUiState, amountCents: Long, payerId: Long): Map<Long, Long> =
        when (state.splitMode) {
            SplitMode.EQUAL -> splitEqually(amountCents, state.participantIds.toList(), payerId)
            SplitMode.MANUAL -> state.participantIds.associateWith { id ->
                state.manualShareInputs[id]?.takeIf { it.isNotBlank() }?.let(::parseAmountToCents) ?: 0L
            }
        }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val handle = createSavedStateHandle()
                val groupId = checkNotNull(handle.get<Long>(Screen.AddExpense.ARG_GROUP_ID))
                val expenseId = handle.get<Long>(Screen.EditExpense.ARG_EXPENSE_ID)
                val db = AppDatabase.getInstance(app)
                ExpenseFormViewModel(
                    MemberRepository(db.memberDao()),
                    ExpenseRepository(db.expenseDao()),
                    groupId,
                    expenseId,
                )
            }
        }
    }
}
