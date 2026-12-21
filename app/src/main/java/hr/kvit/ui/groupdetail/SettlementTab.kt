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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hr.kvit.ui.components.EmptyState
import hr.kvit.ui.components.InitialAvatar
import hr.kvit.ui.components.KvitCard
import hr.kvit.ui.expenseform.formatDate
import hr.kvit.ui.format.formatMoney
import hr.kvit.ui.theme.AmountStyle

@Composable
fun SettlementTab(
    state: GroupDetailUiState,
    onMarkPaid: (TransferItem) -> Unit,
    onUndoPayment: (PaymentItem) -> Unit,
) {
    val currency = state.group?.currency.orEmpty()

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.isLoading -> Unit
            state.transfers.isEmpty() && state.payments.isEmpty() -> EmptyState(
                icon = Icons.Default.Handshake,
                title = "Svi su kvit",
                message = "Nema dugovanja za podmiriti.",
                modifier = Modifier.align(Alignment.Center),
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (state.transfers.isEmpty()) {
                    item {
                        Text(
                            "Svi su kvit",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                }
                itemsIndexed(state.transfers) { _, item ->
                    TransferCard(item = item, currency = currency, onMarkPaid = { onMarkPaid(item) })
                }
                if (state.payments.isNotEmpty()) {
                    item {
                        Text(
                            "Uplate",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 14.dp, bottom = 2.dp),
                        )
                    }
                    items(state.payments, key = { it.id }) { payment ->
                        PaymentCard(payment = payment, currency = currency, onUndo = { onUndoPayment(payment) })
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentCard(payment: PaymentItem, currency: String, onUndo: () -> Unit) {
    KvitCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${payment.fromName} → ${payment.toName}", style = MaterialTheme.typography.titleMedium)
                Text(
                    formatDate(payment.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                formatMoney(payment.amountCents, currency),
                style = MaterialTheme.typography.titleMedium.merge(AmountStyle),
            )
            IconButton(onClick = onUndo) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Poništi uplatu")
            }
        }
    }
}

@Composable
private fun TransferCard(item: TransferItem, currency: String, onMarkPaid: () -> Unit) {
    KvitCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InitialAvatar(item.fromName)
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.padding(horizontal = 6.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            InitialAvatar(item.toName)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${item.fromName} → ${item.toName}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "treba uplatiti",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                formatMoney(item.amountCents, currency),
                style = MaterialTheme.typography.titleMedium.merge(AmountStyle),
            )
            Checkbox(checked = false, onCheckedChange = { onMarkPaid() })
        }
    }
}
