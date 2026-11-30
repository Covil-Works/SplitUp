package com.covildev.splitup.friend.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.covildev.splitup.check.domain.GetOpenChecksForFriendUseCase
import com.covildev.splitup.friend.domain.AddFriendResult
import com.covildev.splitup.friend.domain.AddFriendUseCase
import com.covildev.splitup.friend.domain.AnalyzeFriendDeletionUseCase
import com.covildev.splitup.friend.domain.CreateFriendGroupUseCase
import com.covildev.splitup.friend.domain.DeleteFriendGroupUseCase
import com.covildev.splitup.friend.domain.Friend
import com.covildev.splitup.friend.domain.FriendDeletionStatus
import com.covildev.splitup.friend.domain.FriendGroup
import com.covildev.splitup.friend.domain.FriendRepository
import com.covildev.splitup.friend.domain.GetActiveFriendsWithoutUserUseCase
import com.covildev.splitup.friend.domain.GetFriendGroupsUseCase
import com.covildev.splitup.friend.domain.GetUserFriendUseCase
import com.covildev.splitup.friend.domain.HardDeleteFriendUseCase
import com.covildev.splitup.friend.domain.ReactivateAddFriendUseCase
import com.covildev.splitup.friend.domain.SaveFriendGroupResult
import com.covildev.splitup.friend.domain.SaveUserFriendUseCase
import com.covildev.splitup.friend.domain.SetFriendGroupsUseCase
import com.covildev.splitup.friend.domain.SoftDeleteFriendUseCase
import com.covildev.splitup.friend.domain.SoftDeleteFriendUseCaseResult
import com.covildev.splitup.friend.domain.UpdateFriendGroupUseCase
import com.covildev.splitup.friend.domain.UpdateFriendResult
import com.covildev.splitup.friend.domain.UpdateFriendUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class FriendViewModel @Inject constructor(
    private val getActiveFriendsWithoutUserUseCase: GetActiveFriendsWithoutUserUseCase,
    private val getUserFriendUseCase: GetUserFriendUseCase,
    private val saveUserFriendUseCase: SaveUserFriendUseCase,
    private val addFriendUseCase: AddFriendUseCase,
    private val softDeleteFriendUseCase: SoftDeleteFriendUseCase,
    private val reactivateFriendUseCase: ReactivateAddFriendUseCase,
    private val updateFriendUseCase: UpdateFriendUseCase,
    private val getOpenChecksForFriendUseCase: GetOpenChecksForFriendUseCase,
    private val analyzeFriendDeletionUseCase: AnalyzeFriendDeletionUseCase,
    private val hardDeleteFriendUseCase: HardDeleteFriendUseCase,
    private val getFriendGroupsUseCase: GetFriendGroupsUseCase,
    private val createFriendGroupUseCase: CreateFriendGroupUseCase,
    private val updateFriendGroupUseCase: UpdateFriendGroupUseCase,
    private val deleteFriendGroupUseCase: DeleteFriendGroupUseCase,
    private val setFriendGroupsUseCase: SetFriendGroupsUseCase,
    private val friendRepository: FriendRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendScreenState())
    val uiState: StateFlow<FriendScreenState> = _uiState.asStateFlow()

    private val _isUserFriendLoaded = MutableStateFlow(false)
    val isUserFriendLoaded: StateFlow<Boolean> = _isUserFriendLoaded.asStateFlow()

    init {
        Timber.i("FriendViewModel inicializada.")
        observeFriends()
        observeGroups()
    }

    private fun observeFriends() {
        getActiveFriendsWithoutUserUseCase()
            .onEach { friends ->
                _uiState.update { currentState ->
                    currentState.copy(friends = friends, isLoading = false)
                }
            }
            .launchIn(viewModelScope)

        getUserFriendUseCase()
            .onEach { userFriend ->
                _isUserFriendLoaded.value = true
                _uiState.update { currentState ->
                    currentState.copy(userFriend = userFriend)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeGroups() {
        getFriendGroupsUseCase()
            .onEach { groups ->
                _uiState.update { currentState ->
                    val validSelectedGroupId = currentState.selectedGroupId?.takeIf { selectedId ->
                        groups.any { it.id == selectedId }
                    }
                    currentState.copy(
                        groups = groups,
                        selectedGroupId = validSelectedGroupId
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onSelectGroupFilter(groupId: Int?) {
        _uiState.update { it.copy(selectedGroupId = groupId) }
    }

    fun onShowCreateGroupDialog() {
        _uiState.update { it.copy(dialogState = DialogState.CreateGroup, groupErrorMessage = null) }
    }

    fun onShowEditGroupDialog(group: FriendGroup) {
        _uiState.update { it.copy(dialogState = DialogState.EditGroup(group), groupErrorMessage = null) }
    }

    fun onShowDeleteGroupDialog(group: FriendGroup) {
        _uiState.update { it.copy(dialogState = DialogState.ConfirmDeleteGroup(group), groupErrorMessage = null) }
    }

    fun onCreateGroupConfirmed(name: String, memberIds: Set<Int>) {
        viewModelScope.launch {
            when (val result = createFriendGroupUseCase(name, memberIds)) {
                is SaveFriendGroupResult.Success -> {
                    _uiState.update { it.copy(dialogState = DialogState.Hidden, groupErrorMessage = null) }
                }

                is SaveFriendGroupResult.Error -> {
                    _uiState.update { it.copy(groupErrorMessage = result.message) }
                }
            }
        }
    }

    fun onUpdateGroupConfirmed(groupId: Int, name: String, memberIds: Set<Int>) {
        viewModelScope.launch {
            when (val result = updateFriendGroupUseCase(groupId, name, memberIds)) {
                is SaveFriendGroupResult.Success -> {
                    _uiState.update { it.copy(dialogState = DialogState.Hidden, groupErrorMessage = null) }
                }

                is SaveFriendGroupResult.Error -> {
                    _uiState.update { it.copy(groupErrorMessage = result.message) }
                }
            }
        }
    }

    fun onDeleteGroupConfirmed() {
        val group = (uiState.value.dialogState as? DialogState.ConfirmDeleteGroup)?.group ?: return
        onDialogDismiss()
        viewModelScope.launch {
            deleteFriendGroupUseCase(group.id)
        }
    }

    fun onAddFriend(name: String, groupIds: Set<Int> = emptySet()) {
        Timber.i("Evento 'onAddFriend' recebido com o nome: '$name'")
        viewModelScope.launch {
            when (val result = addFriendUseCase(name)) {
                is AddFriendResult.Success -> {
                    if (groupIds.isNotEmpty()) {
                        val inserted = friendRepository.findFriendByName(name.trim())
                        if (inserted != null) {
                            setFriendGroupsUseCase(inserted.id, groupIds)
                        }
                    }
                }

                is AddFriendResult.AlreadyExistsActive -> {
                    Timber.d("Amigo '${result.friend.name}' já existe ativo.")
                }

                is AddFriendResult.NeedsReactivation -> {
                    _uiState.update { it.copy(dialogState = DialogState.ConfirmReactivation(result.friend)) }
                }

                is AddFriendResult.Error -> {
                    Timber.e(result.exception, "Erro ao adicionar amigo.")
                }
            }
        }
    }

    fun onSaveUserFriend(name: String) {
        viewModelScope.launch {
            saveUserFriendUseCase(name)
        }
    }

    fun onDeleteTriggered(friend: Friend) {
        if (friend.isUser) return
        viewModelScope.launch {
            when (val status = analyzeFriendDeletionUseCase(friend.id)) {
                is FriendDeletionStatus.Blocked -> {
                    _uiState.update { it.copy(dialogState = DialogState.CannotDelete(friend, status.checkNames)) }
                }

                FriendDeletionStatus.RequiresSoftDelete -> {
                    _uiState.update { it.copy(dialogState = DialogState.ConfirmDeactivation(friend)) }
                }

                FriendDeletionStatus.SafeHardDelete -> {
                    _uiState.update { it.copy(dialogState = DialogState.ConfirmHardDelete(friend)) }
                }
            }
        }
    }

    fun onHardDeleteConfirmed() {
        val friendToDelete = (uiState.value.dialogState as? DialogState.ConfirmHardDelete)?.friend
        if (friendToDelete?.isUser == true) {
            onDialogDismiss()
            return
        }
        onDialogDismiss()
        if (friendToDelete != null) {
            viewModelScope.launch {
                hardDeleteFriendUseCase(friendToDelete.id)
            }
        }
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(dialogState = DialogState.Hidden, groupErrorMessage = null) }
    }

    fun onReactivationConfirmed() {
        val friendToReactivate = (uiState.value.dialogState as? DialogState.ConfirmReactivation)?.friend
        onDialogDismiss()
        if (friendToReactivate != null) {
            viewModelScope.launch {
                reactivateFriendUseCase(friendToReactivate)
            }
        }
    }

    fun onSoftDeleteConfirmed() {
        val friendToDelete = (uiState.value.dialogState as? DialogState.ConfirmDeactivation)?.friend
        if (friendToDelete?.isUser == true) {
            onDialogDismiss()
            return
        }
        onDialogDismiss()
        if (friendToDelete != null) {
            viewModelScope.launch {
                when (softDeleteFriendUseCase(friendToDelete.id)) {
                    is SoftDeleteFriendUseCaseResult.Success -> Timber.d("Soft delete concluído.")
                    is SoftDeleteFriendUseCaseResult.FriendNotFound -> Timber.w("Amigo não encontrado.")
                    is SoftDeleteFriendUseCaseResult.AlreadyInactive -> Timber.d("Amigo já inativo.")
                }
            }
        }
    }

    fun onEditTriggered(friend: Friend) {
        _uiState.update { it.copy(dialogState = DialogState.ShowEdit(friend)) }
    }

    fun onEditConfirmed(friend: Friend, newName: String, groupIds: Set<Int>? = null) {
        viewModelScope.launch {
            if (friend.isUser) {
                saveUserFriendUseCase(newName)
                onDialogDismiss()
            } else {
                when (val result = updateFriendUseCase(friend, newName)) {
                    is UpdateFriendResult.Success -> {
                        if (groupIds != null) {
                            setFriendGroupsUseCase(friend.id, groupIds)
                        }
                        onDialogDismiss()
                    }

                    is UpdateFriendResult.Error -> {
                        Timber.e(result.exception, "Falha ao atualizar o amigo ID ${friend.id}.")
                    }
                }
            }
        }
    }
}
