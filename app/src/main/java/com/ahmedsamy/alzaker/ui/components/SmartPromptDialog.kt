package com.ahmedsamy.alzaker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ahmedsamy.alzaker.data.local.SmartPromptType

/**
 * One polite prompt rendered through [AlzakerAlertDialog].
 *
 * Every prompt offers the same escape hatches: "ليس الآن" counts as one
 * attempt and "عدم الإظهار مرة أخرى" retires it permanently. The primary
 * action ([onPrimaryAction]) is rating, sharing or PayPal depending on
 * [prompt]; the support prompt additionally offers InstaPay through
 * [onSecondaryAction].
 *
 * All actions share a single full-width, stacked column so every button is a
 * large, unmistakable tap target (48dp minimum) instead of floating text.
 */
@Composable
fun SmartPromptDialog(
    prompt: SmartPromptType,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
    onNotNow: () -> Unit,
    onDontShowAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val copy = prompt.copy()

    AlzakerAlertDialog(
        onDismissRequest = onNotNow,
        modifier = modifier,
        title = copy.title,
        text = copy.text,
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DialogActionButton(
                    text = copy.primaryLabel,
                    onClick = onPrimaryAction,
                    modifier = Modifier.fillMaxWidth(),
                    style = DialogActionStyle.Primary,
                )
                if (prompt == SmartPromptType.SUPPORT) {
                    DialogActionButton(
                        text = "InstaPay",
                        onClick = onSecondaryAction,
                        modifier = Modifier.fillMaxWidth(),
                        style = DialogActionStyle.Secondary,
                    )
                }
                DialogActionButton(
                    text = "ليس الآن",
                    onClick = onNotNow,
                    modifier = Modifier.fillMaxWidth(),
                    style = DialogActionStyle.Secondary,
                )
                DialogActionButton(
                    text = "عدم الإظهار مرة أخرى",
                    onClick = onDontShowAgain,
                    modifier = Modifier.fillMaxWidth(),
                    style = DialogActionStyle.Secondary,
                )
            }
        },
    )
}

private data class PromptCopy(
    val title: String,
    val text: String,
    val primaryLabel: String,
)

private fun SmartPromptType.copy(): PromptCopy = when (this) {
    SmartPromptType.RATING -> PromptCopy(
        title = "رأيك يهمنا",
        text = "إذا كان تطبيق الذاكر يريحك في يومك، فسيسعدنا أن تقيّمه على Google Play. " +
            "تقييمك يساعد غيرك على الوصول إليه، ولا يستغرق سوى لحظات. جزاك الله خيرًا.",
        primaryLabel = "تقييم التطبيق",
    )
    SmartPromptType.SHARE -> PromptCopy(
        title = "الدال على الخير كفاعله",
        text = "إن كان تطبيق الذاكر نافعًا لك، فشاركه مع من تحب. ربما يكون سببًا في ذكرٍ " +
            "ينتفع به غيرك، ولك مثل أجره بإذن الله.",
        primaryLabel = "مشاركة التطبيق",
    )
    SmartPromptType.SUPPORT -> PromptCopy(
        title = "دعم استمرار الذاكر",
        text = "هل استفدت من التطبيق؟ يمكنك دعم استمراره بأي مبلغ بسيط ليبقى مجانيًا ودون " +
            "إعلانات. جزاك الله خيرًا.",
        primaryLabel = "دعم التطبيق",
    )
}
