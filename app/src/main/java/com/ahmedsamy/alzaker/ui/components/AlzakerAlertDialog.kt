package com.ahmedsamy.alzaker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedsamy.alzaker.ui.theme.AmiriFontFamily
import com.ahmedsamy.alzaker.ui.theme.LocalFontSizeMultiplier

// Base sizes in sp before the app-wide accessibility multiplier is applied.
// They are intentionally a step larger than the Material defaults so the
// dialogs stay readable for older users, while the multiplier keeps the
// user's own scaling preference intact.
private const val TITLE_FONT_SIZE = 22f
private const val BODY_FONT_SIZE = 17f
private const val BUTTON_FONT_SIZE = 17f

/** Minimum touch target enforced for every dialog action (Material minimum). */
private val BUTTON_MIN_HEIGHT = 48.dp

/** Visual weight of a dialog action. */
enum class DialogActionStyle {
    /** Filled, accent-colored call to action. One per dialog. */
    Primary,

    /** Outlined, neutral action such as "إلغاء" or "ليس الآن". */
    Secondary,
}

/**
 * App-wide alert dialog with the enforced dark-theme contract: crisp white
 * title and body, real Material 3 buttons, and slightly enlarged Amiri
 * typography scaled by [LocalFontSizeMultiplier]. Every AlertDialog in the app
 * goes through this composable so text can never render dark-on-dark again.
 */
@Composable
fun AlzakerAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: String,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = { AlzakerDialogTitle(title) },
        text = { AlzakerDialogText(text) },
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = Color.White,
        textContentColor = Color.White,
    )
}

/** White, bold, enlarged dialog title scaled by the app font multiplier. */
@Composable
private fun AlzakerDialogTitle(text: String) {
    val multiplier = LocalFontSizeMultiplier.current
    Text(
        text = text,
        color = Color.White,
        fontSize = (TITLE_FONT_SIZE * multiplier).sp,
        lineHeight = (30 * multiplier).sp,
        fontWeight = FontWeight.Bold,
        fontFamily = AmiriFontFamily,
    )
}

/** White, enlarged dialog body with room for Amiri diacritics. */
@Composable
private fun AlzakerDialogText(text: String) {
    val multiplier = LocalFontSizeMultiplier.current
    Text(
        text = text,
        color = Color.White,
        fontSize = (BODY_FONT_SIZE * multiplier).sp,
        lineHeight = (26 * multiplier).sp,
        fontFamily = AmiriFontFamily,
    )
}

/**
 * Enlarged Arabic action button for dialogs.
 *
 * [DialogActionStyle.Primary] is a filled pill using the theme accent, which
 * keeps it clearly separated from the dark dialog surface (black label on the
 * gold/yellow accent stays above 15:1) and marks the positive action.
 * [DialogActionStyle.Secondary] is a white outlined pill for dismiss/cancel
 * actions, so the two never look alike.
 */
@Composable
fun DialogActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: DialogActionStyle = DialogActionStyle.Primary,
) {
    val multiplier = LocalFontSizeMultiplier.current
    val shape = RoundedCornerShape(12.dp)
    val contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)

    val label: @Composable () -> Unit = {
        Text(
            text = text,
            fontSize = (BUTTON_FONT_SIZE * multiplier).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AmiriFontFamily,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }

    when (style) {
        DialogActionStyle.Primary -> Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = BUTTON_MIN_HEIGHT),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
            contentPadding = contentPadding,
            content = { label() },
        )

        DialogActionStyle.Secondary -> OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = BUTTON_MIN_HEIGHT),
            shape = shape,
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            contentPadding = contentPadding,
            content = { label() },
        )
    }
}
