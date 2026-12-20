package hr.kvit.ui.expenseform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.kvit.ui.components.InitialAvatar
import hr.kvit.ui.components.KvitCard
import hr.kvit.ui.components.KvitFilterChip
import hr.kvit.ui.components.KvitTopBar
import hr.kvit.ui.components.PillButton
import hr.kvit.ui.components.SectionLabel
import hr.kvit.ui.components.kvitTextFieldColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ExpenseFormRoute(
    onBack: () -> Unit,
    viewModel: ExpenseFormViewModel = viewModel(factory = ExpenseFormViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }
    ExpenseFormScreen(
        state = state,
        onBack = onBack,
        onDescriptionChange = viewModel::onDescriptionChange,
        onAmountChange = viewModel::onAmountChange,
        onPaidByChange = viewModel::onPaidByChange,
        onParticipantToggle = viewModel::onParticipantToggle,
        onSplitModeChange = viewModel::onSplitModeChange,
        onManualShareChange = viewModel::onManualShareChange,
        onDateChange = viewModel::onDateChange,
        onSaveClick = viewModel::onSaveClick,
        onDeleteRequest = viewModel::onDeleteRequest,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteDismiss = viewModel::onDeleteDismiss,
    )
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ExpenseFormScreen(
    state: ExpenseFormUiState,
    onBack: () -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onPaidByChange: (Long) -> Unit,
    onParticipantToggle: (Long) -> Unit,
    onSplitModeChange: (SplitMode) -> Unit,
    onManualShareChange: (Long, String) -> Unit,
    onDateChange: (Long) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteRequest: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val errors = state.errors

    Scaffold(
        topBar = {
            KvitTopBar(
                title = if (state.isEditing) "Uredi trošak" else "Novi trošak",
                onBack = onBack,
                actions = {
                    if (state.isEditing) {
                        IconButton(onClick = onDeleteRequest) {
                            Icon(Icons.Default.Delete, contentDescription = "Obriši trošak")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = state.description,
                onValueChange = onDescriptionChange,
                label = { Text("Opis") },
                shape = MaterialTheme.shapes.medium,
                colors = kvitTextFieldColors(),
                isError = errors.description != null,
                supportingText = errors.description?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.amountInput,
                onValueChange = onAmountChange,
                label = { Text("Iznos") },
                shape = MaterialTheme.shapes.medium,
                colors = kvitTextFieldColors(),
                textStyle = MaterialTheme.typography.headlineSmall,
                isError = errors.amount != null,
                supportingText = errors.amount?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Tko je platio")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.members.forEach { member ->
                        KvitFilterChip(
                            selected = state.paidByMemberId == member.id,
                            onClick = { onPaidByChange(member.id) },
                            label = member.name,
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Podijeljeno među")
                KvitCard(modifier = Modifier.fillMaxWidth()) {
                    state.members.forEach { member ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = member.id in state.participantIds,
                                    role = Role.Checkbox,
                                    onValueChange = { onParticipantToggle(member.id) },
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Checkbox(checked = member.id in state.participantIds, onCheckedChange = null)
                            InitialAvatar(member.name, modifier = Modifier.padding(start = 12.dp))
                            Text(
                                member.name,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(start = 12.dp),
                            )
                        }
                    }
                }
                errors.participants?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Način podjele")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SplitMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = state.splitMode == mode,
                            onClick = { onSplitModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index, SplitMode.entries.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primary,
                                activeContentColor = MaterialTheme.colorScheme.onPrimary,
                                inactiveContainerColor = MaterialTheme.colorScheme.surface,
                                inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Text(if (mode == SplitMode.EQUAL) "Jednako" else "Ručno")
                        }
                    }
                }
                if (state.splitMode == SplitMode.MANUAL) {
                    state.members.filter { it.id in state.participantIds }.forEach { member ->
                        OutlinedTextField(
                            value = state.manualShareInputs[member.id].orEmpty(),
                            onValueChange = { onManualShareChange(member.id, it) },
                            label = { Text(member.name) },
                            shape = MaterialTheme.shapes.medium,
                            colors = kvitTextFieldColors(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = errors.manualShares != null,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    errors.manualShares?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            OutlinedTextField(
                value = formatDate(state.dateMillis),
                onValueChange = {},
                readOnly = true,
                label = { Text("Datum") },
                shape = MaterialTheme.shapes.medium,
                colors = kvitTextFieldColors(),
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Odaberi datum")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            PillButton(text = "Spremi trošak", onClick = onSaveClick, enabled = !state.isSaving)
        }
    }

    if (state.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = onDeleteDismiss,
            title = { Text("Obrisati trošak?") },
            text = { Text("Trošak i njegovi udjeli bit će trajno obrisani.") },
            confirmButton = { TextButton(onClick = onDeleteConfirm) { Text("Obriši") } },
            dismissButton = { TextButton(onClick = onDeleteDismiss) { Text("Odustani") } },
        )
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = state.dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let(onDateChange)
                    showDatePicker = false
                }) { Text("U redu") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Odustani") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

internal fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy.", Locale.getDefault())
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(millis))
