package com.ahmedsamy.alzaker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ahmedsamy.alzaker.data.local.SmartPromptType
import com.ahmedsamy.alzaker.reminder.ReminderReceiver
import com.ahmedsamy.alzaker.ui.AppViewModel
import com.ahmedsamy.alzaker.ui.AudioPlayerViewModel
import com.ahmedsamy.alzaker.ui.components.AppToast
import com.ahmedsamy.alzaker.ui.components.AudioOverlay
import com.ahmedsamy.alzaker.ui.components.SmartPromptDialog
import com.ahmedsamy.alzaker.ui.navigation.AppNavController
import com.ahmedsamy.alzaker.ui.navigation.Route
import com.ahmedsamy.alzaker.ui.screens.DhikrDetailsScreen
import com.ahmedsamy.alzaker.ui.screens.OnboardingScreen
import com.ahmedsamy.alzaker.ui.screens.SettingsScreen
import com.ahmedsamy.alzaker.ui.screens.TabsScreen
import com.ahmedsamy.alzaker.ui.theme.AlzakerTheme
import com.ahmedsamy.alzaker.ui.theme.ThemeName
import com.ahmedsamy.alzaker.util.Accessibility
import com.ahmedsamy.alzaker.util.AppLinks
import com.ahmedsamy.alzaker.util.Clipboard
import com.ahmedsamy.alzaker.util.Share
import com.ahmedsamy.alzaker.util.SmartPromptManager
import com.ahmedsamy.alzaker.util.StoreAvailability
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    /**
     * The dhikr text coming from a tapped hikmah notification (see
     * ReminderReceiver). Written in onCreate/onNewIntent and consumed by the
     * root composable, which copies it to the clipboard and shows a toast —
     * mirroring the legacy notification-response listener.
     */
    private val notificationDhikrText = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationDhikrText.value = intent.getStringExtra(ReminderReceiver.EXTRA_NOTIFICATION_DHIKR_TEXT)
        enableEdgeToEdge()
        val tasbihStore = (application as AlzakerApp).container.tasbihStore
        val zikrStatsStore = (application as AlzakerApp).container.zikrStatsStore
        val smartPromptStore = (application as AlzakerApp).container.smartPromptStore
        // Stamp the first open even during onboarding: the 2-day and 7-day
        // triggers are measured from the user's very first launch.
        smartPromptStore.firstOpenAtMillis(System.currentTimeMillis())
        setContent {
            val appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory)
            val audioViewModel: AudioPlayerViewModel = viewModel(factory = AudioPlayerViewModel.Factory)
            val settings by appViewModel.settings.collectAsStateWithLifecycle()
            val navController = remember { AppNavController() }
            val themeName = ThemeName.fromKey(settings.themeName)
            val context = LocalContext.current

            var appToastMessage by remember { mutableStateOf<String?>(null) }
            val smartPromptManager = remember { SmartPromptManager(smartPromptStore) }
            // Resolved once per process: a de-Googled device without the Play
            // Store must never be shown the rating prompt.
            val playStoreInstalled = remember { StoreAvailability.isPlayStoreInstalled(context) }
            var activeSmartPrompt by remember { mutableStateOf<SmartPromptType?>(null) }
            var smartPromptEvaluated by remember { mutableStateOf(false) }

            LaunchedEffect(notificationDhikrText.value) {
                val dhikr = notificationDhikrText.value
                if (dhikr != null) {
                    notificationDhikrText.value = null
                    runCatching { Clipboard.copyText(context, "dhikr", dhikr) }
                    appToastMessage = "تم نسخ الذكر إلى الحافظة."
                    Accessibility.announce(context, "تم نسخ الذكر إلى الحافظة.")
                }
            }

            LaunchedEffect(appToastMessage) {
                if (appToastMessage != null) {
                    delay(3000)
                    appToastMessage = null
                }
            }

            LaunchedEffect(settings.hasLaunched) {
                navController.setInitialRoute(!settings.hasLaunched)
                // Evaluate at most once per process launch and only after the
                // onboarding flow, so a prompt can never interrupt first run.
                if (settings.hasLaunched && !smartPromptEvaluated) {
                    smartPromptEvaluated = true
                    activeSmartPrompt = smartPromptManager.evaluate(
                        totalTasbih = zikrStatsStore.totalTasbih,
                        currentStreak = zikrStatsStore.currentStreak,
                        playStoreInstalled = playStoreInstalled,
                    )
                }
            }

            AlzakerTheme(
                themeName = themeName,
                fontSizeMultiplier = settings.fontSizeMultiplier,
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = navController.route,
                            transitionSpec = {
                                fadeIn(tween(durationMillis = 300)) togetherWith fadeOut(tween(durationMillis = 200))
                            },
                            label = "routeContent",
                        ) { route ->
                            when (route) {
                                Route.Onboarding -> OnboardingScreen(
                                    themeName = themeName,
                                    onCompleteOnboarding = {
                                        appViewModel.markOnboardingComplete()
                                        navController.completeOnboarding()
                                    },
                                )
                                Route.Tabs -> TabsScreen(
                                    selectedTab = navController.selectedTab,
                                    onTabSelected = navController::selectTab,
                                    appViewModel = appViewModel,
                                    audioViewModel = audioViewModel,
                                    themeName = themeName,
                                    onOpenDhikrDetails = navController::navigateToDhikrDetails,
                                    onOpenSettings = navController::navigateToSettings,
                                    tasbihStore = tasbihStore,
                                    zikrStatsStore = zikrStatsStore,
                                )
                                is Route.DhikrDetails -> DhikrDetailsScreen(
                                    dhikr = route.dhikr,
                                    repeat = route.repeat,
                                    themeName = themeName,
                                    hapticsEnabled = settings.hapticsEnabled,
                                    clickSoundEnabled = settings.tasbihClickSoundEnabled,
                                    zikrStatsStore = zikrStatsStore,
                                )
                                Route.Settings -> SettingsScreen(
                                    themeName = themeName,
                                    appViewModel = appViewModel,
                                )
                            }
                        }
                        AudioOverlay(
                            currentlyPlayingText = audioViewModel.currentlyPlayingText,
                            isPlaying = audioViewModel.isPlaying,
                            themeName = themeName,
                            onStop = audioViewModel::stop,
                            onPauseResume = {
                                if (audioViewModel.isPlaying) audioViewModel.pause()
                                else audioViewModel.resume()
                            },
                        )
                        AppToast(message = appToastMessage.orEmpty(), visible = appToastMessage != null)
                    }
                    activeSmartPrompt?.let { prompt ->
                        SmartPromptDialog(
                            prompt = prompt,
                            onPrimaryAction = {
                                activeSmartPrompt = null
                                smartPromptManager.retire(prompt)
                                when (prompt) {
                                    SmartPromptType.RATING -> {
                                        // Always land on the Play listing: the
                                        // in-app review flow silently no-ops
                                        // on sideloaded builds and when Play
                                        // quota suppresses it.
                                        if (!AppLinks.openStoreListing(context)) {
                                            appToastMessage = "فشل في فتح متجر التطبيقات."
                                        }
                                    }
                                    SmartPromptType.SHARE -> {
                                        if (!Share.shareText(context, AppLinks.SHARE_MESSAGE)) {
                                            appToastMessage = "فشل في مشاركة التطبيق."
                                        }
                                    }
                                    SmartPromptType.SUPPORT -> {
                                        if (!AppLinks.open(context, AppLinks.PAYPAL_URL)) {
                                            appToastMessage = "فشل في فتح رابط الدعم."
                                        }
                                    }
                                }
                            },
                            onSecondaryAction = {
                                activeSmartPrompt = null
                                smartPromptManager.retire(prompt)
                                if (!AppLinks.open(context, AppLinks.INSTAPAY_URL)) {
                                    appToastMessage = "فشل في فتح رابط الدعم."
                                }
                            },
                            onNotNow = {
                                activeSmartPrompt = null
                                smartPromptManager.recordDismissal(prompt)
                            },
                            onDontShowAgain = {
                                activeSmartPrompt = null
                                smartPromptManager.retire(prompt)
                            },
                        )
                    }
                }
            }

            BackHandler {
                if (!navController.goBack()) finish()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        notificationDhikrText.value = intent.getStringExtra(ReminderReceiver.EXTRA_NOTIFICATION_DHIKR_TEXT)
    }
}
