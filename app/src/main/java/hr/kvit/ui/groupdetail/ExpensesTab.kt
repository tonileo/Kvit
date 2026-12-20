package hr.kvit.ui.groupdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hr.kvit.ui.components.EmptyState
import hr.kvit.ui.components.IconBadge
import hr.kvit.ui.components.KvitCard
import hr.kvit.ui.format.formatMoney
import hr.kvit.ui.theme.AmountStyle
import hr.kvit.ui.expenseform.formatDate

@Composable
fun ExpensesTab(
    state: GroupDetailUiState,
    onEditExpense: (Long) -> Unit,
    onDeleteRequest: (ExpenseItem) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
) {
    val currency = state.group?.currency.orEmpty()

    state.expenseToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = onDeleteDismiss,
            title = { Text("Obrisati trošak?") },
            text = { Text("Trošak \"${item.expense.description}\" bit će trajno obrisan.") },
            confirmButton = { TextButton(onClick = onDeleteConfirm) { Text("Obriši") } },
            dismissButton = { TextButton(onClick = onDeleteDismiss) { Text("Odustani") } },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.isLoading -> Unit
            state.expenses.isEmpty() -> EmptyState(
                icon = Icons.Default.Receipt,
                title = "Još nema troškova",
                message = "Dodaj prvi trošak gumbom Trošak.",
                modifier = Modifier.align(Alignment.Center),
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.expenses, key = { it.expense.id }) { item ->
                    ExpenseCard(
                        item = item,
                        currency = currency,
                        onClick = { onEditExpense(item.expense.id) },
                        onDelete = { onDeleteRequest(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseCard(
    item: ExpenseItem,
    currency: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    KvitCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(Icons.Default.Receipt)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.expense.description, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${item.paidByName} je platio/la · ${formatDate(item.expense.date)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                formatMoney(item.expense.amountCents, currency),
                style = MaterialTheme.typography.titleSmall.merge(AmountStyle),
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Obriši trošak ${item.expense.description}")
            }
        }
    }
}
