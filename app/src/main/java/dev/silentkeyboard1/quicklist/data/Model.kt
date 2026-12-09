package dev.silentkeyboard1.quicklist.data

import kotlinx.serialization.Serializable

/** Storage tag of an ingredient. The declaration order is the order in the store: dry first, frozen last. */
@Serializable
enum class StorageTag { DRY, CHILLED, FROZEN }

/** An entry in the master list ("Stammliste"). */
@Serializable
data class Ingredient(
    val id: Long,
    val name: String,
    val tag: StorageTag,
)

/**
 * An entry on the shopping list. It only references the ingredient by id, so name and tag
 * always come from the master list and can never get out of sync.
 */
@Serializable
data class ShoppingEntry(
    val ingredientId: Long,
    val quantity: Int = 1,
    val checked: Boolean = false,
)

/** Everything the app persists. */
@Serializable
data class AppData(
    val ingredients: List<Ingredient> = emptyList(),
    val shopping: List<ShoppingEntry> = emptyList(),
    val nextId: Long = 1,
)

/** A shopping list row, joined with its ingredient. Used only by the UI. */
data class ShoppingItem(
    val ingredient: Ingredient,
    val quantity: Int,
    val checked: Boolean,
)
