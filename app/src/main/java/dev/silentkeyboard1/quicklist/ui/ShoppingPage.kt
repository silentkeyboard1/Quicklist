package dev.silentkeyboard1.quicklist.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.silentkeyboard1.quicklist.R
import dev.silentkeyboard1.quicklist.UiState
import dev.silentkeyboard1.quicklist.data.ShoppingItem
import dev.silentkeyboard1.quicklist.ui.theme.AppText
import dev.silentkeyboard1.quicklist.ui.theme.AppTheme

@Composable
fun ShoppingPage(
    state: UiState,
    onToggle: (ShoppingItem) -> Unit,
    onQuantity: (ShoppingItem, Int) -> Unit,
    onClear: () -> Unit,
    onGoToIngredients: () -> Unit,
) {
    if (state.shoppingCount == 0) {
        EmptyState(
            icon = R.drawable.ic_shopping_basket,
            title = stringResource(R.string.empty_shopping_title),
            text = stringResource(R.string.empty_shopping_text),
            modifier = Modifier.fillMaxSize(),
            action = {
                TextButton(onClick = onGoToIngredients) {
                    Text(stringResource(R.string.go_to_ingredients), style = AppText.item, color = AppTheme.colors.accentText)
                }
            },
        )
        return
    }

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, top = 4.dp, bottom = 24.dp),
        ) {
            item(key = "progress") {
                ProgressCard(done = state.done.size, total = state.shoppingCount)
            }

            state.open.forEach { (tag, items) ->
                item(key = "label_${tag.name}") {
                    SectionLabel(
                        text = stringResource(tag.label),
                        modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 10.dp),
                    )
                }
                item(key = "card_${tag.name}") {
                    AppCard {
                        items.forEachIndexed { index, item ->
                            if (index > 0) RowDivider()
                            ShoppingRow(item, onToggle = { onToggle(item) }, onQuantity = { onQuantity(item, it) })
                        }
                    }
                }
            }

            if (state.done.isNotEmpty()) {
                item(key = "label_done") {
                    SectionLabel(
                        text = stringResource(R.string.done_section),
                        modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 10.dp),
                    )
                }
                item(key = "card_done") {
                    AppCard {
                        state.done.forEachIndexed { index, item ->
                            if (index > 0) RowDivider()
                            ShoppingRow(item, onToggle = { onToggle(item) }, onQuantity = { onQuantity(item, it) })
                        }
                    }
                }
            }
        }

        PrimaryButton(
            text = stringResource(R.string.clear_list),
            onClick = onClear,
            modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, bottom = 16.dp),
        )
    }
}

/** Same layout as the "TODAY'S STEPS" card: big number, goal on the right, progress bar below. */
@Composable
private fun ProgressCard(done: Int, total: Int) {
    val colors = AppTheme.colors
    val progress by animateFloatAsState(
        targetValue = if (total == 0) 0f else done.toFloat() / total,
        label = "progress",
    )
    AppCard {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 22.dp)) {
            SectionLabel(stringResource(R.string.in_the_cart))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = done.toString(),
                    style = AppText.display,
                    color = colors.text,
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "/$total",
                    style = AppText.displaySuffix,
                    color = colors.textSecondary,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(colors.track),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(CircleShape)
                        .background(colors.accent),
                )
            }
        }
    }
}

@Composable
private fun ShoppingRow(
    item: ShoppingItem,
    onToggle: () -> Unit,
    onQuantity: (Int) -> Unit,
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .toggleable(value = item.checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(start = 18.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckCircle(checked = item.checked)
        Spacer(Modifier.width(14.dp))
        Text(
            text = item.ingredient.name,
            style = AppText.item.copy(
                textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None,
            ),
            color = if (item.checked) colors.textSecondary else colors.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        if (item.checked) {
            if (item.quantity > 1) {
                Text(
                    stringResource(R.string.quantity_badge, item.quantity),
                    style = AppText.item,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(end = 16.dp),
                )
            }
        } else {
            // Minus at quantity 1 removes the item from the list.
            RoundIconButton(
                icon = R.drawable.ic_minus,
                contentDescription = stringResource(R.string.decrease),
                onClick = { onQuantity(-1) },
                background = colors.track,
                tint = colors.text,
                size = 32.dp,
            )
            Text(
                text = item.quantity.toString(),
                style = AppText.button.copy(fontSize = AppText.item.fontSize),
                color = colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 20.dp),
            )
            RoundIconButton(
                icon = R.drawable.ic_plus,
                contentDescription = stringResource(R.string.increase),
                onClick = { onQuantity(1) },
                background = colors.track,
                tint = colors.text,
                size = 32.dp,
            )
        }
    }
}

@Composable
private fun CheckCircle(checked: Boolean) {
    val colors = AppTheme.colors
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(if (checked) colors.accent else colors.card)
            .border(2.dp, if (checked) colors.accent else colors.textSecondary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(16.dp))
        }
    }
}
