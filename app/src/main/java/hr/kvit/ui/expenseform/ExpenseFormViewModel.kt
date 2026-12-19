package hr.kvit.ui.expenseform

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hr.kvit.data.local.AppDatabase
import hr.kvit.data.local.entity.MemberEntity
import hr.kvit.data.repository.MemberRepository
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
) {
    val errors: ExpenseFormErrors
        get() = if (showErrors) validateExpenseForm(this) else ExpenseFormErrors()
}

class ExpenseFormViewModel(
    private val memberRepository: MemberRepository,
    private val groupId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseFormUiState())
    val uiState: StateFlow<ExpenseFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val members = memberRepository.observeByGroup(groupId).first()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    members = members,
                    paidByMemberId = members.firstOrNull()?.id,
                    participantIds = members.map { m -> m.id }.toSet(),
                )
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
        if (validateExpenseForm(_uiState.value).hasErrors) return
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val groupId = checkNotNull(createSavedStateHandle().get<Long>(Screen.AddExpense.ARG_GROUP_ID))
                ExpenseFormViewModel(MemberRepository(AppDatabase.getInstance(app).memberDao()), groupId)
            }
        }
    }
}
