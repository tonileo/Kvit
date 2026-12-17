package hr.kvit.ui.grouplist

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hr.kvit.data.local.AppDatabase
import hr.kvit.data.local.relation.GroupWithMemberCount
import hr.kvit.data.repository.GroupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GroupListUiState(
    val groups: List<GroupWithMemberCount> = emptyList(),
    val isLoading: Boolean = true,
    val groupToDelete: GroupWithMemberCount? = null,
)

class GroupListViewModel(private val repository: GroupRepository) : ViewModel() {

    private val groupToDelete = MutableStateFlow<GroupWithMemberCount?>(null)

    val uiState: StateFlow<GroupListUiState> = combine(
        repository.observeAllWithMemberCount(),
        groupToDelete,
    ) { groups, pending ->
        GroupListUiState(groups = groups, isLoading = false, groupToDelete = pending)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GroupListUiState(),
    )

    fun onDeleteRequest(group: GroupWithMemberCount) = groupToDelete.update { group }

    fun onDeleteDismiss() = groupToDelete.update { null }

    fun onDeleteConfirm() {
        val group = groupToDelete.value ?: return
        groupToDelete.update { null }
        viewModelScope.launch { repository.deleteById(group.id) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                GroupListViewModel(GroupRepository(AppDatabase.getInstance(app)))
            }
        }
    }
}
