package dev.silentkeyboard1.quicklist.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import dev.silentkeyboard1.quicklist.MainViewModel
import dev.silentkeyboard1.quicklist.NameError
import dev.silentkeyboard1.quicklist.R
import dev.silentkeyboard1.quicklist.data.Ingredient
import dev.silentkeyboard1.quicklist.data.StorageTag
import dev.silentkeyboard1.quicklist.ui.theme.AppText
import dev.silentkeyboard1.quicklist.ui.theme.AppTheme

/** What the sheet is open for. */
sealed interface SheetMode {
    data class Add(val prefill: String = "") : SheetMode
    data class Edit(val ingredient: Ingredient) : SheetMode
}

/**
 * Bottom sheet to create or edit an ingredient.
 * The tag is mandatory: "Dry" is preselected, so an ingredient can never be saved without one.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientSheet(
    mode: SheetMode,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onDelete: (Ingredient) -> Unit,
) {
    val colors = AppTheme.colors
    val editing = (mode as? SheetMode.Edit)?.ingredient
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by rememberSaveable {
        mutableStateOf(editing?.name ?: (mode as SheetMode.Add).prefill)
    }
    var tag by rememberSaveable { mutableStateOf(editing?.tag ?: StorageTag.DRY) }
    var showError by rememberSaveable { mutableStateOf(false) }

    val error = viewModel.validateName(name, ownId = editing?.id)
    // "Already exists" is shown while typing, "empty" only after trying to save.
    val visibleError = if (error == NameError.EXISTS || showError) error else null
    val focusRequester = remember { FocusRequester() }

    fun save() {
        if (error != null) {
            showError = true
            return
        }
        if (editing == null) viewModel.addIngredient(name, tag)
        else viewModel.updateIngredient(editing.id, name, tag)
        onDismiss()
    }

    LaunchedEffect(Unit) {
        if (editing == null) focusRequester.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(if (editing == null) R.string.add_ingredient else R.string.edit_ingredient),
                style = AppText.title,
                color = colors.text,
            )
            Spacer(Modifier.height(24.dp))

            SectionLabel(stringResource(R.string.name_label))
            Spacer(Modifier.height(10.dp))
            TextField(
                value = name,
                onValueChange = {
                    name = it
                    showError = false
                },
                singleLine = true,
                isError = visibleError != null,
                placeholder = { Text(stringResource(R.string.name_label)) },
                supportingText = if (visibleError != null) {
                    {
                        Text(
                            stringResource(
                                if (visibleError == NameError.EMPTY) R.string.error_name_empty else R.string.error_name_exists
                            )
                        )
                    }
                } else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { save() }),
                textStyle = AppText.item,
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colors.track,
                    unfocusedContainerColor = colors.track,
                    errorContainerColor = colors.track,
                    focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    errorIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    cursorColor = colors.accent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
            )

            Spacer(Modifier.height(20.dp))
            SectionLabel(stringResource(R.string.storage_label))
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StorageTag.entries.forEach { option ->
                    TagOption(
                        tag = option,
                        selected = option == tag,
                        onClick = { tag = option },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            PrimaryButton(text = stringResource(R.string.save), onClick = ::save)

            if (editing != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { onDelete(editing) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_trash_2),
                        contentDescription = null,
                        tint = colors.danger,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.delete), style = AppText.item, color = colors.danger)
                }
            }
        }
    }
}

@Composable
private fun TagOption(
    tag: StorageTag,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) colors.accent.copy(alpha = 0.14f) else colors.track)
            .border(
                BorderStroke(2.dp, if (selected) colors.accent else androidx.compose.ui.graphics.Color.Transparent),
                shape,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(tag.icon),
            contentDescription = null,
            tint = if (selected) colors.accentText else colors.text,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(tag.label),
            style = AppText.body,
            color = if (selected) colors.accentText else colors.text,
        )
    }
}
