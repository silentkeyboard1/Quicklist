package dev.silentkeyboard1.quicklist.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.silentkeyboard1.quicklist.R
import dev.silentkeyboard1.quicklist.data.StorageTag
import dev.silentkeyboard1.quicklist.ui.theme.AppText
import dev.silentkeyboard1.quicklist.ui.theme.AppTheme

val CardShape = RoundedCornerShape(24.dp)
val ScreenPadding = 20.dp

@get:DrawableRes
val StorageTag.icon: Int
    get() = when (this) {
        StorageTag.DRY -> R.drawable.ic_package
        StorageTag.CHILLED -> R.drawable.ic_refrigerator
        StorageTag.FROZEN -> R.drawable.ic_snowflake
    }

@get:StringRes
val StorageTag.label: Int
    get() = when (this) {
        StorageTag.DRY -> R.string.tag_dry
        StorageTag.CHILLED -> R.string.tag_chilled
        StorageTag.FROZEN -> R.string.tag_frozen
    }

/** Rounded surface card, like the cards in StepCounter and JustWeather. */
@Composable
fun AppCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(AppTheme.colors.card),
        content = content,
    )
}

/** Small uppercase heading, e.g. "DRY" or "IN THE CART". */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = AppText.label,
        color = AppTheme.colors.textSecondary,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        thickness = 1.dp,
        color = AppTheme.colors.divider,
    )
}

/** Small tile with the tag icon, used at the start of a row. */
@Composable
fun TagTile(tag: StorageTag, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppTheme.colors.track),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(tag.icon),
            contentDescription = stringResource(tag.label),
            tint = AppTheme.colors.text,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * Round icon button with a 48dp touch target (Material accessibility guideline),
 * while the visible circle can be smaller.
 */
@Composable
fun RoundIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    background: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(background),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.5f),
            )
        }
    }
}

/** Big green pill button, same as "edit goal" in StepCounter. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = AppTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (enabled) colors.accent else colors.track)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = AppText.button,
            color = if (enabled) colors.onAccent else colors.textSecondary,
        )
    }
}

@Composable
fun EmptyState(
    @DrawableRes icon: Int,
    title: String,
    text: String?,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(colors.card),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(title, style = AppText.title, color = colors.text, textAlign = TextAlign.Center)
        if (text != null) {
            Spacer(Modifier.height(8.dp))
            Text(text, style = AppText.body, color = colors.textSecondary, textAlign = TextAlign.Center)
        }
        if (action != null) {
            Spacer(Modifier.height(24.dp))
            action()
        }
    }
}
