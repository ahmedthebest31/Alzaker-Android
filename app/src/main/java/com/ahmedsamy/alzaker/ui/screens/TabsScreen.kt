package com.ahmedsamy.alzaker.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FrontHand
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedsamy.alzaker.data.local.TasbihStore
import com.ahmedsamy.alzaker.data.local.ZikrStatsStore
import com.ahmedsamy.alzaker.ui.AppViewModel
import com.ahmedsamy.alzaker.ui.AudioPlayerViewModel
import com.ahmedsamy.alzaker.ui.navigation.AppTab
import com.ahmedsamy.alzaker.ui.theme.AmiriFontFamily
import com.ahmedsamy.alzaker.ui.theme.ThemeName
import com.ahmedsamy.alzaker.util.HapticFeedbackType
import com.ahmedsamy.alzaker.util.Haptics

/**
 * The tab container: a TopAppBar with a Settings gear (trailing/end), the
 * active tab's screen, and the translucent five-tab bottom bar. The fifth slot
 * is "الإحصائيات" (Statistics) instead of Settings.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun TabsScreen(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    appViewModel: AppViewModel,
    audioViewModel: AudioPlayerViewModel,
    themeName: ThemeName,
    onOpenDhikrDetails: (dhikr: String, repeat: Int) -> Unit,
    onOpenSettings: () -> Unit,
    tasbihStore: TasbihStore,
    zikrStatsStore: ZikrStatsStore,
    modifier: Modifier = Modifier,
) {
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val density = LocalDensity.current
    val playingText = audioViewModel.currentlyPlayingText

    var tabBarHeightPx by remember { mutableStateOf(0) }
    val tabBarHeight = with(density) { tabBarHeightPx.toDp() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "الإعدادات",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF000000).copy(alpha = 0.4f))
                    .navigationBarsPadding()
                    .onSizeChanged { tabBarHeightPx = it.height }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTab.entries.reversed().forEach { tab ->
                    TabItem(
                        tab = tab,
                        selected = tab == selectedTab,
                        onClick = {
                            Haptics.trigger(context, HapticFeedbackType.ImpactLight, settings.hapticsEnabled)
                            onTabSelected(tab)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        modifier = modifier,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(tween(durationMillis = 250)) togetherWith fadeOut(tween(durationMillis = 150))
                },
                label = "tabContent",
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        themeName = themeName,
                        appViewModel = appViewModel,
                    )
                    AppTab.TASBIH -> TasbihScreen(
                        themeName = themeName,
                        hapticsEnabled = settings.hapticsEnabled,
                        clickSoundEnabled = settings.tasbihClickSoundEnabled,
                        tasbihStore = tasbihStore,
                        zikrStatsStore = zikrStatsStore,
                    )
                    AppTab.ADHKAR -> AdhkarScreen(
                        themeName = themeName,
                        appViewModel = appViewModel,
                        audioViewModel = audioViewModel,
                        onOpenCounter = { item -> onOpenDhikrDetails(item.dhikr, item.repeat) },
                    )
                    AppTab.FAVORITES -> FavoritesScreen(
                        themeName = themeName,
                        appViewModel = appViewModel,
                        audioViewModel = audioViewModel,
                        onOpenCounter = { item -> onOpenDhikrDetails(item.dhikr, item.repeat) },
                    )
                    AppTab.STATS -> StatsScreen(
                        themeName = themeName,
                        zikrStatsStore = zikrStatsStore,
                    )
                }
            }
        }
    }
}

/** The tab bar labels. */
private val AppTab.title: String
    get() = when (this) {
        AppTab.HOME -> "الرئيسية"
        AppTab.TASBIH -> "المسبحة"
        AppTab.ADHKAR -> "الأذكار"
        AppTab.FAVORITES -> "المفضلة"
        AppTab.STATS -> "الإحصائيات"
    }

/** Filled icon for the focused tab. */
private val AppTab.filledIcon: ImageVector
    get() = when (this) {
        AppTab.HOME -> Icons.Filled.Home
        AppTab.TASBIH -> Icons.Filled.FrontHand
        AppTab.ADHKAR -> Icons.AutoMirrored.Filled.MenuBook
        AppTab.FAVORITES -> Icons.Filled.Favorite
        AppTab.STATS -> Icons.Filled.BarChart
    }

/** Outlined icon for the unfocused tab. */
private val AppTab.outlinedIcon: ImageVector
    get() = when (this) {
        AppTab.HOME -> Icons.Outlined.Home
        AppTab.TASBIH -> Icons.Outlined.FrontHand
        AppTab.ADHKAR -> Icons.AutoMirrored.Outlined.MenuBook
        AppTab.FAVORITES -> Icons.Outlined.Favorite
        AppTab.STATS -> Icons.Outlined.BarChart
    }

@Composable
private fun TabItem(
    tab: AppTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .semantics {
                contentDescription = tab.title
                role = Role.Tab
                this.selected = selected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (selected) tab.filledIcon else tab.outlinedIcon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = tab.title,
            color = Color.White,
            fontFamily = AmiriFontFamily,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            // The label must fill the whole tab slot so its centre matches the
            // icon centre above it, even for the longest label.
            modifier = Modifier.fillMaxWidth(),
            style = TextStyle(fontSize = 12.sp),
            // Shrinks instead of wrapping or truncating on compact screens or
            // with a large system font scale.
            autoSize = TextAutoSize.StepBased(
                minFontSize = 9.sp,
                maxFontSize = 12.sp,
                stepSize = 0.5.sp,
            ),
        )
    }
}
