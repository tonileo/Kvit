package hr.kvit.ui.groupdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import hr.kvit.ui.format.buildSettlementText
import hr.kvit.ui.format.shareText
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import hr.kvit.ui.components.KvitTopBar
import hr.kvit.ui.theme.PillShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private enum class DetailTab(val title: String, val icon: ImageVector) {
    Expenses("Troškovi", Icons.Default.Receipt),
    Balance("Bilanca", Icons.Default.Balance),
    Settlement("Obračun", Icons.Default.Handshake),
}

@Composable
fun GroupDetailRoute(
    onBack: () -> Unit,
    onAddExpense: (Long) -> Unit,
    onEditExpense: (Long) -> Unit,
    viewModel: GroupDetailViewModel = viewModel(factory = GroupDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GroupDetailScreen(
        state = state,
        onBack = onBack,
        onAddExpense = { state.group?.let { onAddExpense(it.id) } },
        onEditExpense = onEditExpense,
        onDeleteRequest = viewModel::onDeleteRequest,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onMarkPaid = viewModel::onMarkPaid,
        onUndoPayment = viewModel::onUndoPayment,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    state: GroupDetailUiState,
    onBack: () -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (Long) -> Unit,
    onDeleteRequest: (ExpenseItem) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onMarkPaid: (TransferItem) -> Unit,
    onUndoPayment: (PaymentItem) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = DetailTab.entries
    val context = LocalContext.current

    Scaffold(
        topBar = {
            KvitTopBar(
                title = state.group?.name.orEmpty(),
                subtitle = state.group?.let { "${it.currency} · ${state.balances.size} čl." },
                onBack = onBack,
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.title, style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        ),
                    )
                }
            }
        },
        floatingActionButton = {
            if (tabs[selectedTab] == DetailTab.Expenses) {
                ExtendedFloatingActionButton(
                    onClick = onAddExpense,
                    shape = PillShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Trošak") },
                )
            } else if (tabs[selectedTab] == DetailTab.Settlement && state.transfers.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        val text = buildSettlementText(
                            groupName = state.group?.name.orEmpty(),
                            currency = state.group?.currency.orEmpty(),
                            transfers = state.transfers,
                        )
                        shareText(context, text)
                    },
                    shape = PillShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Default.Share, contentDescription = null) },
                    text = { Text("Podijeli") },
                )
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (tabs[selectedTab]) {
                    DetailTab.Expenses -> ExpensesTab(
                        state = state,
                        onEditExpense = onEditExpense,
                        onDeleteRequest = onDeleteRequest,
                        onDeleteConfirm = onDeleteConfirm,
                        onDeleteDismiss = onDeleteDismiss,
                    )
                    DetailTab.Balance -> BalanceTab(state = state)
                    DetailTab.Settlement -> SettlementTab(state = state, onMarkPaid = onMarkPaid, onUndoPayment = onUndoPayment)
                }
            }
        }
    }
}
