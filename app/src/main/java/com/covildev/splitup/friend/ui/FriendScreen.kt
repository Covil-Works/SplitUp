package com.covildev.splitup.friend.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.covildev.splitup.Screen
import com.covildev.splitup.friend.domain.Friend
import com.covildev.splitup.friend.domain.FriendGroup
import com.covildev.splitup.ui.theme.SplitUpThemeDefaults

@Composable
fun FriendScreen(
    viewModel: FriendViewModel
) {
    val ext = SplitUpThemeDefaults.colors
    val fabInteractionSource = remember { MutableInteractionSource() }
    val isFabPressed by fabInteractionSource.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (isFabPressed) 0.94f else 1f,
        label = "friend_fab_scale"
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddFriendDialog by remember { mutableStateOf(false) }

    if (showAddFriendDialog) {
        AddFriendDialog(
            groups = uiState.groups,
            initialSelectedGroupIds = uiState.selectedGroupId?.let { setOf(it) }.orEmpty(),
            onDismiss = { showAddFriendDialog = false },
            onConfirm = { name, selectedGroupIds ->
                viewModel.onAddFriend(name, selectedGroupIds)
                showAddFriendDialog = false
            }
        )
    }

    // ViewModel-driven dialogs
    when (val dialogState = uiState.dialogState) {
        is DialogState.ConfirmDeactivation -> {
            DeletionConfirmationDialog(
                friendName = dialogState.friend.name,
                onConfirm = { viewModel.onSoftDeleteConfirmed() },
                onDismiss = { viewModel.onDialogDismiss() }
            )
        }

        is DialogState.ConfirmReactivation -> {
            ReactivationConfirmationDialog(
                friendName = dialogState.friend.name,
                onConfirm = { viewModel.onReactivationConfirmed() },
                onDismiss = { viewModel.onDialogDismiss() }
            )
        }

        is DialogState.ShowEdit -> {
            val initialGroups = if (dialogState.friend.isUser) {
                emptySet()
            } else {
                uiState.groupsForFriend(dialogState.friend.id).map { it.id }.toSet()
            }
            EditFriendDialog(
                friend = dialogState.friend,
                groups = uiState.groups,
                initialSelectedGroupIds = initialGroups,
                onConfirm = { newName, groupIds ->
                    viewModel.onEditConfirmed(dialogState.friend, newName, groupIds)
                },
                onDismiss = { viewModel.onDialogDismiss() }
            )
        }

        is DialogState.CannotDelete -> {
            CannotDeleteDialog(
                friendName = dialogState.friend.name,
                checkNames = dialogState.checkNames,
                onDismiss = { viewModel.onDialogDismiss() }
            )
        }

        is DialogState.ConfirmHardDelete -> {
            HardDeleteConfirmationDialog(
                friendName = dialogState.friend.name,
                onConfirm = { viewModel.onHardDeleteConfirmed() },
                onDismiss = { viewModel.onDialogDismiss() }
            )
        }

        is DialogState.CreateGroup -> {
            GroupEditorDialog(
                title = "Novo grupo",
                confirmLabel = "Criar",
                initialName = "",
                allFriends = uiState.friends,
                initialMemberIds = emptySet(),
                errorMessage = uiState.groupErrorMessage,
                onDismiss = { viewModel.onDialogDismiss() },
                onConfirm = { name, memberIds ->
                    viewModel.onCreateGroupConfirmed(name, memberIds)
                },
                onDelete = null
            )
        }

        is DialogState.EditGroup -> {
            GroupEditorDialog(
                title = "Editar grupo",
                confirmLabel = "Salvar",
                initialName = dialogState.group.name,
                allFriends = uiState.friends,
                initialMemberIds = dialogState.group.memberIds,
                errorMessage = uiState.groupErrorMessage,
                onDismiss = { viewModel.onDialogDismiss() },
                onConfirm = { name, memberIds ->
                    viewModel.onUpdateGroupConfirmed(dialogState.group.id, name, memberIds)
                },
                onDelete = { viewModel.onShowDeleteGroupDialog(dialogState.group) }
            )
        }

        is DialogState.ConfirmDeleteGroup -> {
            DeleteGroupConfirmationDialog(
                groupName = dialogState.group.name,
                onConfirm = { viewModel.onDeleteGroupConfirmed() },
                onDismiss = { viewModel.onDialogDismiss() }
            )
        }

        DialogState.Hidden -> Unit
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ext.primaryTextOnSurface)
            }
        } else {
            FriendList(
                modifier = Modifier.fillMaxSize(),
                userFriend = uiState.userFriend,
                friends = uiState.filteredFriends,
                allFriendsCount = uiState.friends.size,
                groups = uiState.groups,
                selectedGroupId = uiState.selectedGroupId,
                groupsForFriend = uiState::groupsForFriend,
                onSelectGroupFilter = viewModel::onSelectGroupFilter,
                onCreateGroupClick = viewModel::onShowCreateGroupDialog,
                onEditGroupClick = viewModel::onShowEditGroupDialog,
                onDeleteFriend = viewModel::onDeleteTriggered,
                onEditFriend = viewModel::onEditTriggered
            )
        }

        // FAB positioned 16dp above floating pill navbar (16 + 64 + 16 = 96dp)
        FloatingActionButton(
            onClick = { showAddFriendDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 96.dp)
                .scale(fabScale)
                .size(56.dp),
            interactionSource = fabInteractionSource,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 6.dp,
                pressedElevation = 8.dp
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Adicionar amigo",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun FriendList(
    modifier: Modifier = Modifier,
    userFriend: Friend?,
    friends: List<Friend>,
    allFriendsCount: Int,
    groups: List<FriendGroup>,
    selectedGroupId: Int?,
    groupsForFriend: (Int) -> List<FriendGroup>,
    onSelectGroupFilter: (Int?) -> Unit,
    onCreateGroupClick: () -> Unit,
    onEditGroupClick: (FriendGroup) -> Unit,
    onDeleteFriend: (Friend) -> Unit,
    onEditFriend: (Friend) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    var expandedFriendId by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 176.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "title") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                Icon(
                    imageVector = Screen.Friends.icon,
                    contentDescription = Screen.Friends.label,
                    tint = ext.primaryTextOnSurface,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = Screen.Friends.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (userFriend != null) {
            item(key = "user_friend_card") {
                UserFriendCard(
                    userFriend = userFriend,
                    onEditClick = { onEditFriend(userFriend) }
                )
            }
        }

        // Horizontal Friend Groups Filter Strip (DESIGN.md §4.4)
        item(key = "group_filter_strip") {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "filter_all") {
                    GroupFilterPill(
                        label = "Todos",
                        selected = selectedGroupId == null,
                        onClick = { onSelectGroupFilter(null) }
                    )
                }

                items(groups, key = { "group_chip_${it.id}" }) { group ->
                    val isSelected = selectedGroupId == group.id
                    GroupFilterPill(
                        label = group.name,
                        selected = isSelected,
                        onClick = { onSelectGroupFilter(if (isSelected) null else group.id) },
                        onEditClick = if (isSelected) {
                            { onEditGroupClick(group) }
                        } else null
                    )
                }

                item(key = "add_group_chip") {
                    Surface(
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, ext.primaryTextOnSurface),
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onCreateGroupClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Criar grupo",
                                tint = ext.primaryTextOnSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Grupo",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = ext.primaryTextOnSurface
                            )
                        }
                    }
                }
            }
        }

        if (friends.isEmpty()) {
            item(key = "empty_state") {
                val emptyTitle = if (selectedGroupId != null && allFriendsCount > 0) {
                    "Nenhum amigo neste grupo"
                } else {
                    "Nenhum amigo cadastrado"
                }
                val emptySubtitle = if (selectedGroupId != null && allFriendsCount > 0) {
                    "Toque no lápis no filtro do grupo para adicionar amigos"
                } else {
                    "Toque no + para adicionar um amigo"
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(1.dp, ext.surfaceCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = emptyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = emptySubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(friends, key = { friend -> friend.id }) { friend ->
                FriendListItem(
                    friend = friend,
                    friendGroups = groupsForFriend(friend.id),
                    isExpanded = expandedFriendId == friend.id,
                    onCardClick = {
                        expandedFriendId = if (expandedFriendId == friend.id) null else friend.id
                    },
                    onDeleteClick = onDeleteFriend,
                    onEditClick = onEditFriend
                )
            }
        }
    }
}

@Composable
private fun GroupFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)? = null
) {
    val ext = SplitUpThemeDefaults.colors
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else ext.surfaceCard,
        border = if (selected) null else BorderStroke(1.dp, ext.surfaceCardBorder),
        modifier = Modifier
            .height(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(
                start = 14.dp,
                end = if (onEditClick != null) 8.dp else 14.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (onEditClick != null) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable(onClick = onEditClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar grupo $label",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

/**
 * Owner Profile Card ("Você") — DESIGN.md §4.3:
 * - surfaceSelfCard with 1dp primary border
 * - Left: 40dp circular #5B4CCE badge with white Person icon
 * - Center: User name (16sp SemiBold) on top, "Você" directly below (13sp SemiBold, primaryTextOnSurface)
 * - Right: Edit pencil icon button. Never delete.
 */
@Composable
private fun UserFriendCard(
    userFriend: Friend,
    onEditClick: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.surfaceSelfCard,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Seu perfil",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = userFriend.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Você",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = ext.primaryTextOnSurface
                )
            }
            IconButton(
                onClick = onEditClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar seu nome",
                    tint = ext.primaryTextOnSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FriendListItem(
    friend: Friend,
    friendGroups: List<FriendGroup>,
    isExpanded: Boolean,
    onCardClick: () -> Unit,
    onDeleteClick: (Friend) -> Unit,
    onEditClick: (Friend) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.surfaceCard,
        border = BorderStroke(1.dp, ext.surfaceCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        text = friend.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    friendGroups.forEach { group ->
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .clip(RoundedCornerShape(6.dp))
                                .background(ext.groupTagBackground)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = ext.groupTagText
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Ações do amigo",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        onClick = { onEditClick(friend) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar amigo",
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Editar",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        onClick = { onDeleteClick(friend) },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Excluir amigo",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Excluir",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddFriendDialog(
    groups: List<FriendGroup>,
    initialSelectedGroupIds: Set<Int>,
    onDismiss: () -> Unit,
    onConfirm: (String, Set<Int>) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    var name by remember { mutableStateOf("") }
    var selectedGroupIds by remember { mutableStateOf(initialSelectedGroupIds) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text(text = "Novo amigo", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    )
                )

                if (groups.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Grupos (opcional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        groups.forEach { group ->
                            val selected = group.id in selectedGroupIds
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedGroupIds = if (selected) {
                                        selectedGroupIds - group.id
                                    } else {
                                        selectedGroupIds + group.id
                                    }
                                },
                                label = { Text(group.name) },
                                leadingIcon = if (selected) {
                                    { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, selectedGroupIds)
                    }
                },
                enabled = name.isNotBlank(),
                shape = CircleShape
            ) {
                Text("Adicionar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditFriendDialog(
    friend: Friend,
    groups: List<FriendGroup>,
    initialSelectedGroupIds: Set<Int>,
    onConfirm: (String, Set<Int>?) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    var name by remember { mutableStateOf(friend.name) }
    var selectedGroupIds by remember { mutableStateOf(initialSelectedGroupIds) }
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = {
            Text(
                text = if (friend.isUser) "Editar seu nome" else "Editar amigo",
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (friend.isUser) "Seu nome" else "Nome do amigo") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )

                if (!friend.isUser && groups.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Grupos (opcional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        groups.forEach { group ->
                            val selected = group.id in selectedGroupIds
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedGroupIds = if (selected) {
                                        selectedGroupIds - group.id
                                    } else {
                                        selectedGroupIds + group.id
                                    }
                                },
                                label = { Text(group.name) },
                                leadingIcon = if (selected) {
                                    { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("Cancelar")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, if (friend.isUser) null else selectedGroupIds)
                    }
                },
                enabled = name.isNotBlank(),
                shape = CircleShape
            ) {
                Text("Salvar")
            }
        }
    )
}

@Composable
private fun GroupEditorDialog(
    title: String,
    confirmLabel: String,
    initialName: String,
    allFriends: List<Friend>,
    initialMemberIds: Set<Int>,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (String, Set<Int>) -> Unit,
    onDelete: (() -> Unit)?
) {
    val ext = SplitUpThemeDefaults.colors
    var groupName by remember { mutableStateOf(initialName) }
    var selectedMemberIds by remember { mutableStateOf(initialMemberIds) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text(text = title, color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Nome do grupo") },
                    placeholder = { Text("Ex: Churrasco, Trabalho...") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg -> { Text(msg) } },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    )
                )

                if (allFriends.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Integrantes (opcional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        allFriends.forEach { friend ->
                            val checked = friend.id in selectedMemberIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedMemberIds = if (checked) {
                                            selectedMemberIds - friend.id
                                        } else {
                                            selectedMemberIds + friend.id
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        selectedMemberIds = if (isChecked) {
                                            selectedMemberIds + friend.id
                                        } else {
                                            selectedMemberIds - friend.id
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                                Text(
                                    text = friend.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (onDelete != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onDelete,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Excluir grupo",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Excluir grupo",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(groupName, selectedMemberIds) },
                enabled = groupName.isNotBlank(),
                shape = CircleShape
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun DeleteGroupConfirmationDialog(
    groupName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text("Excluir grupo?", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Text(
                text = "O grupo '$groupName' será removido. Os amigos do grupo continuarão cadastrados normalmente.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Excluir")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun DeletionConfirmationDialog(
    friendName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text("Confirmar exclusão?", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Text(
                "Você tem certeza que deseja apagar $friendName? Esse amigo não poderá ser adicionado em novas comandas.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("Cancelar")
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Apagar")
            }
        }
    )
}

@Composable
private fun ReactivationConfirmationDialog(
    friendName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text("Confirmar reativação?", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Text(
                "O amigo '$friendName' já existe mas está desativado. Deseja reativá-lo?",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("Não")
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, shape = CircleShape) {
                Text("Sim, reativar")
            }
        }
    )
}

@Composable
private fun CannotDeleteDialog(
    friendName: String,
    checkNames: List<String>,
    onDismiss: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text("Não é possível remover", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                Text(
                    "O amigo '$friendName' está nas seguintes comandas abertas:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                checkNames.forEach { name ->
                    Text(
                        "• $name",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Remova-o das comandas antes de excluir.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = CircleShape) { Text("Entendi") }
        }
    )
}

@Composable
private fun HardDeleteConfirmationDialog(
    friendName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text("Excluir permanentemente?", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Text(
                "Você tem certeza que deseja apagar $friendName? Esse amigo não poderá ser adicionado em novas comandas.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("Cancelar")
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Apagar")
            }
        }
    )
}
