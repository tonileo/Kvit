package hr.kvit.ui.grouplist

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.kvit.data.local.relation.GroupWithMemberCount
import hr.kvit.ui.components.EmptyState
import hr.kvit.ui.components.IconBadge
import hr.kvit.ui.components.KvitCard
import hr.kvit.ui.components.KvitTopBar
import hr.kvit.ui.theme.PillShape

@Composable
fun GroupListRoute(
    onNewGroup: () -> Unit,
    onGroupClick: (Long) -> Unit,
    onEditGroup: (Long) -> Unit,
    viewModel: GroupListViewModel = viewModel(factory = GroupListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GroupListScreen(
        state = state,
        onNewGroup = onNewGroup,
        onGroupClick = onGroupClick,
        onEditGroup = onEditGroup,
        onDeleteRequest = viewModel::onDeleteRequest,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteDismiss = viewModel::onDeleteDismiss,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupListScreen(
    state: GroupListUiState,
    onNewGroup: () -> Unit,
    onGroupClick: (Long) -> Unit,
    onEditGroup: (Long) -> Unit,
    onDeleteRequest: (GroupWithMemberCount) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
) {
    state.groupToDelete?.let { group ->
        AlertDialog(
            onDismissRequest = onDeleteDismiss,
            title = { Text("Obrisati grupu?") },
            text = { Text("Grupa \"${group.name}\" i svi njezini članovi i troškovi bit će trajno obrisani.") },
            confirmButton = {
                TextButton(onClick = onDeleteConfirm) { Text("Obriši") }
            },
            dismissButton = {
                TextButton(onClick = onDeleteDismiss) { Text("Odustani") }
            },
        )
    }
    Scaffold(
        topBar = { KvitTopBar(title = "Kvit", subtitle = "Moje grupe") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewGroup,
                shape = PillShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nova grupa") },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> Unit
                state.groups.isEmpty() -> EmptyState(
                    icon = Icons.Default.Group,
                    title = "Još nemaš nijednu grupu",
                    message = "Stvori prvu grupu i dodaj članove s kojima dijeliš troškove.",
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> GroupList(state.groups, onGroupClick, onEditGroup, onDeleteRequest)
            }
        }
    }
}

@Composable
private fun GroupList(
    groups: List<GroupWithMemberCount>,
    onGroupClick: (Long) -> Unit,
    onEditGroup: (Long) -> Unit,
    onDeleteRequest: (GroupWithMemberCount) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(groups, key = { it.id }) { group ->
            GroupCard(
                group = group,
                onClick = { onGroupClick(group.id) },
                onEdit = { onEditGroup(group.id) },
                onDelete = { onDeleteRequest(group) },
            )
        }
    }
}

@Composable
private fun GroupCard(
    group: GroupWithMemberCount,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    KvitCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(Icons.Default.Group)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(group.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    memberCountLabel(group.memberCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(group.currency, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Uredi grupu ${group.name}")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Obriši grupu ${group.name}")
            }
        }
    }
}

private fun memberCountLabel(count: Int): String {
    val mod10 = count % 10
    val mod100 = count % 100
    return when {
        mod10 == 1 && mod100 != 11 -> "$count član"
        else -> "$count članova"
    }
}
