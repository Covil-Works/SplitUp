package com.covildev.splitup.history.ui

import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.covildev.splitup.check.ui.CheckViewMode
import com.covildev.splitup.check.ui.CheckViewModeSelector
import com.covildev.splitup.check.ui.ExpandableItemCard
import com.covildev.splitup.check.ui.FriendOwedItem
import com.covildev.splitup.common.utils.CurrencyUtils
import com.covildev.splitup.friend.domain.Friend
import com.covildev.splitup.ui.theme.SplitUpThemeDefaults
import com.covildev.splitup.ui.theme.tabular

@Composable
fun PaidCheckDetailScreen(
    viewModel: PaidCheckDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is PaidCheckUiEvent.NavigateBack -> onNavigateBack()
                is PaidCheckUiEvent.ShareFile -> {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        event.file
                    )

                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    context.startActivity(Intent.createChooser(intent, "Compartilhar Comanda"))
                }
            }
        }
    }

    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onDismissDialogs() },
            containerColor = ext.surfaceCard,
            title = { Text("Apagar comanda", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("Essa ação é irreversível.", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = { viewModel.onDeleteConfirmed() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Apagar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.onDismissDialogs() },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) { Text("Cancelar") }
            }
        )
    }

    if (uiState.showReopenDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onDismissDialogs() },
            containerColor = ext.surfaceCard,
            title = { Text("Reabrir comanda", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Text(
                    "A comanda voltará para a lista de abertas.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.onReopenConfirmed() },
                    shape = CircleShape
                ) { Text("Reabrir") }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.onDismissDialogs() },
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
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ext.primaryTextOnSurface)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Total Paid summary card
                item(key = "paid_total_card") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Total pago",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyUtils.formatBrl(uiState.checkTotal),
                                style = MaterialTheme.typography.headlineMedium.tabular(),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                // 2. View Mode Selector
                item(key = "mode_selector") {
                    Spacer(modifier = Modifier.height(2.dp))
                    CheckViewModeSelector(
                        currentMode = uiState.viewMode,
                        onModeSelected = { viewModel.onChangeViewMode(it) }
                    )
                }

                // 3. List
                when (uiState.viewMode) {
                    CheckViewMode.ByItem -> {
                        items(uiState.itemsWithSharers, key = { "paid_item_${it.item.id}" }) { itemWithSharers ->
                            ExpandableItemCard(
                                itemWithSharers = itemWithSharers,
                                isExpanded = uiState.expandedItemId == itemWithSharers.item.id,
                                isEditing = false,
                                showEditButton = false,
                                editingName = "",
                                editingQuantity = 0,
                                editingValue = "",
                                editingSharers = emptySet(),
                                allParticipants = uiState.participants,
                                onClickExpand = { viewModel.onExpandItem(itemWithSharers.item.id) },
                                onStartEdit = {},
                                onCancelEdit = {},
                                onNameChange = {},
                                onQuantityChange = {},
                                onValueChange = {},
                                onToggleFriend = {},
                                onSaveClick = {},
                                onDeleteClick = {}
                            )
                        }
                    }

                    CheckViewMode.ByFriend -> {
                        items(uiState.participants, key = { "paid_friend_${it.id}" }) { friend ->
                            val totalOwed = uiState.friendTotals[friend.id] ?: 0L
                            PaidExpandableFriendTotalCard(
                                friend = friend,
                                totalInCents = totalOwed,
                                isExpanded = uiState.expandedFriendId == friend.id,
                                owedItems = if (uiState.expandedFriendId == friend.id) {
                                    uiState.expandedFriendOwedItems
                                } else {
                                    emptyList()
                                },
                                onClickExpand = { viewModel.onFriendTotalClicked(friend.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaidExpandableFriendTotalCard(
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
                        text = if (totalInCents == 0L) "Nada a pagar" else "Pagou sua parte",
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
                                    style = MaterialTheme.typography.bodySmall,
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
