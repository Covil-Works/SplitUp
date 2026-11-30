package com.covildev.splitup.check.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.covildev.splitup.check.domain.ItemWithSharers
import com.covildev.splitup.common.utils.CurrencyUtils
import com.covildev.splitup.friend.domain.Friend
import com.covildev.splitup.friend.domain.FriendGroup
import com.covildev.splitup.ui.theme.SplitUpThemeDefaults
import com.covildev.splitup.ui.theme.tabular
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckDetailScreen(
    viewModel: CheckDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.showCloseCheckDialog) {
        CloseCheckConfirmationDialog(
            onConfirm = { viewModel.onCloseCheckConfirmed() },
            onDismiss = { viewModel.onDismissCloseCheckDialog() }
        )
    }

    uiState.infoDialogMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.onDismissInfoDialog() },
            containerColor = ext.surfaceCard,
            title = { Text("Atenção", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(onClick = { viewModel.onDismissInfoDialog() }, shape = CircleShape) {
                    Text("Ok")
                }
            }
        )
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                CheckDetailUiEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    if (uiState.showEditNameDialog && uiState.check != null) {
        EditCheckNameDialog(
            currentName = uiState.check!!.name,
            onConfirm = { newName ->
                viewModel.onNameChanged(newName)
                viewModel.onDismissEditNameDialog()
            },
            onDismiss = { viewModel.onDismissEditNameDialog() }
        )
    }

    if (uiState.showBottomSheet) {
        SelectFriendsBottomSheet(
            availableFriends = uiState.availableFriends,
            allActiveFriends = uiState.allActiveFriends,
            participants = uiState.participants,
            groups = uiState.friendGroups,
            onDismiss = { viewModel.onDismissBottomSheet() },
            onSelectFriend = { friendId -> viewModel.onSelectAvailableFriend(friendId) },
            onAddGroup = { groupId -> viewModel.onAddGroupToCheck(groupId) },
            onConfirm = { viewModel.onDismissBottomSheet() },
            onAddNewFriend = { name -> viewModel.onAddFriendFromBottomSheet(name) }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ext.primaryTextOnSurface)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // --- SEÇÃO 1: Participantes ---
                item(key = "participants_section") {
                    ParticipantsSection(
                        participants = uiState.participants,
                        onAddClicked = { viewModel.onAddFriendsClicked() },
                        onRemoveParticipant = { id -> viewModel.onRemoveParticipant(id) }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }

                // --- SEÇÃO 2: Novo Item ---
                item(key = "add_item_section") {
                    AddItemSection(
                        name = uiState.newItemName,
                        quantity = uiState.newItemQuantity,
                        value = uiState.newItemValue,
                        onNameChange = { viewModel.onNewItemNameChanged(it) },
                        onQuantityChange = { viewModel.onNewItemQuantityChanged(it) },
                        onValueChange = { viewModel.onNewItemValueChanged(it) }
                    )
                }

                // --- SEÇÃO 3: Quem divide? ---
                item(key = "item_participants_section") {
                    ItemParticipantsSection(
                        allParticipants = uiState.participants,
                        selectedIds = uiState.selectedFriendIdsForItem,
                        isAllSelected = uiState.isAllSelected,
                        onToggleFriend = { viewModel.onToggleFriendSelection(it) },
                        onRemoveAll = { viewModel.onRemoveAllSelection() }
                    )
                }

                // --- SEÇÃO 4: Botão Adicionar Item ---
                item(key = "add_item_button") {
                    val hasParticipants = uiState.participants.isNotEmpty()
                    val isSelectionValid =
                        (uiState.isAllSelected && hasParticipants) || uiState.selectedFriendIdsForItem.isNotEmpty()
                    val isFormValid =
                        uiState.newItemName.isNotBlank() && uiState.newItemValue.isNotBlank() && isSelectionValid

                    AddItemButton(
                        isEnabled = isFormValid,
                        onAddClicked = { viewModel.onAddItemClicked() }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }

                // --- SEÇÃO 5: Seletor de Visualização ---
                item(key = "view_mode_selector") {
                    CheckViewModeSelector(
                        currentMode = uiState.viewMode,
                        onModeSelected = { viewModel.onChangeViewMode(it) }
                    )
                }

                // --- SEÇÃO 6: Lista Dinâmica ---
                when (uiState.viewMode) {
                    CheckViewMode.ByFriend -> {
                        if (uiState.participants.isEmpty()) {
                            item(key = "empty_friends_split") {
                                Text(
                                    text = "Adicione amigos para ver a divisão.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        } else {
                            items(uiState.participants, key = { "friend_total_${it.id}" }) { friend ->
                                val isExpanded = uiState.expandedFriendId == friend.id
                                val owedItems = if (isExpanded) uiState.expandedFriendOwedItems else emptyList()

                                ExpandableFriendTotalCard(
                                    friend = friend,
                                    totalInCents = uiState.friendTotals[friend.id] ?: 0L,
                                    isExpanded = isExpanded,
                                    owedItems = owedItems,
                                    onClickExpand = { viewModel.onFriendTotalClicked(friend.id) }
                                )
                            }
                        }
                    }

                    CheckViewMode.ByItem -> {
                        if (uiState.itemsWithSharers.isEmpty()) {
                            item(key = "empty_items_split") {
                                Text(
                                    text = "Adicione itens para ver a divisão.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        } else {
                            items(uiState.itemsWithSharers, key = { "item_card_${it.item.id}" }) { itemWithSharers ->
                                val isExpanded = uiState.expandedItemId == itemWithSharers.item.id
                                val isEditing = isExpanded && uiState.isEditing

                                ExpandableItemCard(
                                    itemWithSharers = itemWithSharers,
                                    isExpanded = isExpanded,
                                    isEditing = isEditing,
                                    editingName = uiState.editingName,
                                    editingQuantity = uiState.editingQuantity,
                                    editingValue = uiState.editingValue,
                                    editingSharers = uiState.editingSharers,
                                    allParticipants = uiState.participants,
                                    onClickExpand = { viewModel.onExpandItem(itemWithSharers.item.id) },
                                    onStartEdit = { viewModel.onStartEditItem(itemWithSharers) },
                                    onCancelEdit = { viewModel.onCancelEdit() },
                                    onNameChange = { viewModel.onEditNameChange(it) },
                                    onQuantityChange = { viewModel.onEditQuantityChange(it) },
                                    onValueChange = { viewModel.onEditValueChange(it) },
                                    onToggleFriend = { viewModel.onEditToggleFriend(it) },
                                    onSaveClick = { viewModel.onSaveEditClicked() },
                                    onDeleteClick = { viewModel.onDeleteEditClicked() }
                                )
                            }
                        }
                    }
                }

                // --- SEÇÃO 7: Rodapé Total e Fechar Comanda ---
                if (uiState.items.isNotEmpty()) {
                    item(key = "footer_total") {
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(16.dp))

                        val total = uiState.checkTotal
                        val totalWithTip = (total * 1.1).toLong()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = CurrencyUtils.formatBrl(total),
                                    style = MaterialTheme.typography.headlineMedium.tabular(),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "ou ${CurrencyUtils.formatBrl(totalWithTip)} com 10%",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = { viewModel.onCloseCheckClicked() },
                                shape = CircleShape,
                                modifier = Modifier.height(44.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(
                                    text = "Fechar Comanda",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SelectFriendsBottomSheet(
    availableFriends: List<Friend>,
    allActiveFriends: List<Friend>,
    participants: List<Friend>,
    groups: List<FriendGroup>,
    onDismiss: () -> Unit,
    onSelectFriend: (Int) -> Unit,
    onAddGroup: (Int) -> Unit,
    onConfirm: () -> Unit,
    onAddNewFriend: (String) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val minSheetHeight = configuration.screenHeightDp.dp * 0.35f
    val maxSheetHeight = configuration.screenHeightDp.dp * 0.82f

    var selectedGroupFilterId by remember { mutableStateOf<Int?>(null) }
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var bumpingFriendId by remember { mutableStateOf<Int?>(null) }
    var checkedFriendIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var collapsingFriendIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    val participantIds = remember(participants) { participants.map { it.id }.toSet() }
    val activeFriendsById = remember(allActiveFriends) { allActiveFriends.associateBy { it.id } }

    val visibleGroups = remember(groups, selectedGroupFilterId) {
        if (selectedGroupFilterId == null) {
            groups
        } else {
            groups.filter { it.id == selectedGroupFilterId }
        }
    }

    val visibleAvailableFriends = remember(availableFriends, groups, selectedGroupFilterId) {
        val groupId = selectedGroupFilterId ?: return@remember availableFriends
        val group = groups.find { it.id == groupId } ?: return@remember availableFriends
        availableFriends.filter { it.id in group.memberIds }
    }

    if (showAddFriendDialog) {
        AddFriendBottomSheetDialog(
            onDismiss = { showAddFriendDialog = false },
            onConfirm = { name ->
                onAddNewFriend(name)
                showAddFriendDialog = false
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.drawerSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = ext.floatingNavBorder)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minSheetHeight, max = maxSheetHeight)
                .padding(horizontal = 16.dp)
        ) {
            // Header: Title + Confirmar pill button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Selecionar amigos",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(
                    onClick = onConfirm,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text("Confirmar", style = MaterialTheme.typography.labelLarge)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Horizontal group filter chips
            if (groups.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "sheet_filter_all") {
                        SheetFilterChip(
                            label = "Todos",
                            selected = selectedGroupFilterId == null,
                            onClick = { selectedGroupFilterId = null }
                        )
                    }
                    items(groups, key = { "sheet_filter_${it.id}" }) { group ->
                        val isSelected = selectedGroupFilterId == group.id
                        SheetFilterChip(
                            label = group.name,
                            selected = isSelected,
                            onClick = {
                                selectedGroupFilterId = if (isSelected) null else group.id
                            }
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                // GRUPOS quick-add section
                if (visibleGroups.isNotEmpty()) {
                    item(key = "sheet_groups_header") {
                        Text(
                            text = "GRUPOS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                        )
                    }

                    items(visibleGroups, key = { "sheet_group_card_${it.id}" }) { group ->
                        val activeMembers = group.memberIds.mapNotNull { activeFriendsById[it] }
                        val remainingToAdd = activeMembers.filter { it.id !in participantIds }
                        val hasRemaining = remainingToAdd.isNotEmpty()
                        val memberNames = activeMembers.joinToString(", ") { it.name }
                        val subtitle = if (activeMembers.isEmpty()) {
                            "Nenhum amigo no grupo"
                        } else {
                            val countText = if (activeMembers.size == 1) "1 amigo" else "${activeMembers.size} amigos"
                            "$countText · $memberNames"
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (hasRemaining) ext.surfaceSelfCard else ext.surfaceCard,
                            border = BorderStroke(
                                1.dp,
                                if (hasRemaining) MaterialTheme.colorScheme.primary else ext.surfaceCardBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = ext.primaryTextOnSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = group.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (hasRemaining) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { onAddGroup(group.id) }
                                    ) {
                                        Text(
                                            text = "+ Grupo",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = ext.surfaceCardElevated
                                    ) {
                                        Text(
                                            text = if (activeMembers.isEmpty()) "Vazio" else "Na comanda",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "sheet_spacer_after_groups") {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                // AMIGOS individual section
                item(key = "sheet_friends_header") {
                    Text(
                        text = "AMIGOS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                if (visibleAvailableFriends.isEmpty()) {
                    item(key = "sheet_empty_friends") {
                        Text(
                            text = "Nenhum amigo disponível para adicionar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                } else {
                    items(visibleAvailableFriends, key = { "sheet_friend_${it.id}" }) { friend ->
                        val isBumping = bumpingFriendId == friend.id
                        val isChecked = friend.id in checkedFriendIds
                        val isCollapsing = friend.id in collapsingFriendIds
                        val friendGroupTags = groups.filter { friend.id in it.memberIds }
                        val scale by animateFloatAsState(
                            targetValue = if (isBumping) 1.025f else 1f,
                            animationSpec = tween(durationMillis = 120),
                            label = "friend_card_scale"
                        )

                        AnimatedVisibility(
                            visible = !isCollapsing,
                            exit = shrinkVertically(animationSpec = tween(200)) +
                                shrinkHorizontally(animationSpec = tween(200)) +
                                fadeOut(animationSpec = tween(160))
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.surfaceCard,
                                border = BorderStroke(1.dp, ext.surfaceCardBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(scale)
                                    .clickable(enabled = !isCollapsing) {
                                        if (friend.id in checkedFriendIds || friend.id in collapsingFriendIds) return@clickable
                                        scope.launch {
                                            val wasExpanded =
                                                sheetState.currentValue == SheetValue.Expanded ||
                                                    sheetState.targetValue == SheetValue.Expanded
                                            bumpingFriendId = friend.id
                                            delay(100)
                                            checkedFriendIds = checkedFriendIds + friend.id
                                            delay(60)
                                            bumpingFriendId = null
                                            collapsingFriendIds = collapsingFriendIds + friend.id
                                            delay(200)
                                            onSelectFriend(friend.id)
                                            if (wasExpanded) {
                                                delay(16)
                                                runCatching { sheetState.expand() }
                                            }
                                            checkedFriendIds = checkedFriendIds - friend.id
                                            collapsingFriendIds = collapsingFriendIds - friend.id
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                        friendGroupTags.forEach { group ->
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.CenterVertically)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(ext.groupTagBackground)
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = group.name,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    color = ext.groupTagText
                                                )
                                            }
                                        }
                                    }

                                    Icon(
                                        imageVector = if (isChecked) {
                                            Icons.Default.CheckBox
                                        } else {
                                            Icons.Default.CheckBoxOutlineBlank
                                        },
                                        contentDescription = "Selecionar amigo",
                                        tint = if (isChecked) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { showAddFriendDialog = true },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    text = "Novo amigo",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun SheetFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else ext.surfaceCard,
        border = if (selected) null else BorderStroke(1.dp, ext.surfaceCardBorder),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun AddFriendBottomSheetDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    var name by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text(text = "Novo amigo", color = MaterialTheme.colorScheme.onSurface) },
        text = {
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
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) onConfirm(name)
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
fun ParticipantsSection(
    participants: List<Friend>,
    onAddClicked: () -> Unit,
    onRemoveParticipant: (Int) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Amigos",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (participants.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.surfaceCard,
                border = BorderStroke(1.dp, ext.surfaceCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Adicione os amigos que participam dessa comanda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onAddClicked, shape = CircleShape) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Adicionar amigos")
                    }
                }
            }
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                participants.forEach { friend ->
                    Surface(
                        shape = CircleShape,
                        color = ext.surfaceCard,
                        border = BorderStroke(1.dp, ext.surfaceCardBorder),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = friend.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remover ${friend.name}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .clickable { onRemoveParticipant(friend.id) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = onAddClicked),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar amigo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EditCheckNameDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    var name by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text("Editar nome da comanda", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.isNotBlank(),
                shape = CircleShape
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) { Text("Cancelar") }
        }
    )
}

@Composable
fun AddItemSection(
    name: String,
    quantity: Int,
    value: String,
    onNameChange: (String) -> Unit,
    onQuantityChange: (Int) -> Unit,
    onValueChange: (String) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = ext.surfaceCard,
        unfocusedContainerColor = ext.surfaceCard,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = ext.surfaceCardBorder,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedLabelColor = ext.primaryTextOnSurface,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Novo Item",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Nome do item") },
            placeholder = { Text("Ex: Cerveja, Carvão...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text("Valor unitário") },
                placeholder = { Text("0,00") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                prefix = {
                    Text(
                        "R$ ",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                )
            )

            OutlinedTextField(
                value = quantity.toString(),
                onValueChange = {},
                label = { Text("Quantidade") },
                modifier = Modifier.weight(1f),
                readOnly = true,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontWeight = FontWeight.Bold
                ).tabular(),
                leadingIcon = {
                    IconButton(onClick = { onQuantityChange(-1) }) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Diminuir",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                trailingIcon = {
                    IconButton(onClick = { onQuantityChange(1) }) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Aumentar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItemParticipantsSection(
    allParticipants: List<Friend>,
    selectedIds: Set<Int>,
    isAllSelected: Boolean,
    onToggleFriend: (Int) -> Unit,
    onRemoveAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Quem divide?",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (allParticipants.isEmpty()) {
            Text(
                text = "Adicione amigos à comanda primeiro.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            if (isAllSelected) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "TODOS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Selecionar manualmente",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onRemoveAll)
                        )
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allParticipants.forEach { friend ->
                        val selected = selectedIds.contains(friend.id)
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleFriend(friend.id) },
                            label = { Text(friend.name) },
                            shape = CircleShape,
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selecionado",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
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
    }
}

@Composable
fun AddItemButton(
    isEnabled: Boolean,
    onAddClicked: () -> Unit
) {
    Button(
        onClick = onAddClicked,
        enabled = isEnabled,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Adicionar Item",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun CheckViewModeSelector(
    currentMode: CheckViewMode,
    onModeSelected: (CheckViewMode) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    val outerRadius = 24.dp
    val innerPadding = 4.dp
    val innerRadius = outerRadius - innerPadding

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(outerRadius))
            .background(ext.surfaceCard)
            .border(1.dp, ext.surfaceCardBorder, RoundedCornerShape(outerRadius)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(innerPadding)
                .clip(RoundedCornerShape(innerRadius))
                .background(
                    if (currentMode == CheckViewMode.ByItem) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    }
                )
                .clickable { onModeSelected(CheckViewMode.ByItem) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Por Item",
                color = if (currentMode == CheckViewMode.ByItem) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (currentMode == CheckViewMode.ByItem) FontWeight.SemiBold else FontWeight.Medium
                )
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(innerPadding)
                .clip(RoundedCornerShape(innerRadius))
                .background(
                    if (currentMode == CheckViewMode.ByFriend) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    }
                )
                .clickable { onModeSelected(CheckViewMode.ByFriend) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Por Pessoa",
                color = if (currentMode == CheckViewMode.ByFriend) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (currentMode == CheckViewMode.ByFriend) FontWeight.SemiBold else FontWeight.Medium
                )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpandableItemCard(
    itemWithSharers: ItemWithSharers,
    isExpanded: Boolean,
    isEditing: Boolean,
    showEditButton: Boolean = true,

    editingName: String,
    editingQuantity: Int,
    editingValue: String,
    editingSharers: Set<Int>,
    allParticipants: List<Friend>,

    onClickExpand: () -> Unit,
    onStartEdit: () -> Unit,
    onCancelEdit: () -> Unit,

    onNameChange: (String) -> Unit,
    onQuantityChange: (Int) -> Unit,
    onValueChange: (String) -> Unit,
    onToggleFriend: (Int) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.surfaceCard,
        border = BorderStroke(1.dp, ext.surfaceCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { if (!isEditing) onClickExpand() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (isEditing) {
                Text(
                    text = "Editando item",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ext.primaryTextOnSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = editingName,
                    onValueChange = onNameChange,
                    label = { Text("Nome") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onQuantityChange(-1) }) {
                        Icon(Icons.Default.Remove, "Menos", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(
                        text = "$editingQuantity",
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { onQuantityChange(1) }) {
                        Icon(Icons.Default.Add, "Mais", tint = MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    OutlinedTextField(
                        value = editingValue,
                        onValueChange = onValueChange,
                        label = { Text("Valor") },
                        prefix = { Text("R$ ") },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Quem divide:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    allParticipants.forEach { friend ->
                        val selected = editingSharers.contains(friend.id)
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleFriend(friend.id) },
                            label = { Text(friend.name) },
                            shape = CircleShape,
                            leadingIcon = if (selected) {
                                { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, "Excluir", tint = MaterialTheme.colorScheme.error)
                    }
                    Spacer(modifier = Modifier.weight(1f))

                    TextButton(
                        onClick = onCancelEdit,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onSaveClick, shape = CircleShape) { Text("Salvar") }
                }
            } else {
                val unitValueInCents = itemWithSharers.item.valueInCents
                val totalItemValue = unitValueInCents * itemWithSharers.item.quantity

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = itemWithSharers.item.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${itemWithSharers.item.quantity}x · ${CurrencyUtils.formatBrl(unitValueInCents)}",
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isExpanded && showEditButton) {
                        IconButton(
                            onClick = onStartEdit,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar item",
                                tint = ext.primaryTextOnSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Text(
                            text = CurrencyUtils.formatBrl(totalItemValue),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (isExpanded) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(10.dp))

                    val sharerNames = allParticipants
                        .filter { it.id in itemWithSharers.sharersIds }
                        .joinToString(", ") { it.name }
                    val count = itemWithSharers.sharersIds.size
                    val peopleWord = if (count == 1) "pessoa" else "pessoas"

                    Text(
                        text = "Dividido por $count $peopleWord: ${sharerNames.ifBlank { "Ninguém" }}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CloseCheckConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.surfaceCard,
        title = { Text("Fechar comanda?", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Text(
                "Ao fechar a comanda, ela será marcada como paga e arquivada. Tem certeza?",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Sim, fechar")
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
private fun ExpandableFriendTotalCard(
    friend: Friend,
    totalInCents: Long,
    isExpanded: Boolean,
    owedItems: List<FriendOwedItem>,
    onClickExpand: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.surfaceCard,
        border = BorderStroke(1.dp, ext.surfaceCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = onClickExpand)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = friend.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (totalInCents == 0L) "Nada a pagar" else "Paga a sua parte",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = CurrencyUtils.formatBrl(totalInCents),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(10.dp))

                if (owedItems.isEmpty()) {
                    Text(
                        text = "Nenhum item para mostrar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    owedItems.forEach { owed ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = owed.itemName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${owed.quantity}x · ${CurrencyUtils.formatBrl(owed.unitValueInCents)}",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = CurrencyUtils.formatBrl(owed.amountInCents),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                                color = ext.primaryTextOnSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
