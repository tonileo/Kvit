package hr.kvit.ui.newgroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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

@Composable
fun NewGroupRoute(
    onBack: () -> Unit,
    viewModel: NewGroupViewModel = viewModel(factory = NewGroupViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }

    NewGroupScreen(
        state = state,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onCurrencyChange = viewModel::onCurrencyChange,
        onMemberInputChange = viewModel::onMemberInputChange,
        onAddMember = viewModel::addMember,
        onRemoveMember = viewModel::removeMember,
        onSave = viewModel::save,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewGroupScreen(
    state: NewGroupUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onMemberInputChange: (String) -> Unit,
    onAddMember: () -> Unit,
    onRemoveMember: (Int) -> Unit,
    onSave: () -> Unit,
) {
    Scaffold(
        topBar = {
            KvitTopBar(
                title = if (state.isEditing) "Uredi grupu" else "Nova grupa",
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text("Naziv grupe") },
                    shape = MaterialTheme.shapes.medium,
                    colors = kvitTextFieldColors(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel("Valuta")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SupportedCurrencies.forEach { currency ->
                            KvitFilterChip(
                                selected = state.currency == currency,
                                onClick = { onCurrencyChange(currency) },
                                label = currency,
                            )
                        }
                    }
                }
            }
            item {
                SectionLabel("Članovi")
            }
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = state.memberInput,
                        onValueChange = onMemberInputChange,
                        label = { Text("Ime člana") },
                        shape = MaterialTheme.shapes.medium,
                        colors = kvitTextFieldColors(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { onAddMember() }),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onAddMember,
                        enabled = state.memberInput.isNotBlank(),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Dodaj člana")
                    }
                }
            }
            itemsIndexed(state.members) { index, member ->
                KvitCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        InitialAvatar(member.name)
                        Text(
                            member.name,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                        )
                        IconButton(onClick = { onRemoveMember(index) }) {
                            Icon(Icons.Default.Close, contentDescription = "Ukloni ${member.name}")
                        }
                    }
                }
            }
            state.error?.let { error ->
                item {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                PillButton(
                    text = if (state.isEditing) "Spremi promjene" else "Spremi grupu",
                    onClick = onSave,
                    enabled = state.canSave,
                )
            }
        }
    }
}
