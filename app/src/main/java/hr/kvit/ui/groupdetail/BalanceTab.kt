package hr.kvit.ui.groupdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hr.kvit.ui.expenseform.formatCents

@Composable
fun BalanceTab(state: GroupDetailUiState) {
    val currency = state.group?.currency.orEmpty()

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.isLoading -> Unit
            state.balances.isEmpty() -> Text(
                "Nema članova u grupi.",
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
                textAlign = TextAlign.Center,
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.balances, key = { it.memberId }) { item ->
                    BalanceCard(item = item, currency = currency)
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(item: BalanceItem, currency: String) {
    val (label, color) = when {
        item.balanceCents > 0 -> "Treba dobiti" to PositiveColor
        item.balanceCents < 0 -> "Treba platiti" to MaterialTheme.colorScheme.error
        else -> "Kvit" to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val sign = if (item.balanceCents > 0) "+" else ""

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "$sign${formatCents(item.balanceCents)} $currency".trim(),
                style = MaterialTheme.typography.titleMedium,
                color = color,
            )
        }
    }
}

private val PositiveColor = Color(0xFF2E7D32)
