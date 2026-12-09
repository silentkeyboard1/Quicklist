package dev.silentkeyboard1.quicklist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.silentkeyboard1.quicklist.R
import dev.silentkeyboard1.quicklist.UiState
import dev.silentkeyboard1.quicklist.data.Ingredient
import dev.silentkeyboard1.quicklist.ui.theme.AppText
import dev.silentkeyboard1.quicklist.ui.theme.AppTheme

@Composable
fun IngredientsPage(
    state: UiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onAddToList: (Ingredient) -> Unit,
    onEdit: (Ingredient) -> Unit,
    onCreate: (prefill: String) -> Unit,
) {
    if (state.ingredientCount == 0) {
        EmptyState(
            icon = R.drawable.ic_carrot,
            title = stringResource(R.string.empty_ingredients_title),
            text = stringResource(R.string.empty_ingredients_text),
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    val q = query.trim()
    val filtered = state.ingredients
        .mapValues { (_, list) -> list.filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) } }
        .filterValues { it.isNotEmpty() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, top = 4.dp, bottom = 112.dp),
    ) {
        item(key = "search") {
            SearchField(query = query, onQueryChange = onQueryChange)
        }

        if (filtered.isEmpty()) {
            item(key = "no_results") {
                EmptyState(
                    icon = R.drawable.ic_search,
                    title = stringResource(R.string.no_results_title),
                    text = null,
                    action = {
                        TextButton(onClick = { onCreate(q) }) {
                            Text(stringResource(R.string.add_query, q), style = AppText.item, color = AppTheme.colors.accentText)
                        }
                    },
                )
            }
        }

        filtered.forEach { (tag, ingredients) ->
            item(key = "label_${tag.name}") {
                SectionLabel(
                    text = stringResource(tag.label),
                    modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 10.dp),
                )
            }
            item(key = "card_${tag.name}") {
                AppCard {
                    ingredients.forEachIndexed { index, ingredient ->
                        if (index > 0) RowDivider()
                        IngredientRow(
                            ingredient = ingredient,
                            quantity = state.quantities[ingredient.id] ?: 0,
                            onAddToList = { onAddToList(ingredient) },
                            onClick = { onEdit(ingredient) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(colors.card)
            .padding(start = 18.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(stringResource(R.string.search_hint), style = AppText.body, color = colors.textSecondary)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = AppText.body.copy(color = colors.text),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            RoundIconButton(
                icon = R.drawable.ic_x,
                contentDescription = stringResource(R.string.clear_search),
                onClick = { onQueryChange("") },
                background = colors.track,
                tint = colors.text,
                size = 28.dp,
            )
        }
    }
}

@Composable
private fun IngredientRow(
    ingredient: Ingredient,
    quantity: Int,
    onAddToList: () -> Unit,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val onList = quantity > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TagTile(ingredient.tag)
        Spacer(Modifier.width(14.dp))
        Text(
            text = ingredient.name,
            style = AppText.item,
            color = colors.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (onList) {
            Text(
                text = stringResource(R.string.quantity_badge, quantity),
                style = AppText.button.copy(fontSize = AppText.item.fontSize),
                color = colors.accentText,
            )
        }
        // Tapping + again while the item is on the list raises the quantity instead of adding a duplicate.
        RoundIconButton(
            icon = R.drawable.ic_plus,
            contentDescription = stringResource(R.string.add_to_list, ingredient.name),
            onClick = onAddToList,
            background = if (onList) colors.accent else colors.track,
            tint = if (onList) colors.onAccent else colors.text,
        )
    }
}
