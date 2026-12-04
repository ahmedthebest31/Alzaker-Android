package com.ahmedsamy.alzaker.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ahmedsamy.alzaker.ui.theme.AmiriFontFamily
import com.ahmedsamy.alzaker.ui.theme.LocalFontSizeMultiplier

// Base sizes in sp before the app-wide accessibility multiplier is applied.
// They are intentionally a step larger than the Material defaults so the
// dialogs stay readable for older users, while the multiplier keeps the
// user's own scaling preference intact.
private const val TITLE_FONT_SIZE = 22f
private const val BODY_FONT_SIZE = 17f
private const val BUTTON_FONT_SIZE = 16f

/**
 * App-wide alert dialog with the enforced dark-theme contract: crisp white
 * title, body and action labels, and slightly enlarged Amiri typography scaled
 * by [LocalFontSizeMultiplier]. Every AlertDialog in the app goes through this
 * composable so text can never render dark-on-dark again.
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

/** White, slightly enlarged action label for dialog buttons. */
@Composable
fun DialogActionButton(
    text: String,
    onClick: () -> Unit,
) {
    val multiplier = LocalFontSizeMultiplier.current
    TextButton(onClick = onClick) {
        Text(
            text = text,
            color = Color.White,
            fontSize = (BUTTON_FONT_SIZE * multiplier).sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = AmiriFontFamily,
        )
    }
}
