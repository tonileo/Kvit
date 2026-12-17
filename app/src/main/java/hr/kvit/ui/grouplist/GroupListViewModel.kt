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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GroupListUiState(
    val groups: List<GroupWithMemberCount> = emptyList(),
    val isLoading: Boolean = true,
)

class GroupListViewModel(repository: GroupRepository) : ViewModel() {

    val uiState: StateFlow<GroupListUiState> = repository.observeAllWithMemberCount()
        .map { GroupListUiState(groups = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GroupListUiState(),
        )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                GroupListViewModel(GroupRepository(AppDatabase.getInstance(app)))
            }
        }
    }
}
