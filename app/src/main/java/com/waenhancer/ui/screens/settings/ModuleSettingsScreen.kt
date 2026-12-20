 package com.waenhancer.ui.screens.settings

import com.waenhancer.ui.components.ReleaseKindChip
import com.waenhancer.ui.components.WaexSheetTitle
import com.waenhancer.ui.components.YamikazeActionRow
import com.waenhancer.ui.components.YamikazeRippleBackdrop
import com.waenhancer.ui.components.YamikazeSectionLabel
import com.waenhancer.ui.components.YamikazeSegmentedCardRow
import com.waenhancer.ui.components.YamikazeSurfaceCard
import com.waenhancer.ui.components.neumorphicInset
import com.waenhancer.ui.components.neumorphicRaised
import com.waenhancer.ui.components.yamikazePressable

import android.app.Activity
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waenhancer.app.BuildConfig
import com.waenhancer.app.R
import com.waenhancer.config.HookingModePolicy
import com.waenhancer.config.PreferenceSchema
import com.waenhancer.ui.components.BannerType
import com.waenhancer.ui.components.StitchSwitch
import com.waenhancer.ui.components.WaexInfoBanner
import com.waenhancer.ui.components.WaexModalBottomSheet
import com.waenhancer.ui.components.WaexTopBar
import com.waenhancer.ui.designsystem.InterfaceSize
import com.waenhancer.ui.designsystem.LocalInterfaceSize
import com.waenhancer.ui.designsystem.LocalInterfaceSizeUpdater
import com.waenhancer.ui.designsystem.LocalThemeMode
import com.waenhancer.ui.designsystem.LocalThemeModeUpdater
import com.waenhancer.ui.designsystem.WaexIcons
import com.waenhancer.ui.designsystem.WaexTheme
import com.waenhancer.ui.navigation.LocalWaexNavController
import com.waenhancer.ui.navigation.LocalWaexPreferenceManager
import com.waenhancer.ui.navigation.Screen
import com.waenhancer.utils.LocaleHelper
import com.waenhancer.utils.UiText
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModuleSettingsScreen() {
    val navController = LocalWaexNavController.current
    val preferences = LocalWaexPreferenceManager.current
    val context = LocalContext.current
    val themeMode = LocalThemeMode.current
    val updateThemeMode = LocalThemeModeUpdater.current
    val interfaceSize = LocalInterfaceSize.current
    val updateInterfaceSize = LocalInterfaceSizeUpdater.current
    val colors = WaexTheme.colors
    val spacing = WaexTheme.spacing
    val typography = WaexTheme.typography

    var showThemeSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showHookingModeSheet by remember { mutableStateOf(false) }
    var showConfigModeSheet by remember { mutableStateOf(false) }

    var configMode by remember {
        mutableStateOf(preferences.getString("module_config_mode", "Universal"))
    }
    var hookingMode by remember {
        mutableStateOf(
            HookingModePolicy.normalize(
                preferences.getString(HookingModePolicy.KEY, HookingModePolicy.BALANCED),
                true
            )
        )
    }

    var currentLangCode by remember {
        mutableStateOf(LocaleHelper.getSelectedLanguageCode(context))
    }

    Scaffold(
        topBar = {
            WaexTopBar(
                title = stringResource(R.string.module_settings_title),
                onBackClick = navController::popBack
            )
        },
        containerColor = colors.background
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.pageMargin, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            HeroEngineCard(
                version = BuildConfig.VERSION_NAME
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                YamikazeSectionLabel(title = "Hooking and engine", eyebrowTag = "01")

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    YamikazeSegmentedCardRow(index = 0, count = 2) {
                        YamikazeActionRow(
                            icon = WaexIcons.AutoMode,
                            title = "Hooking mode",
                            subtitle = "Controls when safe visual hooks are loaded into WhatsApp",
                            badge = hookingModeLabel(hookingMode),
                            onHelpClick = {
                                navController.navigateTo(Screen.HookingModeHelp)
                            },
                            showDivider = false,
                            onClick = { showHookingModeSheet = true }
                        )
                    }
                    YamikazeSegmentedCardRow(index = 1, count = 2) {
                        YamikazeActionRow(
                            icon = WaexIcons.Layers,
                            title = stringResource(R.string.config_mode_title),
                            subtitle = stringResource(R.string.config_mode_desc),
                            badge = configMode,
                            showDivider = false,
                            onClick = { showConfigModeSheet = true }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                YamikazeSectionLabel(title = "Appearance and display", eyebrowTag = "02")

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    YamikazeSegmentedCardRow(index = 0, count = 2) {
                        YamikazeActionRow(
                            icon = themeIcon(themeMode),
                            title = stringResource(R.string.app_theme_title),
                            subtitle = stringResource(R.string.app_theme_desc),
                            value = themeLabel(themeMode),
                            showDivider = false,
                            onClick = { showThemeSheet = true }
                        )
                    }
                    YamikazeSegmentedCardRow(index = 1, count = 2) {
                        InlineInterfaceSizeRow(
                            selectedSize = interfaceSize,
                            onSizeSelected = updateInterfaceSize
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                YamikazeSectionLabel(title = "System and updates", eyebrowTag = "03")

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    YamikazeSegmentedCardRow(index = 0, count = 4) {
                        YamikazeActionRow(
                            icon = WaexIcons.SystemUpdate,
                            title = stringResource(R.string.update_settings_title),
                            subtitle = stringResource(R.string.update_settings_desc),
                            showDivider = false,
                            onClick = { navController.navigateTo(Screen.UpdateSettings) }
                        )
                    }
                    YamikazeSegmentedCardRow(index = 1, count = 4) {
                        YamikazeActionRow(
                            icon = Icons.Rounded.SettingsBackupRestore,
                            title = "Backup app settings",
                            subtitle = "Export one WhatsApp's settings and restore them into another",
                            showDivider = false,
                            onClick = { navController.navigateTo(Screen.TargetPrefsBackup) }
                        )
                    }
                    YamikazeSegmentedCardRow(index = 2, count = 4) {
                        YamikazeActionRow(
                            icon = Icons.Rounded.Language,
                            title = stringResource(R.string.app_language_title),
                            subtitle = stringResource(R.string.app_language_desc),
                            value = LocaleHelper.getLanguageDisplayName(currentLangCode),
                            showDivider = false,
                            onClick = { showLanguageSheet = true }
                        )
                    }
                    YamikazeSegmentedCardRow(index = 3, count = 4) {
                        YamikazeActionRow(
                            icon = WaexIcons.Info,
                            title = stringResource(R.string.about_title),
                            subtitle = "Credits, contributors, and Apache 2.0 license",
                            showDivider = false,
                            onClick = { navController.navigateTo(Screen.About) }
                        )
                    }
                }
            }

            if (BuildConfig.IS_DEBUG_VARIANT) {
                var forceTargetDebuggable by remember {
                    mutableStateOf(preferences.getBoolean(PreferenceSchema.KEY_FORCE_TARGET_DEBUGGABLE, false))
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    YamikazeSectionLabel(title = "Developer options", eyebrowTag = "04")

                    YamikazeSegmentedCardRow(index = 0, count = 1) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.BugReport,
                            iconTint = colors.onSurfaceVariant,
                            title = "Make target apps debuggable",
                            subtitle = "Forces JDWP debugger and debug flags on target WhatsApp applications",
                            checked = forceTargetDebuggable,
                            onCheckedChange = { isChecked ->
                                forceTargetDebuggable = isChecked
                                preferences.putBoolean(PreferenceSchema.KEY_FORCE_TARGET_DEBUGGABLE, isChecked)
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = forceTargetDebuggable,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        WaexInfoBanner(
                            title = "Scope and restart required",
                            message = "Ensure Yamikaze has 'System Framework' (android) enabled under its scope in LSPosed. Force-stop and restart WhatsApp for debugging to take effect.",
                            bannerType = BannerType.INFO
                        )
                    }

                    WaexInfoBanner(
                        title = "Developer notice",
                        message = "This option allows external debuggers to attach to WhatsApp. Only enable if you need active memory analysis.",
                        bannerType = BannerType.WARNING
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showThemeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val modes = listOf("System", "Light", "Dark") +
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) listOf("Monet") else emptyList()

        WaexModalBottomSheet(
            onDismissRequest = { showThemeSheet = false },
            sheetState = sheetState
        ) {
            val sheetDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides sheetDensity) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WaexSheetTitle(
                        text = stringResource(R.string.choose_app_theme),
                        modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                    )
                    modes.forEach { mode ->
                        val selected = mode == themeMode
                        SelectionOptionCard(
                            title = themeLabel(mode),
                            icon = themeIcon(mode),
                            selected = selected,
                            onClick = {
                                updateThemeMode(mode)
                                showThemeSheet = false
                            }
                        )
                    }
                }
            }
        }
    }

    // ─── HOOKING MODE MODAL BOTTOM SHEET ─────────────────────────────────────
    if (showHookingModeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        WaexModalBottomSheet(
            onDismissRequest = { showHookingModeSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WaexSheetTitle(
                    text = "Hooking mode",
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Core privacy, anti-revoke, and call features always load at startup to prevent missing background events.",
                    style = typography.bodySm,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                hookingModeOptions().forEach { option ->
                    val selected = option.first == hookingMode

                    DetailedOptionCard(
                        title = option.second,
                        description = option.third,
                        selected = selected,
                        onClick = {
                            hookingMode = option.first
                            preferences.putString(HookingModePolicy.KEY, option.first)
                            showHookingModeSheet = false
                            if (option.first == HookingModePolicy.CUSTOMIZED) {
                                navController.navigateTo(Screen.HookingModeHelp)
                            }
                        }
                    )
                }
            }
        }
    }

    // ─── CONFIG MODE MODAL BOTTOM SHEET ──────────────────────────────────────
    if (showConfigModeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val configModes = listOf(
            Triple(
                "Universal",
                stringResource(R.string.config_mode_universal),
                stringResource(R.string.config_mode_universal_desc)
            ),
            Triple(
                "Per Target App",
                stringResource(R.string.config_mode_per_target_app),
                stringResource(R.string.config_mode_per_target_app_desc)
            )
        )

        WaexModalBottomSheet(
            onDismissRequest = { showConfigModeSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WaexSheetTitle(
                    text = stringResource(R.string.config_mode_title),
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                )
                configModes.forEach { mode ->
                    val selected = mode.first == configMode
                    DetailedOptionCard(
                        title = mode.second,
                        description = mode.third,
                        selected = selected,
                        onClick = {
                            configMode = mode.first
                            preferences.putString("module_config_mode", mode.first)
                            showConfigModeSheet = false
                        }
                    )
                }
            }
        }
    }

    // ─── LANGUAGE MODAL BOTTOM SHEET ─────────────────────────────────────────
    if (showLanguageSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        WaexModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            sheetState = sheetState
        ) {
            val sheetDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides sheetDensity) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        WaexSheetTitle(
                            text = stringResource(R.string.choose_app_language),
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )
                    }

                    items(LocaleHelper.SUPPORTED_LANGUAGES, key = { it.code }) { lang ->
                        val selected = lang.code == currentLangCode
                        Surface(
                            shape = WaexTheme.radius.mdShape,
                            color = if (selected) colors.primary.copy(alpha = 0.10f) else colors.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.primary.copy(alpha = 0.75f) else colors.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentLangCode = lang.code
                                    LocaleHelper.applyLanguage(context, lang.code)
                                    showLanguageSheet = false
                                    (context as? Activity)?.recreate()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = LocaleHelper.getLanguageDisplayName(lang.code),
                                        style = typography.bodyMd,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) colors.primary else colors.onSurface
                                    )
                                    if (LocaleHelper.getLanguageExplanation(lang.code) != LocaleHelper.getLanguageDisplayName(lang.code)) {
                                        Text(
                                            text = LocaleHelper.getLanguageExplanation(lang.code),
                                            style = typography.bodySm,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = WaexIcons.Check,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroEngineCard(
    version: String
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    YamikazeSurfaceCard {
        Box(modifier = Modifier.fillMaxWidth()) {
            YamikazeRippleBackdrop(modifier = Modifier.matchParentSize())
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .neumorphicRaised(cornerRadius = 15.dp, elevation = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_app_logo),
                            contentDescription = "Yamikaze",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        WaexSheetTitle("Yamikaze")
                        Text(
                            text = "Maintained by Nikhil Yadav (@yadavnikhil03)",
                            style = typography.bodySm,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .neumorphicInset(cornerRadius = 10.dp, depth = 3.dp, containerColor = colors.primaryContainer)
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "v$version",
                            style = typography.labelSm,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ReleaseKindChip(versionName = version)
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .neumorphicInset(cornerRadius = 13.dp, depth = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typography.bodyMd,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = typography.bodySm,
                color = colors.onSurfaceVariant
            )
        }

        Spacer(Modifier.width(10.dp))

        StitchSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun InlineInterfaceSizeRow(
    selectedSize: InterfaceSize,
    onSizeSelected: (InterfaceSize) -> Unit
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography
    val sizes = InterfaceSize.entries
    var sliderPosition by remember(selectedSize) { mutableStateOf(selectedSize.ordinal.toFloat()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .neumorphicInset(cornerRadius = 13.dp, depth = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = WaexIcons.Smartphone,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.interface_size_title),
                    style = typography.bodyMd,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.interface_size_desc),
                    style = typography.bodySm,
                    color = colors.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .neumorphicInset(cornerRadius = 10.dp, depth = 2.5.dp, containerColor = colors.primaryContainer)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = interfaceSizeLabel(selectedSize),
                    style = typography.labelSm,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimaryContainer
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Slider(
            value = sliderPosition,
            onValueChange = { sliderPosition = it },
            onValueChangeFinished = {
                val newSize = sizes[sliderPosition.roundToInt().coerceIn(sizes.indices)]
                sliderPosition = newSize.ordinal.toFloat()
                if (newSize != selectedSize) onSizeSelected(newSize)
            },
            valueRange = 0f..(sizes.lastIndex.toFloat()),
            steps = sizes.size - 2,
            colors = SliderDefaults.colors(
                thumbColor = colors.primary,
                activeTrackColor = colors.primary,
                inactiveTrackColor = colors.outlineVariant
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            sizes.forEach { size ->
                val isSelected = size == selectedSize
                Text(
                    text = interfaceSizeLabel(size),
                    style = typography.labelSm,
                    color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                    textAlign = when (size) {
                        InterfaceSize.COMPACT -> TextAlign.Start
                        InterfaceSize.LARGE -> TextAlign.End
                        else -> TextAlign.Center
                    },
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SelectionOptionCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selected) {
                    Modifier.neumorphicInset(cornerRadius = 18.dp, depth = 4.dp, containerColor = colors.primaryContainer)
                } else {
                    Modifier.neumorphicRaised(cornerRadius = 18.dp, elevation = 4.dp)
                }
            )
            .clip(RoundedCornerShape(18.dp))
            .yamikazePressable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                style = typography.bodyLg,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DetailedOptionCard(
    title: String,
    description: String,
    selected: Boolean,
    isProBadge: Boolean = false,
    isProUnlocked: Boolean = false,
    onClick: () -> Unit
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selected) {
                    Modifier.neumorphicInset(cornerRadius = 18.dp, depth = 4.dp, containerColor = colors.primaryContainer)
                } else {
                    Modifier.neumorphicRaised(cornerRadius = 18.dp, elevation = 4.dp)
                }
            )
            .clip(RoundedCornerShape(18.dp))
            .yamikazePressable(onClick = onClick)
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = typography.bodyLg,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = description,
                style = typography.bodySm,
                color = colors.onSurfaceVariant
            )
        }
    }
}

// ─── HELPERS ────────────────────────────────────────────────────────────────

private fun hookingModeOptions(): List<Triple<String, String, String>> = listOf(
    Triple(
        HookingModePolicy.LIGHTWEIGHT,
        "Lightweight",
        "Ultra-Low RAM Usage (<80 MB) · Hooks load lazily per screen."
    ),
    Triple(
        HookingModePolicy.BALANCED,
        "Balanced (recommended)",
        "Moderate RAM Usage (~180 MB) · Home UI at startup, other hooks load lazily."
    ),
    Triple(
        HookingModePolicy.COMPATIBILITY,
        "Maximum compatibility",
        "High RAM Usage (~500 MB+) · All hooks pre-loaded at startup."
    ),
    Triple(
        HookingModePolicy.CUSTOMIZED,
        "Customized",
        "Choose Startup or Lazy loading for each feature. Defaults match Balanced."
    )
)

private fun hookingModeLabel(mode: String): String = when (mode) {
    HookingModePolicy.COMPATIBILITY -> "Max"
    HookingModePolicy.LIGHTWEIGHT -> "Lightweight"
    HookingModePolicy.CUSTOMIZED -> "Customized"
    else -> "Balanced"
}

private fun themeIcon(mode: String) = when (mode) {
    "Light" -> WaexIcons.LightMode
    "Dark" -> WaexIcons.DarkMode
    "Monet" -> WaexIcons.Palette
    else -> WaexIcons.AutoMode
}

@Composable
private fun themeLabel(mode: String) = when (mode) {
    "System" -> stringResource(R.string.theme_follow_system)
    "Light" -> stringResource(R.string.theme_light)
    "Dark" -> stringResource(R.string.theme_dark)
    "Monet" -> stringResource(R.string.theme_monet)
    else -> mode
}

@Composable
private fun interfaceSizeLabel(size: InterfaceSize) = when (size) {
    InterfaceSize.COMPACT -> stringResource(R.string.interface_size_compact)
    InterfaceSize.STANDARD -> stringResource(R.string.interface_size_standard)
    InterfaceSize.COMFORTABLE -> stringResource(R.string.interface_size_comfortable)
    InterfaceSize.LARGE -> stringResource(R.string.interface_size_large)
}
