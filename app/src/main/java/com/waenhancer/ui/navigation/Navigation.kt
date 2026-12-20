 package com.waenhancer.ui.navigation

import com.waenhancer.ui.components.YamikazeMotion
import com.waenhancer.ui.components.YamikazeRippleBackdrop
import com.waenhancer.ui.components.neumorphicInset
import com.waenhancer.ui.components.neumorphicRaised
import com.waenhancer.ui.components.yamikazePressable
import com.waenhancer.utils.UiText
import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.activity.compose.BackHandler

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.waenhancer.app.BuildConfig
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.waenhancer.utils.WhatsAppPackageDetector
import com.waenhancer.utils.LsposedScopeReader
import com.waenhancer.utils.SystemDiagnosticsReader
import com.waenhancer.utils.TargetAppManager
import com.waenhancer.ui.screens.dashboard.ReportIssueScreen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waenhancer.ui.components.ReleaseKindChip
import com.waenhancer.ui.designsystem.WaexIcons
import com.waenhancer.ui.designsystem.WaexTheme
import com.waenhancer.ui.screens.audio.AudioTranscriptionScreen
import com.waenhancer.ui.screens.automation.AutomationTaskerScreen
import com.waenhancer.ui.screens.conversation.ConversationEnhancementsScreen
import com.waenhancer.ui.screens.dashboard.MainDashboardScreen
import com.waenhancer.ui.screens.dashboard.InjectedHooksScreen
import com.waenhancer.ui.screens.media.MediaStatusHubScreen
import com.waenhancer.ui.screens.privacy.GlobalPrivacySettingsScreen
import com.waenhancer.ui.screens.privacy.PerContactPrivacyListScreen

import com.waenhancer.ui.screens.settings.SystemHealthScreen
import com.waenhancer.ui.screens.settings.ChangelogScreen
import com.waenhancer.ui.screens.settings.ReleaseDetailsScreen
import com.waenhancer.ui.screens.settings.AboutScreen
import com.waenhancer.ui.screens.settings.StargazersScreen
import com.waenhancer.ui.screens.settings.ModuleSettingsScreen
import com.waenhancer.ui.screens.settings.HookingModeHelpScreen
import com.waenhancer.ui.screens.settings.UpdateSettingsScreen
import com.waenhancer.ui.screens.settings.GetVersionScreen
import com.waenhancer.ui.screens.settings.InstallFromStorageScreen
import com.waenhancer.ui.screens.settings.TargetPrefsBackupScreen
import com.waenhancer.ui.screens.settings.SupportedVersionsScreen
import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.waenhancer.app.R
import com.waenhancer.core.preferences.WaexPreferenceManager
import com.waenhancer.licensing.customprops.CustomAbPropEditorScreen
import com.waenhancer.licensing.customprops.CustomAbPropsScreen
import com.waenhancer.notices.NoticeItem
import com.waenhancer.notices.NoticeRepository
import com.waenhancer.ui.components.NoticeBottomSheet
import com.waenhancer.ui.components.UpdateAvailableBottomSheet
import com.waenhancer.ui.components.UpdateDownloadSheet
import com.waenhancer.ui.screens.automation.TaskerGuideScreen
import com.waenhancer.ui.screens.automation.TaskerHistoryScreen
import com.waenhancer.ui.screens.privacy.DeletedMessagesVaultScreen
import com.waenhancer.ui.screens.search.SearchScreen
import com.waenhancer.ui.screens.settings.CallRecordingSettingsScreen
import com.waenhancer.ui.screens.settings.FilterItemsScreen
import com.waenhancer.ui.screens.settings.FloatingBottomBarCustomizerScreen
import com.waenhancer.ui.screens.settings.NativeFloatingNavigationScreen
import com.waenhancer.ui.screens.settings.BubbleColorsScreen
import com.waenhancer.ui.screens.settings.StylesSettingsScreen
import com.waenhancer.update.UpdateCheckCoordinator
import com.waenhancer.utils.ContactNameResolver
import org.json.JSONObject

class WaexNavController(initialScreen: Screen = Screen.MainDashboard) {

    private val backstack = mutableStateListOf<Screen>(initialScreen)
    
    var currentScreen by mutableStateOf<Screen>(initialScreen)
        private set

    var isLastTransitionForward by mutableStateOf(true)
        private set

    val canPop: Boolean
        get() = backstack.size > 1

    var targetPageIndex by mutableStateOf(-1)
    var targetSubTabId by mutableStateOf<String?>(null)
    var scrollToTargetKey by mutableStateOf<String?>(null)
    var highlightTargetKey by mutableStateOf<String?>(null)

    fun navigateToPreference(tabIndex: Int, subTabId: String?, preferenceKey: String) {
        if (preferenceKey == "app_interface_size") {
            navigateTo(Screen.ModuleSettings)
            return
        }
        if (preferenceKey == "show_hook_toast" || preferenceKey == "show_restart_sheet") {
            navigateTo(Screen.SystemHealth)
            return
        }
        if (preferenceKey == "supported_versions" || preferenceKey == "bypass_version_check") {
            navigateTo(Screen.SupportedVersions)
            return
        }
        if (preferenceKey == "filter_items" || preferenceKey == "custom_filters") {
            navigateTo(Screen.FilterItems)
            return
        }
        if (preferenceKey == "custom_ab_props") {
            navigateTo(Screen.CustomAbProps)
            return
        }
        val rootScreen = when (tabIndex) {
            0 -> Screen.MainDashboard
            1 -> Screen.GlobalPrivacySettings
            2 -> Screen.MediaStatusHub
            3 -> Screen.AutomationTasker
            4 -> Screen.StylesSettings
            else -> Screen.MainDashboard
        }
        targetPageIndex = tabIndex
        targetSubTabId = subTabId
        scrollToTargetKey = preferenceKey
        highlightTargetKey = preferenceKey
        navigateTo(rootScreen, clearStack = true)
    }

    /** Home → Automation tab → Audio & AI sub-tab. */
    fun navigateToAudioAi() {
        targetPageIndex = 3
        targetSubTabId = "ai"
        navigateTo(Screen.AutomationTasker, clearStack = true)
    }

    fun navigateTo(screen: Screen, clearStack: Boolean = false) {
        isLastTransitionForward = !(screen.isRootScreen || clearStack)
        if (clearStack) {
            backstack.clear()
            backstack.add(Screen.MainDashboard)
            if (screen != Screen.MainDashboard) {
                backstack.add(screen)
            }
        } else {
            backstack.add(screen)
        }
        currentScreen = screen
    }

    fun popBack(): Boolean {
        if (backstack.size > 1) {
            isLastTransitionForward = false
            backstack.removeAt(backstack.size - 1)
            currentScreen = backstack.last()
            return true
        }
        return false
    }
}

val LocalWaexNavController = staticCompositionLocalOf { WaexNavController() }

val LocalWaexPreferenceManager = staticCompositionLocalOf<WaexPreferenceManager> {
    error("No WaexPreferenceManager provided")
}


enum class BottomTab(
    val id: String,
    val labelRes: Int,
    val icon: ImageVector,
    val screen: Screen
) {
    HOME("home", R.string.nav_home, WaexIcons.GridView, Screen.MainDashboard),
    PRIVACY("privacy", R.string.nav_controls, WaexIcons.Security, Screen.GlobalPrivacySettings),
    MEDIA("media", R.string.nav_media, WaexIcons.Image, Screen.MediaStatusHub),
    AUTOMATION("automation", R.string.nav_automation, WaexIcons.AutoAwesome, Screen.AutomationTasker),
    STYLES("styles", R.string.nav_styles, WaexIcons.Palette, Screen.StylesSettings)
}

@Composable
fun MainContainerScreen() {
    val navController = LocalWaexNavController.current
    val colors = WaexTheme.colors
    val spacing = WaexTheme.spacing
    val typography = WaexTheme.typography
    val radius = WaexTheme.radius

    val context = LocalContext.current
    val preferenceManager = LocalWaexPreferenceManager.current
    var activeModal by remember { mutableStateOf<String?>(null) }
    var activeNotice by remember { mutableStateOf<NoticeItem?>(null) }

    LaunchedEffect(Unit) {
        val notice = NoticeRepository.getActiveNotice(context, preferenceManager)
        if (notice != null) {
            activeNotice = notice
            NoticeRepository.markNoticeShown(context, notice)
        }
    }

    val contactPrivacyList = remember(preferenceManager) {
        mutableStateListOf<ContactPrivacy>().apply {
            addAll(loadContactPrivacyList(context, preferenceManager))
        }
    }

    LaunchedEffect(navController.currentScreen) {
        if (navController.currentScreen == Screen.PerContactPrivacyList) {
            contactPrivacyList.clear()
            contactPrivacyList.addAll(loadContactPrivacyList(context, preferenceManager))
        }
    }

    val currentScreen = navController.currentScreen
    val isRoot = when (currentScreen) {
        Screen.MainDashboard,
        Screen.GlobalPrivacySettings,
        Screen.MediaStatusHub,
        Screen.AutomationTasker,
        Screen.StylesSettings -> true
        else -> false
    }
    val showParentTopBar = isRoot



    val pagerState = rememberPagerState { 5 }
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    // PagerState is saveable, so Android can restore the previously selected tab after an
    // Activity recreation. The in-memory controller starts at Home, though. Do not let the
    // restored pager page overwrite that controller before it has performed its first sync.
    var pagerNavigationReady by remember { mutableStateOf(false) }

    var lastBackPressTime by remember { mutableStateOf(0L) }

    BackHandler(enabled = true) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else if (activeModal != null) {
            activeModal = null
        } else if (!isRoot) {
            navController.popBack()
        } else if (pagerState.currentPage != 0) {
            coroutineScope.launch {
                pagerState.scrollToPage(0)
            }
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastBackPressTime < 2000) {
                (context as? Activity)?.finish()
            } else {
                lastBackPressTime = currentTime
                Toast.makeText(context, UiText.get(R.string.waex_ui_press_back_again_to_exit, "Press back again to exit"), Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(navController.targetPageIndex) {
        val target = navController.targetPageIndex
        if (target in 0..4) {
            pagerState.scrollToPage(target)
            navController.targetPageIndex = -1
        }
    }

    // Sync from navController to pager first. This establishes a single source of truth after
    // recreation (including a locale change) before observing restored pager state.
    LaunchedEffect(currentScreen) {
        val targetPage = when (currentScreen) {
            Screen.MainDashboard -> 0
            Screen.GlobalPrivacySettings -> 1
            Screen.MediaStatusHub -> 2
            Screen.AutomationTasker -> 3
            Screen.StylesSettings -> 4
            else -> -1
        }
        if (targetPage != -1 && pagerState.currentPage != targetPage) {
            pagerState.scrollToPage(targetPage)
        }
        pagerNavigationReady = true
    }

    // Sync from pager scroll to navController only when scroll has settled, and only after the
    // initial navigation-to-pager sync above has resolved restored state.
    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        if (pagerNavigationReady && !pagerState.isScrollInProgress) {
            val targetScreen = when (pagerState.currentPage) {
                0 -> Screen.MainDashboard
                1 -> Screen.GlobalPrivacySettings
                2 -> Screen.MediaStatusHub
                3 -> Screen.AutomationTasker
                4 -> Screen.StylesSettings
                else -> Screen.MainDashboard
            }
            if (navController.currentScreen != targetScreen && isRoot) {
                navController.navigateTo(targetScreen, clearStack = true)
            }
        }
    }

    val title = when (currentScreen) {
        Screen.MainDashboard -> "Yamikaze"
        Screen.SystemHealth -> stringResource(R.string.title_system_health)
        Screen.GlobalPrivacySettings -> stringResource(R.string.nav_controls)
        Screen.MediaStatusHub -> stringResource(R.string.nav_media)
        Screen.AutomationTasker -> stringResource(R.string.nav_automation)
        Screen.StylesSettings -> stringResource(R.string.nav_styles)
        Screen.PerContactPrivacyList -> stringResource(R.string.title_per_contact_privacy)
        else -> "Yamikaze"
    }

    // Config Mode & Target App Selection
    val configMode = preferenceManager.getString("module_config_mode", "Universal")
    val isPerTargetApp = configMode == "Per Target App"

    data class TargetAppInfo(
        val packageName: String,
        val label: String,
        val icon: androidx.compose.ui.graphics.ImageBitmap?
    )

    // Targets are read on demand with root while the home screen is visible; nothing runs when it is not.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> TargetAppManager.attach(context)
                Lifecycle.Event.ON_PAUSE -> TargetAppManager.detach(context)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            TargetAppManager.detach(context)
        }
    }

    val scopedPackages by TargetAppManager.scopedPackages.collectAsState()

    val visibleTargetApps = remember(scopedPackages) {
        val pm = context.packageManager
        scopedPackages.map { pkg ->
            // Priority 1: Exact launcher activity label (the title appearing on the user's home screen)
            val launcherLabel = runCatching {
                val launchIntent = pm.getLaunchIntentForPackage(pkg)
                if (launchIntent != null) {
                    val resolveInfo = pm.resolveActivity(launchIntent, 0)
                    resolveInfo?.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() }
                } else null
            }.getOrNull()

            // Priority 2: General application label from ApplicationInfo
            val appLabel = runCatching {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(appInfo).toString().takeIf { it.isNotBlank() }
            }.getOrNull()

            // Priority 3: Built-in localized fallback name
            val label = launcherLabel ?: appLabel ?: pkg

            val icon = runCatching {
                pm.getApplicationIcon(pkg).toBitmap(64, 64).asImageBitmap()
            }.getOrNull()

            TargetAppInfo(packageName = pkg, label = label, icon = icon)
        }
    }

    var chosenPackage by remember { mutableStateOf<String?>(null) }
    // Always a package that is currently an active target, or null when there is none.
    val selectedPackage = chosenPackage?.takeIf { pkg -> visibleTargetApps.any { it.packageName == pkg } }
        ?: visibleTargetApps.firstOrNull()?.packageName
    // Update synchronously before any preference-backed screen is composed.
    preferenceManager.setTargetPackage(selectedPackage)
    var showTargetMenu by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = isRoot,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = colors.surface,
                    drawerContentColor = colors.onSurface,
                    modifier = Modifier.width(260.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Surface(
                            color = colors.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                YamikazeRippleBackdrop(
                                    modifier = Modifier.matchParentSize()
                                )
                                Column(
                                    modifier = Modifier
                                        .statusBarsPadding()
                                        .padding(horizontal = 18.dp, vertical = 18.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(R.drawable.ic_app_logo),
                                            contentDescription = "Yamikaze Logo",
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Yamikaze",
                                                style = typography.titleMd,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "v${BuildConfig.VERSION_NAME} | Nikhil Yadav",
                                                style = typography.bodySm,
                                                color = colors.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            ReleaseKindChip(versionName = BuildConfig.VERSION_NAME)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(10.dp))

                        val drawerItemColors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = colors.primaryContainer,
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.onPrimaryContainer,
                            unselectedIconColor = colors.primary,
                            unselectedTextColor = colors.onSurface
                        )

                        // Navigation Items moved from 3-dot menu
                        NavigationDrawerItem(
                            label = { Text(text = stringResource(R.string.stargazers_title), style = typography.bodyMd) },
                            icon = { Icon(WaexIcons.Premium, contentDescription = null, modifier = Modifier.size(20.dp)) },
                            selected = currentScreen == Screen.Stargazers,
                            colors = drawerItemColors,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                navController.navigateTo(Screen.Stargazers)
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )

                        NavigationDrawerItem(
                            label = { Text(text = stringResource(R.string.module_settings_title), style = typography.bodyMd) },
                            icon = { Icon(WaexIcons.Settings, contentDescription = null, modifier = Modifier.size(20.dp)) },
                            selected = currentScreen == Screen.ModuleSettings,
                            colors = drawerItemColors,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                navController.navigateTo(Screen.ModuleSettings)
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )

                        NavigationDrawerItem(
                            label = { Text(text = stringResource(R.string.title_supported_versions), style = typography.bodyMd) },
                            icon = { Icon(WaexIcons.Layers, contentDescription = null, modifier = Modifier.size(20.dp)) },
                            selected = currentScreen == Screen.SupportedVersions,
                            colors = drawerItemColors,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                navController.navigateTo(Screen.SupportedVersions)
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )

                        NavigationDrawerItem(
                            label = { Text(text = stringResource(R.string.report_issue_title), style = typography.bodyMd) },
                            icon = { Icon(Icons.Rounded.BugReport, contentDescription = null, modifier = Modifier.size(20.dp)) },
                            selected = currentScreen == Screen.ReportIssue,
                            colors = drawerItemColors,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                navController.navigateTo(Screen.ReportIssue)
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                            color = colors.outlineVariant.copy(alpha = 0.5f)
                        )

                        NavigationDrawerItem(
                            label = { Text(text = stringResource(R.string.about_title), style = typography.bodyMd) },
                            icon = { Icon(WaexIcons.Info, contentDescription = null, modifier = Modifier.size(20.dp)) },
                            selected = currentScreen == Screen.About,
                            colors = drawerItemColors,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                navController.navigateTo(Screen.About)
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        ) {
        Scaffold(
            topBar = {
                if (showParentTopBar) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.background,
                        tonalElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier.statusBarsPadding()
                        ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .padding(horizontal = spacing.pageMargin),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .neumorphicRaised(cornerRadius = 13.dp, elevation = 4.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .yamikazePressable {
                                        if (!isRoot) {
                                            navController.popBack()
                                        } else {
                                            coroutineScope.launch { drawerState.open() }
                                        }
                                    }
                                    .align(Alignment.CenterVertically),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (!isRoot) WaexIcons.Back else WaexIcons.Menu,
                                    contentDescription = if (!isRoot) UiText.get(R.string.action_back, "Back") else stringResource(R.string.navigation_drawer_open),
                                    tint = colors.onBackground,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = title,
                                style = typography.headlineMd,
                                fontWeight = FontWeight.Bold,
                                color = colors.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            if (isRoot) {
                                if (!isPerTargetApp) {
                                    Box(
                                        modifier = Modifier
                                            .neumorphicInset(cornerRadius = 12.dp, depth = 3.dp)
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                            .align(Alignment.CenterVertically)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = WaexIcons.Layers,
                                                contentDescription = null,
                                                tint = colors.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.config_mode_universal),
                                                style = typography.labelSm,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.onSurface
                                            )
                                        }
                                    }
                                } else {
                                    val currentTarget = visibleTargetApps.find { it.packageName == selectedPackage }
                                        ?: visibleTargetApps.firstOrNull()

                                    if (visibleTargetApps.isEmpty() || currentTarget == null) {
                                        Box(
                                            modifier = Modifier
                                                .neumorphicInset(cornerRadius = 12.dp, depth = 3.dp)
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .align(Alignment.CenterVertically)
                                        ) {
                                            Text(
                                                text = "No Active Target",
                                                style = typography.labelSm,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        val currentLabel = currentTarget.label
                                        val currentIcon = currentTarget.icon

                                        Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                                            Row(
                                                modifier = Modifier
                                                    .neumorphicRaised(cornerRadius = 12.dp, elevation = 3.5.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { showTargetMenu = true }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (currentIcon != null) {
                                                    Image(
                                                        bitmap = currentIcon,
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .size(18.dp)
                                                            .clip(RoundedCornerShape(4.dp))
                                                    )
                                                }
                                                Text(
                                                    text = currentLabel,
                                                    style = typography.labelSm,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colors.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Icon(
                                                    imageVector = WaexIcons.ArrowDropDown,
                                                    contentDescription = null,
                                                    tint = colors.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = showTargetMenu,
                                                onDismissRequest = { showTargetMenu = false },
                                                modifier = Modifier.background(colors.surface)
                                            ) {
                                                visibleTargetApps.forEach { target ->
                                                    val isSelected = selectedPackage == target.packageName
                                                    DropdownMenuItem(
                                                        leadingIcon = {
                                                            if (target.icon != null) {
                                                                Image(
                                                                    bitmap = target.icon,
                                                                    contentDescription = null,
                                                                    modifier = Modifier
                                                                        .size(24.dp)
                                                                        .clip(RoundedCornerShape(6.dp))
                                                                )
                                                            } else {
                                                                Icon(
                                                                    imageVector = WaexIcons.Layers,
                                                                    contentDescription = null,
                                                                    tint = if (isSelected) colors.primary else colors.onSurfaceVariant,
                                                                    modifier = Modifier.size(24.dp)
                                                                )
                                                            }
                                                        },
                                                        text = {
                                                            Column {
                                                                Text(
                                                                    text = target.label,
                                                                    style = typography.bodyMd,
                                                                    color = if (isSelected) colors.primary else colors.onSurface,
                                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                                                )
                                                                Text(
                                                                    text = target.packageName,
                                                                    style = typography.labelSm,
                                                                    color = colors.onSurfaceVariant,
                                                                    fontSize = 11.sp
                                                                )
                                                            }
                                                        },
                                                        trailingIcon = {
                                                            if (isSelected) {
                                                                Icon(
                                                                    imageVector = WaexIcons.Check,
                                                                    contentDescription = null,
                                                                    tint = colors.primary,
                                                                    modifier = Modifier.size(18.dp)
                                                                )
                                                            }
                                                        },
                                                        onClick = {
                                                            chosenPackage = target.packageName
                                                            showTargetMenu = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .neumorphicRaised(cornerRadius = 13.dp, elevation = 4.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .yamikazePressable { navController.navigateTo(Screen.Search) }
                                    .align(Alignment.CenterVertically),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = WaexIcons.Search,
                                    contentDescription = UiText.get(R.string.action_search, "Search"),
                                    tint = colors.onBackground,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (isRoot) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .neumorphicRaised(
                                cornerRadius = 24.dp,
                                elevation = 4.dp,
                                containerColor = colors.surfaceContainerLow
                            )
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                        ) {
                            val totalWidth = maxWidth
                            val columnWidth = totalWidth / 5
                            val activeIndex = pagerState.currentPage.coerceIn(0, BottomTab.entries.lastIndex)
                            val targetOffset = columnWidth * activeIndex
                            val animatedOffset by animateDpAsState(
                                targetValue = targetOffset,
                                animationSpec = YamikazeMotion.defaultSpatial(),
                                label = "tab_highlighter_offset"
                            )

                            Box(
                                modifier = Modifier
                                    .offset(x = animatedOffset)
                                    .size(width = columnWidth, height = 54.dp)
                                    .neumorphicInset(
                                        cornerRadius = 18.dp,
                                        depth = 3.dp,
                                        containerColor = colors.primaryContainer.copy(alpha = 0.85f)
                                    )
                            )

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BottomTab.entries.forEachIndexed { tabIndex, tab ->
                                    val active = tabIndex == activeIndex

                                    val contentColor by animateColorAsState(
                                        targetValue = if (active) colors.primary else colors.onSurfaceVariant,
                                        animationSpec = YamikazeMotion.fastEffects(),
                                        label = "tab_content_color"
                                    )
                                    val iconScale by animateFloatAsState(
                                        targetValue = if (active) 1.12f else 1f,
                                        animationSpec = YamikazeMotion.fastSpatial(),
                                        label = "tab_icon_scale"
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(1f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .yamikazePressable {
                                                val pageIndex = when (tab) {
                                                    BottomTab.HOME -> 0
                                                    BottomTab.PRIVACY -> 1
                                                    BottomTab.MEDIA -> 2
                                                    BottomTab.AUTOMATION -> 3
                                                    BottomTab.STYLES -> 4
                                                }
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(pageIndex)
                                                }
                                            }
                                            .padding(horizontal = 2.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = stringResource(tab.labelRes),
                                            tint = contentColor,
                                            modifier = Modifier
                                                .size(19.dp)
                                                .graphicsLayer {
                                                    scaleX = iconScale
                                                    scaleY = iconScale
                                                }
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = typography.labelSm,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = contentColor,
                                            fontSize = 10.sp,
                                            lineHeight = 11.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
            containerColor = colors.background
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = if (isRoot) paddingValues.calculateTopPadding() else 0.dp,
                        bottom = 0.dp
                    )
            ) {

                val isForward = navController.isLastTransitionForward
                AnimatedContent(
                    targetState = if (currentScreen.isRootScreen) Screen.MainDashboard else currentScreen,
                    transitionSpec = {
                        if (isForward) {
                            (slideInHorizontally(
                                initialOffsetX = { it / 8 },
                                animationSpec = YamikazeMotion.defaultSpatial()
                            ) + fadeIn(
                                animationSpec = YamikazeMotion.fastEffects()
                            ) + scaleIn(
                                initialScale = 0.96f,
                                animationSpec = YamikazeMotion.defaultSpatial()
                            )) togetherWith (slideOutHorizontally(
                                targetOffsetX = { -it / 10 },
                                animationSpec = YamikazeMotion.defaultSpatial()
                            ) + fadeOut(
                                animationSpec = YamikazeMotion.fastEffects()
                            ))
                        } else {
                            (slideInHorizontally(
                                initialOffsetX = { -it / 8 },
                                animationSpec = YamikazeMotion.defaultSpatial()
                            ) + fadeIn(
                                animationSpec = YamikazeMotion.fastEffects()
                            ) + scaleIn(
                                initialScale = 0.96f,
                                animationSpec = YamikazeMotion.defaultSpatial()
                            )) togetherWith (slideOutHorizontally(
                                targetOffsetX = { it / 10 },
                                animationSpec = YamikazeMotion.defaultSpatial()
                            ) + fadeOut(
                                animationSpec = YamikazeMotion.fastEffects()
                            ))
                        }
                    },
                    label = "screen_transition",
                    modifier = Modifier.fillMaxSize()
                ) { targetNavigationState ->
                    val screenToShow = if (targetNavigationState == Screen.MainDashboard) currentScreen else targetNavigationState
                    
                    if (screenToShow.isRootScreen) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { pageIndex ->
                            val pageScreen = when (pageIndex) {
                                0 -> Screen.MainDashboard
                                1 -> Screen.GlobalPrivacySettings
                                2 -> Screen.MediaStatusHub
                                3 -> Screen.AutomationTasker
                                4 -> Screen.StylesSettings
                                else -> Screen.MainDashboard
                            }
                            Box(modifier = Modifier.fillMaxSize()) {
                                WaexAppNavigation(
                                    currentScreen = pageScreen,
                                    targetEpoch = preferenceManager.targetEpoch,
                                    onOpenModal = { activeModal = it },
                                    contactPrivacyList = contactPrivacyList,
                                    onClearContact = { c ->
                                        contactPrivacyList.removeIf { it.id == c.id }
                                        preferenceManager.remove("${c.id}_privacy")
                                        preferenceManager.remove("${c.jid}_privacy")
                                        preferenceManager.remove("per_contact_rules_${c.jid}")
                                    },
                                    onClearAllContacts = {
                                        contactPrivacyList.forEach { c ->
                                            preferenceManager.remove("${c.id}_privacy")
                                            preferenceManager.remove("${c.jid}_privacy")
                                            preferenceManager.remove("per_contact_rules_${c.jid}")
                                        }
                                        contactPrivacyList.clear()
                                    },
                                    onUpdateContact = { updated ->
                                        try {
                                            saveContactPrivacy(preferenceManager, updated)
                                            val idx = contactPrivacyList.indexOfFirst { it.id == updated.id }
                                            if (idx >= 0) contactPrivacyList[idx] = updated
                                        } catch (_: Throwable) {}
                                    }
                                )
                            }
                        }
                    } else {
                        WaexAppNavigation(
                            currentScreen = screenToShow,
                            targetEpoch = preferenceManager.targetEpoch,
                            onOpenModal = { activeModal = it },
                            contactPrivacyList = contactPrivacyList,
                            onClearContact = { c ->
                                contactPrivacyList.removeIf { it.id == c.id }
                                preferenceManager.remove("${c.id}_privacy")
                                preferenceManager.remove("${c.jid}_privacy")
                                preferenceManager.remove("per_contact_rules_${c.jid}")
                            },
                            onClearAllContacts = {
                                contactPrivacyList.forEach { c ->
                                    preferenceManager.remove("${c.id}_privacy")
                                    preferenceManager.remove("${c.jid}_privacy")
                                    preferenceManager.remove("per_contact_rules_${c.jid}")
                                }
                                contactPrivacyList.clear()
                            },
                            onUpdateContact = { updated ->
                                try {
                                    saveContactPrivacy(preferenceManager, updated)
                                    val idx = contactPrivacyList.indexOfFirst { it.id == updated.id }
                                    if (idx >= 0) contactPrivacyList[idx] = updated
                                } catch (_: Throwable) {}
                            }
                        )
                    }
                }
            }
        }
        }

        // Animated Overlay Modals
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Animated overlay background
            AnimatedVisibility(
                visible = activeModal != null,
                enter = fadeIn(animationSpec = tween(durationMillis = 300)),
                exit = fadeOut(animationSpec = tween(durationMillis = 250)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable { activeModal = null }
                )
            }

        }

        // Material 3 Remote Notice Bottom Sheet
        activeNotice?.let { notice ->
            NoticeBottomSheet(
                notice = notice,
                onDismiss = { activeNotice = null }
            )
        }

        // Available Update Bottom Sheet
        val availableUpdate by UpdateCheckCoordinator.availableRelease.collectAsState()
        var downloadingUrl by remember { mutableStateOf<String?>(null) }
        var downloadingVersion by remember { mutableStateOf<String?>(null) }
        var downloadingSha256 by remember { mutableStateOf<String?>(null) }
        var downloadingSize by remember { mutableStateOf(0L) }

        availableUpdate?.let { update ->
            UpdateAvailableBottomSheet(
                release = update,
                onUpdateNow = {
                    val asset = update.defaultAsset
                    if (asset != null) {
                        downloadingUrl = asset.downloadUrl
                        downloadingVersion = update.version
                        downloadingSha256 = asset.sha256
                        downloadingSize = asset.size
                    } else {
                        navController.navigateTo(Screen.ReleaseDetails(update.tagName))
                    }
                    UpdateCheckCoordinator.dismissInAppUpdate()
                },
                onViewDetails = {
                    UpdateCheckCoordinator.dismissInAppUpdate()
                    navController.navigateTo(Screen.ReleaseDetails(update.tagName))
                },
                onDismiss = {
                    UpdateCheckCoordinator.dismissInAppUpdate()
                }
            )
        }

        downloadingUrl?.let { url ->
            val version = downloadingVersion ?: "latest"
            UpdateDownloadSheet(
                url = url,
                version = version,
                expectedSha256 = downloadingSha256,
                expectedSize = downloadingSize,
                onDismiss = {
                    downloadingUrl = null
                    downloadingVersion = null
                    downloadingSha256 = null
                    downloadingSize = 0L
                }
            )
        }
    }
}

@Composable
fun WaexAppNavigation(
    currentScreen: Screen,
    targetEpoch: Int,
    onOpenModal: (String) -> Unit,
    contactPrivacyList: List<ContactPrivacy> = emptyList(),
    onClearContact: (ContactPrivacy) -> Unit = {},
    onClearAllContacts: () -> Unit = {},
    onUpdateContact: (ContactPrivacy) -> Unit = {}
) {
    // Keep this composable subscribed to target changes without keying/recreating
    // the screen tree (scroll and tab state must remain shared).
    targetEpoch
    val navController = LocalWaexNavController.current
    val preferenceManager = LocalWaexPreferenceManager.current
    when (currentScreen) {
        Screen.MainDashboard -> MainDashboardScreen(
            targetEpoch = targetEpoch,
            onOpenModal = onOpenModal
        )
        Screen.DashboardBento -> MainDashboardScreen(
            targetEpoch = targetEpoch,
            onOpenModal = onOpenModal
        )
        Screen.SystemHealth -> SystemHealthScreen()
        Screen.GlobalPrivacySettings -> GlobalPrivacySettingsScreen(
            onOpenModal = onOpenModal,
            targetEpoch = targetEpoch
        )
        Screen.ConversationEnhancements -> ConversationEnhancementsScreen(targetEpoch = targetEpoch)
        Screen.MediaStatusHub -> MediaStatusHubScreen(targetEpoch = targetEpoch)
        Screen.AutomationTasker -> AutomationTaskerScreen(targetEpoch = targetEpoch)
        Screen.AudioTranscription -> AudioTranscriptionScreen()
        Screen.Search -> SearchScreen()
        Screen.StylesSettings -> StylesSettingsScreen(targetEpoch = targetEpoch)
        Screen.PerContactPrivacyList -> PerContactPrivacyListScreen(
            contacts = contactPrivacyList,
            onClearContact = onClearContact,
            onClearAll = onClearAllContacts,
            onUpdateContact = onUpdateContact
        )
        Screen.Changelog -> ChangelogScreen()
        is Screen.ReleaseDetails -> ReleaseDetailsScreen(currentScreen.tagName)
        Screen.About -> AboutScreen()
        Screen.Stargazers -> StargazersScreen()
        Screen.ReportIssue -> ReportIssueScreen()
        Screen.ModuleSettings -> ModuleSettingsScreen()
        Screen.TargetPrefsBackup -> TargetPrefsBackupScreen()
        Screen.HookingModeHelp -> HookingModeHelpScreen()
        Screen.UpdateSettings -> UpdateSettingsScreen()
        Screen.SupportedVersions -> SupportedVersionsScreen()
        is Screen.InstallFromStorage -> InstallFromStorageScreen(packageName = currentScreen.packageName, filePath = currentScreen.filePath)
        is Screen.GetVersion -> GetVersionScreen(packageName = currentScreen.packageName)
        Screen.DeletedMessages -> DeletedMessagesVaultScreen()
        Screen.CallRecordingSettings -> CallRecordingSettingsScreen()
        Screen.TaskerGuide -> TaskerGuideScreen()
        Screen.TaskerHistory -> TaskerHistoryScreen()
        Screen.FloatingBottomBarCustomizer -> FloatingBottomBarCustomizerScreen()
        Screen.NativeFloatingNavigation -> NativeFloatingNavigationScreen()
        Screen.BubbleColors -> BubbleColorsScreen()
        Screen.FilterItems -> FilterItemsScreen()
        Screen.CustomAbProps -> CustomAbPropsScreen(
            prefs = preferenceManager,
            onBack = navController::popBack,
            onEdit = { index -> navController.navigateTo(Screen.CustomAbPropEditor(index)) }
        )
        is Screen.CustomAbPropEditor -> CustomAbPropEditorScreen(
            index = currentScreen.index,
            prefs = preferenceManager,
            onBack = navController::popBack
        )
        is Screen.InjectedHooks -> InjectedHooksScreen(packageName = currentScreen.packageName, appName = currentScreen.appName)
    }
}



data class ContactPrivacy(
    val id: String,
    val name: String,
    val jid: String,
    val hideSeen: Boolean = false,
    val hideTyping: Boolean = false,
    val hideRecording: Boolean = false,
    val antiRevoke: Boolean = false,
    val freezeLastSeen: Boolean = false,
    val scope: String = "always", // "always" | "scheduled" | "temporary"
    val startHour: Int = 9,
    val endHour: Int = 18
)

/** Update only the controls owned by the manager's per-contact editor. */
private fun saveContactPrivacy(preferenceManager: WaexPreferenceManager, updated: ContactPrivacy) {
    // Match CustomPrivacyHook's existing first-non-null precedence. Read at save
    // time so a call/status rule changed after opening this editor is preserved.
    // A malformed authoritative document must fail before any preference write.
    val currentRules = preferenceManager.getString("${updated.id}_privacy", null)
        ?: preferenceManager.getString("${updated.jid}_privacy", null)
        ?: preferenceManager.getString("per_contact_rules_${updated.jid}", null)
    val json = if (currentRules == null) org.json.JSONObject() else org.json.JSONObject(currentRules)
    if (!json.has("name")) json.put("name", updated.name)
    json.put("HideSeen", updated.hideSeen)
    json.put("HideTyping", updated.hideTyping)
    json.put("HideRecording", updated.hideRecording)
    json.put("AntiRevoke", updated.antiRevoke)
    // This legacy field is independent of BlockCall. The public hooks currently
    // consume only the global freeze-last-seen preferences.
    json.put("FreezeLastSeen", updated.freezeLastSeen)
    json.put("scope", updated.scope)
    val jsonStr = json.toString()
    preferenceManager.putString("${updated.id}_privacy", jsonStr)
    preferenceManager.putString("${updated.jid}_privacy", jsonStr)
    preferenceManager.putString("per_contact_rules_${updated.jid}", jsonStr)
}

fun loadContactPrivacyList(context: Context, preferenceManager: WaexPreferenceManager): List<ContactPrivacy> {
    val list = mutableListOf<ContactPrivacy>()
    val all = preferenceManager.all ?: return list
    val seen = mutableSetOf<String>()

    for ((key, value) in all) {
        if (key.endsWith("_privacy") && value is String) {
            val raw = key.removeSuffix("_privacy")
            val number = raw.substringBefore("@").substringBefore(":")
            if (number.isEmpty() || number == "custom" || number == "call" || number == "global" || !seen.add(number)) continue

            try {
                val json = JSONObject(value)
                val isGroup = raw.contains("@g.us") || number.contains("-")
                val isLid = number.length >= 14 && !isGroup
                val jid = if (raw.contains("@")) raw else if (isGroup) "$number@g.us" else if (isLid) "$number@lid" else "$number@s.whatsapp.net"
                val rawStoredName = json.optString("name", "")
                val phoneHint = json.optString("phone", "")

                val resolvedName = ContactNameResolver.resolveName(context, jid, rawStoredName, phoneHint)

                list.add(
                    ContactPrivacy(
                        id = number,
                        name = resolvedName,
                        jid = jid,
                        hideSeen = json.optBoolean("HideSeen", false),
                        hideTyping = json.optBoolean("HideTyping", false),
                        hideRecording = json.optBoolean("HideRecording", false),
                        antiRevoke = json.optBoolean("AntiRevoke", false),
                        freezeLastSeen = json.optBoolean("FreezeLastSeen", false),
                        scope = json.optString("scope", "always")
                    )
                )
            } catch (_: Throwable) {}
        }
    }
    return list
}
