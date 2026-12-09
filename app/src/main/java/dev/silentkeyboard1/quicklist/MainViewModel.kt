package dev.silentkeyboard1.quicklist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.silentkeyboard1.quicklist.data.AppData
import dev.silentkeyboard1.quicklist.data.AppRepository
import dev.silentkeyboard1.quicklist.data.Ingredient
import dev.silentkeyboard1.quicklist.data.ShoppingEntry
import dev.silentkeyboard1.quicklist.data.ShoppingItem
import dev.silentkeyboard1.quicklist.data.StorageTag
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Collator

/** What the screens need, already sorted. */
data class UiState(
    /** Master list, grouped by tag, A–Z inside each group. */
    val ingredients: Map<StorageTag, List<Ingredient>>,
    /** Quantity on the shopping list per ingredient id (0 = not on the list). */
    val quantities: Map<Long, Int>,
    /** Open shopping items: dry → chilled → frozen, A–Z inside each group. */
    val open: Map<StorageTag, List<ShoppingItem>>,
    /** Checked items, same order, shown at the bottom. */
    val done: List<ShoppingItem>,
) {
    val ingredientCount get() = ingredients.values.sumOf { it.size }
    val shoppingCount get() = open.values.sumOf { it.size } + done.size
}

enum class NameError { EMPTY, EXISTS }

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AppRepository(app)
    private val collator = Collator.getInstance().apply { strength = Collator.PRIMARY }

    private var raw: AppData = AppData()

    /** Last state before a destructive action, so the snackbar can undo it. */
    private var undoSnapshot: AppData? = null

    /** null while the data is still loading from disk. */
    val state: StateFlow<UiState?> = repo.data
        .map { data ->
            raw = data
            buildUiState(data)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun buildUiState(data: AppData): UiState {
        val byName = compareBy<Ingredient, String>(collator) { it.name }
        val ingredientsById = data.ingredients.associateBy { it.id }

        // Sorting is derived from the current data every time, never stored.
        val items = data.shopping.mapNotNull { entry ->
            ingredientsById[entry.ingredientId]?.let { ShoppingItem(it, entry.quantity, entry.checked) }
        }.sortedWith(
            compareBy<ShoppingItem> { it.ingredient.tag.ordinal }
                .thenComparator { a, b -> collator.compare(a.ingredient.name, b.ingredient.name) }
        )

        return UiState(
            ingredients = data.ingredients.sortedWith(byName).groupBy { it.tag }.toSortedMap(),
            quantities = data.shopping.associate { it.ingredientId to it.quantity },
            open = items.filterNot { it.checked }.groupBy { it.ingredient.tag }.toSortedMap(),
            done = items.filter { it.checked },
        )
    }

    // ---- Master list ----

    /** Returns null on success, otherwise the reason why the name is not valid. */
    fun validateName(name: String, ownId: Long? = null): NameError? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return NameError.EMPTY
        val exists = raw.ingredients.any { it.id != ownId && collator.compare(it.name, trimmed) == 0 }
        return if (exists) NameError.EXISTS else null
    }

    fun addIngredient(name: String, tag: StorageTag) {
        if (validateName(name) != null) return
        update { data ->
            data.copy(
                ingredients = data.ingredients + Ingredient(data.nextId, name.trim(), tag),
                nextId = data.nextId + 1,
            )
        }
    }

    fun updateIngredient(id: Long, name: String, tag: StorageTag) {
        if (validateName(name, ownId = id) != null) return
        update { data ->
            data.copy(ingredients = data.ingredients.map {
                if (it.id == id) it.copy(name = name.trim(), tag = tag) else it
            })
        }
    }

    /** Deletes the ingredient and removes it from the shopping list as well. */
    fun deleteIngredient(id: Long) {
        undoSnapshot = raw
        update { data ->
            data.copy(
                ingredients = data.ingredients.filterNot { it.id == id },
                shopping = data.shopping.filterNot { it.ingredientId == id },
            )
        }
    }

    // ---- Shopping list ----

    /** Adds the ingredient. If it is already on the list, the quantity goes up by one instead. */
    fun addToList(id: Long) = update { data ->
        val existing = data.shopping.find { it.ingredientId == id }
        data.copy(
            shopping = if (existing == null) {
                data.shopping + ShoppingEntry(id)
            } else {
                data.shopping.map {
                    if (it.ingredientId == id) it.copy(quantity = it.quantity + 1, checked = false) else it
                }
            }
        )
    }

    /** Changes the quantity. Going below 1 removes the item from the list. */
    fun changeQuantity(id: Long, delta: Int) = update { data ->
        data.copy(shopping = data.shopping.mapNotNull {
            when {
                it.ingredientId != id -> it
                it.quantity + delta < 1 -> null
                else -> it.copy(quantity = it.quantity + delta)
            }
        })
    }

    fun toggleChecked(id: Long) = update { data ->
        data.copy(shopping = data.shopping.map {
            if (it.ingredientId == id) it.copy(checked = !it.checked) else it
        })
    }

    /** Empties the shopping list. Only happens when the user taps the button, never automatically. */
    fun clearList() {
        undoSnapshot = raw
        update { it.copy(shopping = emptyList()) }
    }

    fun undo() {
        val snapshot = undoSnapshot ?: return
        undoSnapshot = null
        update { snapshot }
    }

    private fun update(transform: (AppData) -> AppData) {
        viewModelScope.launch { repo.update(transform) }
    }
}
