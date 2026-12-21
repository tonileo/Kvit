package hr.kvit.ui.groupdetail

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hr.kvit.data.local.AppDatabase
import hr.kvit.data.local.entity.ExpenseEntity
import hr.kvit.data.local.entity.GroupEntity
import hr.kvit.data.local.entity.PaidTransferEntity
import hr.kvit.data.repository.ExpenseRepository
import hr.kvit.data.repository.GroupRepository
import hr.kvit.data.repository.MemberRepository
import hr.kvit.data.repository.PaidTransferRepository
import hr.kvit.domain.calculateBalances
import hr.kvit.domain.simplifyDebts
import hr.kvit.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpenseItem(
    val expense: ExpenseEntity,
    val paidByName: String,
    val shareCount: Int,
)

data class BalanceItem(
    val memberId: Long,
    val name: String,
    val balanceCents: Long,
)

data class TransferItem(
    val fromName: String,
    val toName: String,
    val amountCents: Long,
    val fromMemberId: Long = 0,
    val toMemberId: Long = 0,
)

data class PaymentItem(
    val id: Long,
    val fromName: String,
    val toName: String,
    val amountCents: Long,
    val createdAt: Long,
)

data class GroupDetailUiState(
    val group: GroupEntity? = null,
    val expenses: List<ExpenseItem> = emptyList(),
    val balances: List<BalanceItem> = emptyList(),
    val transfers: List<TransferItem> = emptyList(),
    val payments: List<PaymentItem> = emptyList(),
    val isLoading: Boolean = true,
    val expenseToDelete: ExpenseItem? = null,
)

class GroupDetailViewModel(
    groupRepository: GroupRepository,
    memberRepository: MemberRepository,
    private val expenseRepository: ExpenseRepository,
    private val paidTransferRepository: PaidTransferRepository,
    private val groupId: Long,
) : ViewModel() {

    private val expenseToDelete = MutableStateFlow<ExpenseItem?>(null)

    val uiState: StateFlow<GroupDetailUiState> = combine(
        groupRepository.observeById(groupId),
        memberRepository.observeByGroup(groupId),
        expenseRepository.observeByGroup(groupId),
        expenseToDelete,
        paidTransferRepository.observeByGroup(groupId),
    ) { group, members, expenses, pending, payments ->
        val names = members.associate { it.id to it.name }
        val balanceByMember = calculateBalances(members.map { it.id }, expenses, payments)
        GroupDetailUiState(
            group = group,
            balances = members
                .map { BalanceItem(it.id, it.name, balanceByMember[it.id] ?: 0L) }
                .sortedByDescending { it.balanceCents },
            transfers = simplifyDebts(balanceByMember).map {
                TransferItem(
                    fromName = names[it.fromMemberId].orEmpty(),
                    toName = names[it.toMemberId].orEmpty(),
                    amountCents = it.amountCents,
                    fromMemberId = it.fromMemberId,
                    toMemberId = it.toMemberId,
                )
            },
            payments = payments.map {
                PaymentItem(
                    id = it.id,
                    fromName = names[it.fromMemberId].orEmpty(),
                    toName = names[it.toMemberId].orEmpty(),
                    amountCents = it.amountCents,
                    createdAt = it.createdAt,
                )
            },
            expenses = expenses.map {
                ExpenseItem(
                    expense = it.expense,
                    paidByName = names[it.expense.paidByMemberId].orEmpty(),
                    shareCount = it.shares.size,
                )
            },
            isLoading = false,
            expenseToDelete = pending,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GroupDetailUiState(),
    )

    fun onDeleteRequest(item: ExpenseItem) = expenseToDelete.update { item }

    fun onMarkPaid(item: TransferItem) {
        viewModelScope.launch {
            paidTransferRepository.add(
                PaidTransferEntity(
                    groupId = groupId,
                    fromMemberId = item.fromMemberId,
                    toMemberId = item.toMemberId,
                    amountCents = item.amountCents,
                )
            )
        }
    }

    fun onUndoPayment(item: PaymentItem) {
        viewModelScope.launch { paidTransferRepository.remove(item.id) }
    }

    fun onDeleteDismiss() = expenseToDelete.update { null }

    fun onDeleteConfirm() {
        val item = expenseToDelete.value ?: return
        expenseToDelete.update { null }
        viewModelScope.launch { expenseRepository.delete(item.expense) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val db = AppDatabase.getInstance(app)
                val groupId = checkNotNull(createSavedStateHandle().get<Long>(Screen.GroupDetail.ARG_GROUP_ID))
                GroupDetailViewModel(
                    GroupRepository(db),
                    MemberRepository(db.memberDao()),
                    ExpenseRepository(db.expenseDao()),
                    PaidTransferRepository(db.paidTransferDao()),
                    groupId,
                )
            }
        }
    }
}
