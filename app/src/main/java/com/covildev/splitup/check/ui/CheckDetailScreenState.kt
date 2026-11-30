package com.covildev.splitup.check.ui

import com.covildev.splitup.check.domain.Check
import com.covildev.splitup.check.domain.Item
import com.covildev.splitup.check.domain.ItemWithSharers
import com.covildev.splitup.friend.domain.Friend
import com.covildev.splitup.friend.domain.FriendGroup

data class CheckDetailScreenState(
    val check: Check? = null,
    val participants: List<Friend> = emptyList(),
    val availableFriends: List<Friend> = emptyList(),
    val allActiveFriends: List<Friend> = emptyList(),
    val friendGroups: List<FriendGroup> = emptyList(),
    val items: List<Item> = emptyList(),
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val showBottomSheet: Boolean = false,

    // Para Adicionar Item
    val newItemName: String = "",
    val newItemQuantity: Int = 1,
    val newItemValue: String = "",
    val selectedFriendIdsForItem: Set<Int> = emptySet(),
    val isAllSelected: Boolean = true,

    // Para visualização
    val itemsWithSharers: List<ItemWithSharers> = emptyList(),
    val friendTotals: Map<Int, Long> = emptyMap(),
    val viewMode: CheckViewMode = CheckViewMode.ByItem,

    // Edição de Item
    val expandedItemId: Int? = null,
    val isEditing: Boolean = false,
    val editingItemId: Int? = null,
    val editingName: String = "",
    val editingQuantity: Int = 1,
    val editingValue: String = "",
    val editingSharers: Set<Int> = emptySet(),
    val originalEditingSharers: Set<Int> = emptySet(),

    // Detalhe por amigo
    val expandedFriendId: Int? = null,
    val expandedFriendOwedItems: List<FriendOwedItem> = emptyList(),

    // Final da comanda
    val showCloseCheckDialog: Boolean = false,
    val checkTotal: Long = 0L,
    val showEditNameDialog: Boolean = false,

    // Dialog informativo
    val infoDialogMessage: String? = null
)

data class FriendOwedItem(
    val itemId: Int,
    val itemName: String,
    val quantity: Int,
    val unitValueInCents: Long,
    val amountInCents: Long
)

enum class CheckViewMode {
    ByItem,
    ByFriend
}
