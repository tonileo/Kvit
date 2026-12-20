package hr.kvit.ui.groupdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private enum class DetailTab(val title: String) {
    Expenses("Troškovi"),
    Balance("Bilanca"),
    Settlement("Obračun"),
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
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = DetailTab.entries

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.group?.name.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Natrag")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddExpense) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj trošak")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, tab ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(tab.title) },
                    )
                }
            }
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
                    DetailTab.Settlement -> SettlementTab(state = state)
                }
            }
        }
    }
}
