package hr.kvit.ui.newgroup

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hr.kvit.data.local.AppDatabase
import hr.kvit.data.local.entity.GroupEntity
import hr.kvit.data.local.entity.MemberEntity
import hr.kvit.data.repository.GroupRepository
import hr.kvit.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val SupportedCurrencies = listOf("EUR", "USD", "GBP", "CHF")

data class MemberItem(val id: Long, val name: String)

data class NewGroupUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val name: String = "",
    val currency: String = SupportedCurrencies.first(),
    val memberInput: String = "",
    val members: List<MemberItem> = emptyList(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
) {
    val canSave: Boolean
        get() = name.isNotBlank() && members.isNotEmpty() && !isSaving && !isLoading
}

class NewGroupViewModel(
    private val repository: GroupRepository,
    private val groupId: Long?,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        NewGroupUiState(isEditing = groupId != null, isLoading = groupId != null),
    )
    val uiState: StateFlow<NewGroupUiState> = _uiState.asStateFlow()

    private var createdAt: Long = 0

    init {
        if (groupId != null) load(groupId)
    }

    private fun load(id: Long) {
        viewModelScope.launch {
            val group = repository.getById(id)
            if (group == null) {
                _uiState.update { it.copy(isLoading = false, saved = true) }
                return@launch
            }
            createdAt = group.createdAt
            val members = repository.getMembers(id).map { MemberItem(it.id, it.name) }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    name = group.name,
                    currency = group.currency,
                    members = members,
                )
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }

    fun onCurrencyChange(value: String) = _uiState.update { it.copy(currency = value) }

    fun onMemberInputChange(value: String) = _uiState.update { it.copy(memberInput = value) }

    fun addMember() = _uiState.update { state ->
        val name = state.memberInput.trim()
        val duplicate = state.members.any { it.name.equals(name, ignoreCase = true) }
        if (name.isEmpty() || duplicate) state
        else state.copy(members = state.members + MemberItem(0, name), memberInput = "")
    }

    fun removeMember(index: Int) = _uiState.update { state ->
        state.copy(members = state.members.filterIndexed { i, _ -> i != index }, error = null)
    }

    fun save() {
        val state = _uiState.value
        if (!state.canSave) return
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            if (groupId == null) {
                repository.createWithMembers(state.name.trim(), state.currency, state.members.map { it.name })
                _uiState.update { it.copy(isSaving = false, saved = true) }
            } else {
                val ok = repository.updateWithMembers(
                    GroupEntity(groupId, state.name.trim(), state.currency, createdAt),
                    state.members.map { MemberEntity(it.id, groupId, it.name) },
                )
                _uiState.update {
                    if (ok) it.copy(isSaving = false, saved = true)
                    else it.copy(
                        isSaving = false,
                        error = "Člana koji sudjeluje u troškovima nije moguće ukloniti.",
                    )
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val groupId = createSavedStateHandle().get<Long>(Screen.EditGroup.ARG_GROUP_ID)
                NewGroupViewModel(GroupRepository(AppDatabase.getInstance(app)), groupId)
            }
        }
    }
}
