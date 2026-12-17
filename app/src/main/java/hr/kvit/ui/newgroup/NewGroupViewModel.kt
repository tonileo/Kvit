package hr.kvit.ui.newgroup

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hr.kvit.data.local.AppDatabase
import hr.kvit.data.repository.GroupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val SupportedCurrencies = listOf("EUR", "USD", "GBP", "CHF")

data class NewGroupUiState(
    val name: String = "",
    val currency: String = SupportedCurrencies.first(),
    val memberInput: String = "",
    val members: List<String> = emptyList(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
) {
    val canSave: Boolean get() = name.isNotBlank() && members.isNotEmpty() && !isSaving
}

class NewGroupViewModel(private val repository: GroupRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(NewGroupUiState())
    val uiState: StateFlow<NewGroupUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }

    fun onCurrencyChange(value: String) = _uiState.update { it.copy(currency = value) }

    fun onMemberInputChange(value: String) = _uiState.update { it.copy(memberInput = value) }

    fun addMember() = _uiState.update { state ->
        val name = state.memberInput.trim()
        val duplicate = state.members.any { it.equals(name, ignoreCase = true) }
        if (name.isEmpty() || duplicate) state
        else state.copy(members = state.members + name, memberInput = "")
    }

    fun removeMember(index: Int) = _uiState.update { state ->
        state.copy(members = state.members.filterIndexed { i, _ -> i != index })
    }

    fun save() {
        val state = _uiState.value
        if (!state.canSave) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.createWithMembers(state.name.trim(), state.currency, state.members)
            _uiState.update { it.copy(isSaving = false, saved = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                NewGroupViewModel(GroupRepository(AppDatabase.getInstance(app)))
            }
        }
    }
}
