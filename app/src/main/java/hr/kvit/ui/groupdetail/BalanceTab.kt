package hr.kvit.ui.groupdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import hr.kvit.ui.components.EmptyState
import hr.kvit.ui.components.HeroCard
import hr.kvit.ui.components.InitialAvatar
import hr.kvit.ui.components.KvitCard
import hr.kvit.ui.format.formatMoney
import hr.kvit.ui.theme.AmountStyle
import hr.kvit.ui.theme.PillShape
import hr.kvit.ui.theme.kvitColors
import kotlin.math.abs

@Composable
fun BalanceTab(state: GroupDetailUiState) {
    val currency = state.group?.currency.orEmpty()
    val totalCents = state.expenses.sumOf { it.expense.amountCents }
    val perPersonCents = if (state.balances.isEmpty()) 0L else totalCents / state.balances.size
    val maxAbs = state.balances.maxOfOrNull { abs(it.balanceCents) }?.coerceAtLeast(1L) ?: 1L

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.isLoading -> Unit
            state.balances.isEmpty() -> EmptyState(
                icon = Icons.Default.Balance,
                title = "Nema članova",
                message = "U grupi nema članova za izračun bilance.",
                modifier = Modifier.align(Alignment.Center),
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    HeroCard(
                        label = "Ukupni troškovi",
                        value = formatMoney(totalCents, currency),
                        caption = "${formatMoney(perPersonCents, currency)} po osobi",
                    )
                }
                items(state.balances, key = { it.memberId }) { item ->
                    BalanceCard(item = item, currency = currency, maxAbs = maxAbs)
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(item: BalanceItem, currency: String, maxAbs: Long) {
    val extra = MaterialTheme.kvitColors
    val color = when {
        item.balanceCents > 0 -> extra.positive
        item.balanceCents < 0 -> extra.negative
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val sign = if (item.balanceCents > 0) "+" else ""
    val fraction = abs(item.balanceCents).toFloat() / maxAbs

    KvitCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InitialAvatar(item.name)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(PillShape)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(PillShape)
                            .background(color),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                sign + formatMoney(item.balanceCents, currency),
                style = MaterialTheme.typography.titleMedium.merge(AmountStyle),
                color = color,
            )
        }
    }
}
