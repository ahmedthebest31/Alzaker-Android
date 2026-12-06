package com.ahmedsamy.alzaker.ui.screens

import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedsamy.alzaker.data.local.ZikrStatsStore
import com.ahmedsamy.alzaker.ui.components.AlzakerAlertDialog
import com.ahmedsamy.alzaker.ui.components.AppBackground
import com.ahmedsamy.alzaker.ui.components.DialogActionButton
import com.ahmedsamy.alzaker.ui.components.DialogActionStyle
import com.ahmedsamy.alzaker.ui.theme.AmiriFontFamily
import com.ahmedsamy.alzaker.ui.theme.LocalFontSizeMultiplier
import com.ahmedsamy.alzaker.ui.theme.ThemeName
import com.ahmedsamy.alzaker.ui.theme.Gold
import com.ahmedsamy.alzaker.ui.theme.LegacyColors
import com.ahmedsamy.alzaker.ui.theme.themeColors

/**
 * "الإحصائيات" (Statistics): calm summary of lifetime activity, milestone
 * progress, and a safe reset option. No social sharing.
 */
@Composable
fun StatsScreen(
    themeName: ThemeName,
    zikrStatsStore: ZikrStatsStore,
    modifier: Modifier = Modifier,
) {
    val theme = themeColors(themeName)
    val fontSizeMultiplier = LocalFontSizeMultiplier.current

    var totalTasbih by remember { mutableStateOf(zikrStatsStore.totalTasbih) }
    var todayTasbih by remember { mutableStateOf(zikrStatsStore.todayTasbih) }
    var currentStreak by remember { mutableStateOf(zikrStatsStore.currentStreak) }
    var bestStreak by remember { mutableStateOf(zikrStatsStore.bestStreak) }
    var completedAzkar by remember { mutableStateOf(zikrStatsStore.completedAzkar) }
    var showResetDialog by remember { mutableStateOf(false) }

    DisposableEffect(zikrStatsStore) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            totalTasbih = zikrStatsStore.totalTasbih
            todayTasbih = zikrStatsStore.todayTasbih
            currentStreak = zikrStatsStore.currentStreak
            bestStreak = zikrStatsStore.bestStreak
            completedAzkar = zikrStatsStore.completedAzkar
        }
        zikrStatsStore.registerListener(listener)
        onDispose { zikrStatsStore.unregisterListener(listener) }
    }

    val milestones = listOf(
        Milestone("100 تسبيحة", totalTasbih, 100),
        Milestone("1,000 تسبيحة", totalTasbih, 1_000),
        Milestone("10,000 تسبيحة", totalTasbih, 10_000),
        Milestone("3 أيام متتالية", currentStreak, 3),
        Milestone("7 أيام متتالية", currentStreak, 7),
        Milestone("30 يوماً متتالياً", currentStreak, 30),
        Milestone("10 أذكار مكتملة", completedAzkar, 10),
    )

    AppBackground(colors = theme, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "الإحصائيات",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = (32 * fontSizeMultiplier).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AmiriFontFamily,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
            )

            // Summary cards
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatCard(
                        label = "إجمالي التسبيحات",
                        value = totalTasbih.toString(),
                        icon = Icons.Filled.FrontHand,
                        fontSizeMultiplier = fontSizeMultiplier,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "تسبيحات اليوم",
                        value = todayTasbih.toString(),
                        icon = Icons.Filled.FrontHand,
                        fontSizeMultiplier = fontSizeMultiplier,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatCard(
                        label = "السلسلة الحالية",
                        value = currentStreak.toString(),
                        icon = Icons.Filled.LocalFireDepartment,
                        fontSizeMultiplier = fontSizeMultiplier,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "أفضل سلسلة",
                        value = bestStreak.toString(),
                        icon = Icons.Filled.LocalFireDepartment,
                        fontSizeMultiplier = fontSizeMultiplier,
                        modifier = Modifier.weight(1f),
                    )
                }
                StatCard(
                    label = "أذكار مكتملة",
                    value = completedAzkar.toString(),
                    icon = Icons.Filled.CheckCircle,
                    fontSizeMultiplier = fontSizeMultiplier,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text(
                text = "الإنجازات",
                color = Gold,
                fontSize = (22 * fontSizeMultiplier).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AmiriFontFamily,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 12.dp),
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                milestones.forEach { m ->
                    MilestoneRow(
                        milestone = m,
                        fontSizeMultiplier = fontSizeMultiplier,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(top = 32.dp, bottom = 16.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    .clickable { showResetDialog = true }
                    .padding(vertical = 10.dp, horizontal = 20.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "تصفير السجل"
                        androidx.compose.ui.semantics.Role.Button
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "تصفير السجل",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    fontSize = (16 * fontSizeMultiplier).sp,
                    fontFamily = AmiriFontFamily,
                )
            }
        }
    }

    if (showResetDialog) {
        AlzakerAlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = "تصفير السجل",
            text = "سيتم حذف جميع الإحصائيات (التسبيحات، السلاسل، الأذكار المكتملة). لا يمكن التراجع عن هذا الإجراء.",
            confirmButton = {
                DialogActionButton(
                    text = "تصفير",
                    onClick = {
                        zikrStatsStore.reset()
                        totalTasbih = 0
                        todayTasbih = 0
                        currentStreak = 0
                        bestStreak = 0
                        completedAzkar = 0
                        showResetDialog = false
                    },
                )
            },
            dismissButton = {
                DialogActionButton(
                    text = "إلغاء",
                    onClick = { showResetDialog = false },
                    style = DialogActionStyle.Secondary,
                )
            },
        )
    }
}

private data class Milestone(
    val title: String,
    val current: Int,
    val target: Int,
)

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    fontSizeMultiplier: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
            .padding(16.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label: $value" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = (28 * fontSizeMultiplier).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AmiriFontFamily,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            fontSize = (14 * fontSizeMultiplier).sp,
            fontFamily = AmiriFontFamily,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun MilestoneRow(
    milestone: Milestone,
    fontSizeMultiplier: Float,
) {
    val progress = if (milestone.target <= 0) 1f
    else (milestone.current.toFloat() / milestone.target.toFloat()).coerceIn(0f, 1f)
    val unlocked = milestone.current >= milestone.target

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = milestone.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = (16 * fontSizeMultiplier).sp,
                fontFamily = AmiriFontFamily,
            )
            Text(
                text = if (unlocked) "تم الإنجاز ✓" else "${milestone.current}/${milestone.target}",
                color = if (unlocked) Gold else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontSize = (14 * fontSizeMultiplier).sp,
                fontFamily = AmiriFontFamily,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .semantics { contentDescription = "${milestone.title}: ${milestone.current} من ${milestone.target}" },
            color = Gold,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
        )
    }
}
