package hr.kvit.ui.groupdetail

import androidx.compose.runtime.Composable

@Composable
fun ExpensesTab(
    state: GroupDetailUiState,
    onEditExpense: (Long) -> Unit,
    onDeleteRequest: (ExpenseItem) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
) {
}
