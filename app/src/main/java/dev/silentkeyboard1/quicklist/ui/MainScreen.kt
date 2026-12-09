package dev.silentkeyboard1.quicklist.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.silentkeyboard1.quicklist.MainViewModel
import dev.silentkeyboard1.quicklist.R
import dev.silentkeyboard1.quicklist.ui.theme.AppText
import dev.silentkeyboard1.quicklist.ui.theme.AppTheme
import kotlinx.coroutines.launch

private const val PAGE_SHOPPING = 0
private const val PAGE_INGREDIENTS = 1

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = AppTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val pager = rememberPagerState(pageCount = { 2 })

    var query by rememberSaveable { mutableStateOf("") }
    var sheet by remember { mutableStateOf<SheetMode?>(null) }

    fun showUndo(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                message = message,
                actionLabel = context.getString(R.string.undo),
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.undo()
        }
    }

    fun goTo(page: Int) {
        scope.launch { pager.animateScrollToPage(page) }
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            AnimatedVisibility(
                visible = pager.currentPage == PAGE_INGREDIENTS && state != null,
                enter = scaleIn(),
                exit = scaleOut(),
            ) {
                // Round floating button like the search button in JustWeather.
                val label = stringResource(R.string.add_ingredient)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.inverse)
                        .clickable(role = Role.Button) { sheet = SheetMode.Add() }
                        .semantics { contentDescription = label },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_plus), contentDescription = null, tint = colors.onInverse, modifier = Modifier.size(28.dp))
                }
            }
        },
    ) { padding ->
        val current = state ?: return@Scaffold // still loading from disk

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TabSwitch(
                pager = pager,
                shoppingCount = current.open.values.sumOf { it.size },
                onSelect = ::goTo,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 16.dp),
            )

            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top,
            ) { page ->
                when (page) {
                    PAGE_INGREDIENTS -> IngredientsPage(
                        state = current,
                        query = query,
                        onQueryChange = { query = it },
                        onAddToList = { viewModel.addToList(it.id) },
                        onEdit = { sheet = SheetMode.Edit(it) },
                        onCreate = { prefill -> sheet = SheetMode.Add(prefill) },
                    )

                    else -> ShoppingPage(
                        state = current,
                        onToggle = { viewModel.toggleChecked(it.ingredient.id) },
                        onQuantity = { item, delta -> viewModel.changeQuantity(item.ingredient.id, delta) },
                        onClear = {
                            viewModel.clearList()
                            showUndo(context.getString(R.string.list_cleared))
                        },
                        onGoToIngredients = { goTo(PAGE_INGREDIENTS) },
                    )
                }
            }
        }
    }

    sheet?.let { mode ->
        IngredientSheet(
            mode = mode,
            viewModel = viewModel,
            onDismiss = { sheet = null },
            onDelete = { ingredient ->
                sheet = null
                viewModel.deleteIngredient(ingredient.id)
                showUndo(context.getString(R.string.ingredient_deleted, ingredient.name))
            },
        )
    }
}

/**
 * Pill-shaped switch between the two tabs. The green indicator is not tied to the selected
 * index but to the live pager position, so it slides along with the finger while swiping.
 */
@Composable
private fun TabSwitch(
    pager: PagerState,
    shoppingCount: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val gap = 6.dp
    // Continuous position between 0f (first tab) and 1f (second tab).
    val position by remember(pager) {
        derivedStateOf { (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, 1f) }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(colors.card)
            .padding(gap)
            .selectableGroup(),
    ) {
        val tabWidth = (maxWidth - gap) / 2

        // Sliding indicator. The offset is read in the layout phase, so swiping does not recompose it.
        Box(
            modifier = Modifier
                .offset {
                    val p = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, 1f)
                    IntOffset(((tabWidth + gap) * p).roundToPx(), 0)
                }
                .width(tabWidth)
                .height(48.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.accent),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            TabItem(
                icon = R.drawable.ic_shopping_cart,
                text = stringResource(R.string.tab_shopping),
                badge = shoppingCount.takeIf { it > 0 },
                highlight = 1f - position,
                selected = pager.currentPage == PAGE_SHOPPING,
                onClick = { onSelect(PAGE_SHOPPING) },
                modifier = Modifier.weight(1f),
            )
            TabItem(
                icon = R.drawable.ic_carrot,
                text = stringResource(R.string.tab_ingredients),
                highlight = position,
                selected = pager.currentPage == PAGE_INGREDIENTS,
                onClick = { onSelect(PAGE_INGREDIENTS) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** [highlight] goes from 0f (indicator away) to 1f (indicator fully under this tab). */
@Composable
private fun TabItem(
    @DrawableRes icon: Int,
    text: String,
    highlight: Float,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Int? = null,
) {
    val colors = AppTheme.colors
    val content = lerp(colors.text, colors.onAccent, highlight)

    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(22.dp))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = AppText.button.copy(fontSize = AppText.item.fontSize), color = content)
        if (badge != null) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .height(22.dp)
                    .clip(CircleShape)
                    .background(lerp(colors.track, colors.onAccent.copy(alpha = 0.25f), highlight))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge.toString(), style = AppText.label.copy(letterSpacing = AppText.body.letterSpacing), color = content)
            }
        }
    }
}
