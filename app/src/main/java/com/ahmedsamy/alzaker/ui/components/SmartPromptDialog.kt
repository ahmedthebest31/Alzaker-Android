package com.ahmedsamy.alzaker.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ahmedsamy.alzaker.data.local.SmartPromptType

/**
 * One polite prompt rendered through [AlzakerAlertDialog].
 *
 * Every prompt offers the same escape hatches: "ليس الآن" counts as one
 * attempt and "عدم الإظهار مرة أخرى" retires it permanently. The primary
 * action ([onPrimaryAction]) is rating, sharing or PayPal depending on
 * [prompt]; the support prompt additionally offers InstaPay through
 * [onSecondaryAction].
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
            if (prompt == SmartPromptType.SUPPORT) {
                Column {
                    DialogActionButton(text = "PayPal", onClick = onPrimaryAction)
                    DialogActionButton(text = "InstaPay", onClick = onSecondaryAction)
                }
            } else {
                DialogActionButton(text = copy.primaryLabel, onClick = onPrimaryAction)
            }
        },
        dismissButton = {
            Column(horizontalAlignment = Alignment.End) {
                DialogActionButton(text = "ليس الآن", onClick = onNotNow)
                DialogActionButton(text = "عدم الإظهار مرة أخرى", onClick = onDontShowAgain)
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
