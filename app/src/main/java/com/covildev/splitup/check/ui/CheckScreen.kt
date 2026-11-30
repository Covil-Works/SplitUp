package com.covildev.splitup.check.ui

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.covildev.splitup.Screen
import com.covildev.splitup.check.domain.Check
import com.covildev.splitup.common.utils.CurrencyUtils
import com.covildev.splitup.friend.ui.UserRegistrationDialog
import com.covildev.splitup.ui.theme.SplitUpThemeDefaults
import com.covildev.splitup.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CheckScreen(
    viewModel: CheckViewModel,
    onNavigateToCreate: (Int) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    val fabInteractionSource = remember { MutableInteractionSource() }
    val isFabPressed by fabInteractionSource.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (isFabPressed) 0.94f else 1f,
        label = "check_fab_scale"
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val confirmationState by viewModel.confirmationState.collectAsStateWithLifecycle()

    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var checkName by rememberSaveable { mutableStateOf("") }
    var includeSelf by rememberSaveable { mutableStateOf(true) }
    var showUserRegistrationInCheck by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is CheckUiEvent.NavigateToCheckDetail -> onNavigateToCreate(event.checkId)
            }
        }
    }

    if (showCreateDialog) {
        val hasUser = uiState.userFriend != null

        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                checkName = ""
                includeSelf = true
            },
            containerColor = ext.surfaceCard,
            title = { Text(text = "Nova comanda", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column {
                    OutlinedTextField(
                        value = checkName,
                        onValueChange = { checkName = it },
                        singleLine = true,
                        label = { Text("Nome") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (!hasUser) {
                                    showUserRegistrationInCheck = true
                                } else {
                                    includeSelf = !includeSelf
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Inserir a si mesmo na comanda",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = includeSelf && hasUser,
                            onCheckedChange = { checked ->
                                if (!hasUser) {
                                    showUserRegistrationInCheck = true
                                } else {
                                    includeSelf = checked
                                }
                            },
                            enabled = hasUser
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onCreateCheckConfirmed(checkName, includeSelf = includeSelf && hasUser)
                        showCreateDialog = false
                        checkName = ""
                        includeSelf = true
                    },
                    enabled = checkName.isNotBlank(),
                    shape = CircleShape
                ) { Text("Criar") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        checkName = ""
                        includeSelf = true
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) { Text("Cancelar") }
            }
        )
    }

    if (showUserRegistrationInCheck) {
        UserRegistrationDialog(
            onConfirm = { name ->
                viewModel.onSaveUserFriend(name)
                showUserRegistrationInCheck = false
                includeSelf = true
            }
        )
    }

    uiState.infoDialogMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.onDismissInfoDialog() },
            containerColor = ext.surfaceCard,
            title = { Text(text = "Atenção", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text(text = message, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = { viewModel.onDismissInfoDialog() },
                    shape = CircleShape
                ) { Text("Ok") }
            }
        )
    }

    confirmationState?.let { (check, action) ->
        val isDelete = action == CheckViewModel.SwipeAction.DELETE
        val title = if (isDelete) "Excluir comanda?" else "Fechar comanda?"
        val message = if (isDelete) {
            "Tem certeza que deseja excluir '${check.name}'? Isso não pode ser desfeito."
        } else {
            "Deseja encerrar a comanda '${check.name}'?"
        }
        val confirmText = if (isDelete) "Excluir" else "Fechar"

        AlertDialog(
            onDismissRequest = { viewModel.onDismissDialog() },
            containerColor = ext.surfaceCard,
            title = { Text(text = title, color = MaterialTheme.colorScheme.onSurface) },
            text = { Text(text = message, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = { viewModel.onConfirmAction() },
                    shape = CircleShape,
                    colors = if (isDelete) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                ) { Text(confirmText) }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.onDismissDialog() },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) { Text("Cancelar") }
            }
        )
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
            CheckList(
                modifier = Modifier.fillMaxSize(),
                checks = uiState.checks,
                participantsByCheckId = uiState.participantsByCheckId,
                totalByCheckId = uiState.totalByCheckId,
                onCheckClick = { id -> viewModel.onCheckClicked(id) },
                onSwipeAction = viewModel::onSwipeAction
            )
        }

        // FAB positioned 16dp above floating pill navbar (16 + 64 + 16 = 96dp)
        FloatingActionButton(
            onClick = {
                includeSelf = true
                showCreateDialog = true
            },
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
                contentDescription = "Criar nova comanda",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun CheckList(
    modifier: Modifier = Modifier,
    checks: List<Check>,
    participantsByCheckId: Map<Int, List<String>>,
    totalByCheckId: Map<Int, Long>,
    onCheckClick: (Int) -> Unit,
    onSwipeAction: (Check, CheckViewModel.SwipeAction) -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    var expandedCheckId by remember { mutableStateOf<Int?>(null) }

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
                    imageVector = Screen.Checks.icon,
                    contentDescription = Screen.Checks.label,
                    tint = ext.primaryTextOnSurface,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = Screen.Checks.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (checks.isEmpty()) {
            item(key = "empty_state") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(1.dp, ext.surfaceCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nenhuma comanda aberta",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Toque no + para criar uma comanda",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(checks, key = { it.id }) { check ->
                SwipeableCheckItem(
                    check = check,
                    isExpanded = expandedCheckId == check.id,
                    participants = participantsByCheckId[check.id].orEmpty(),
                    totalInCents = totalByCheckId[check.id] ?: 0L,
                    onClick = { onCheckClick(check.id) },
                    onMoreClick = {
                        expandedCheckId = if (expandedCheckId == check.id) null else check.id
                    },
                    onSwipeAction = onSwipeAction
                )
            }
        }
    }
}

@Composable
private fun SwipeableCheckItem(
    check: Check,
    isExpanded: Boolean,
    participants: List<String>,
    totalInCents: Long,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    onSwipeAction: (Check, CheckViewModel.SwipeAction) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(14.dp)

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSwipeAction(check, CheckViewModel.SwipeAction.CLOSE)
                    false
                }

                SwipeToDismissBoxValue.EndToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSwipeAction(check, CheckViewModel.SwipeAction.DELETE)
                    false
                }

                else -> false
            }
        }
    )

    SwipeToDismissBox(
        modifier = Modifier.clip(cardShape),
        state = dismissState,
        backgroundContent = {
            val color = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error
                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primary
                else -> Color.Transparent
            }

            val alignment = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                else -> Alignment.Center
            }

            val icon = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
                SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Check
                else -> null
            }

            val iconTint = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.onError
                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.onPrimary
                else -> MaterialTheme.colorScheme.onSurface
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = color, shape = cardShape)
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint
                    )
                }
            }
        },
        content = {
            CheckListItem(
                check = check,
                isExpanded = isExpanded,
                participants = participants,
                totalInCents = totalInCents,
                shape = cardShape,
                onCardClick = onClick,
                onMoreClick = onMoreClick,
                onCloseClick = { onSwipeAction(check, CheckViewModel.SwipeAction.CLOSE) },
                onDeleteClick = { onSwipeAction(check, CheckViewModel.SwipeAction.DELETE) }
            )
        }
    )
}

@Composable
private fun CheckListItem(
    check: Check,
    isExpanded: Boolean,
    participants: List<String>,
    totalInCents: Long,
    shape: Shape,
    onCardClick: () -> Unit,
    onMoreClick: () -> Unit,
    onCloseClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val dateString = dateFormatter.format(Date(check.creationDate))
    val totalFormatted = CurrencyUtils.formatBrl(totalInCents)
    val participantsText = if (participants.isEmpty()) {
        "Nenhum participante"
    } else {
        participants.joinToString(separator = ", ")
    }
    val peopleCountLabel = when (participants.size) {
        0 -> "Sem pessoas"
        1 -> "1 pessoa"
        else -> "${participants.size} pessoas"
    }

    Surface(
        shape = shape,
        color = ext.surfaceCard,
        border = BorderStroke(1.dp, ext.surfaceCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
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
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = check.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!isExpanded) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$dateString · $peopleCountLabel",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!isExpanded) {
                    Text(
                        text = totalFormatted,
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }

                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Mais opções",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Data de criação",
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = dateString,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Participantes da comanda",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = participantsText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL ATÉ AGORA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = totalFormatted,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ).tabular(),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            onClick = onCloseClick,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Fechar comanda",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Fechar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            onClick = onDeleteClick,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Apagar comanda",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Apagar",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
