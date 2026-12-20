 package com.waenhancer.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import com.waenhancer.ui.components.YamikazeSectionLabel
import com.waenhancer.ui.components.neumorphicRaised
import com.waenhancer.ui.components.yamikazePressable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.waenhancer.app.R
import com.waenhancer.config.FeatureCatalog
import com.waenhancer.config.FeatureItem
import com.waenhancer.ui.components.WaexEmptyState
import com.waenhancer.ui.components.WaexSearchBar
import com.waenhancer.ui.designsystem.WaexIcons
import com.waenhancer.ui.designsystem.WaexTheme
import com.waenhancer.ui.navigation.LocalWaexNavController
import com.waenhancer.ui.navigation.Screen
import com.waenhancer.utils.LocalizationHelper
import com.waenhancer.utils.UiText

typealias SearchablePreference = FeatureItem

/**
 * A standalone manager screen that Search can jump to directly. The preference catalog only knows
 * keys rendered inside a settings tab, so screens like "Backup app settings" are listed here instead
 * and navigated to with [navigateTo] rather than [navigateToPreference].
 */
private data class SearchableDestination(
    val title: String,
    val description: String,
    val tabLabel: String,
    val keywords: String,
    val screen: Screen
)

private val screenDestinations = listOf(
    SearchableDestination(
        title = "Module Settings & Appearance",
        description = "Theme (Light, Dark, Monet), interface size, language, and hooking mode",
        tabLabel = "Module",
        keywords = "theme monet dark light system color appearance interface size font language hooking mode module",
        screen = Screen.ModuleSettings
    ),
    SearchableDestination(
        title = "Backup app settings",
        description = "Export one WhatsApp's settings and restore them into another clone or reinstall",
        tabLabel = "Module",
        keywords = "backup restore export import settings preferences shared prefs migrate transfer " +
            "clone reinstall appearance data usage auto download move copy savefile waexprefs",
        screen = Screen.TargetPrefsBackup
    ),
    SearchableDestination(
        title = "Update settings",
        description = "Release channel (Stable, Beta, Nightly), auto-check frequency, and update behavior",
        tabLabel = "Updates",
        keywords = "update updates release channel stable beta nightly check frequency downgrade",
        screen = Screen.UpdateSettings
    ),
    SearchableDestination(
        title = "Supported WhatsApp versions",
        description = "Compatibility rules, version checks, and WhatsApp APK downloader/installer",
        tabLabel = "System",
        keywords = "supported versions compatibility bypass rules apk install whatsapp version",
        screen = Screen.SupportedVersions
    ),
    SearchableDestination(
        title = "Deleted messages vault",
        description = "Browse preserved anti-revoke messages and restored chats",
        tabLabel = "Privacy",
        keywords = "deleted messages anti revoke vault preserved chats history",
        screen = Screen.DeletedMessages
    ),
    SearchableDestination(
        title = "System health & diagnostics",
        description = "Inspect LSPosed scope, framework status, Hide My Applist, and DenyList",
        tabLabel = "System",
        keywords = "system health diagnostics root lsposed hma hide my applist denylist zygisk",
        screen = Screen.SystemHealth
    ),
    SearchableDestination(
        title = "Custom AB props",
        description = "Override WhatsApp A/B experiment properties",
        tabLabel = "Module",
        keywords = "custom ab props flags experiments overrides",
        screen = Screen.CustomAbProps
    ),
    SearchableDestination(
        title = "Changelog",
        description = "Browse Yamikaze release notes and version history",
        tabLabel = "Updates",
        keywords = "changelog release notes history version",
        screen = Screen.Changelog
    ),
    SearchableDestination(
        title = "Report an issue",
        description = "Copy environment details, export redacted diagnostics, and open GitHub Issues",
        tabLabel = "Support",
        keywords = "report issue bug diagnostics logs support github",
        screen = Screen.ReportIssue
    ),
    SearchableDestination(
        title = "About & Credits",
        description = "Maintainer info, upstream attribution, contributors, and Apache 2.0 license",
        tabLabel = "About",
        keywords = "about credits maintainer contributor nikhil yadav yadavnikhil03 mubashar license github",
        screen = Screen.About
    )
)

private const val DESTINATIONS_SECTION = "Module settings"

private val preferenceSearchAliases = mapOf(
    "chat_filters" to "chat search display search bar search icon hide search no search chatfilter",
    "custom_theme" to "theme themes library import theme zip package css style stylesheet custom theme wallpaper colors appearance",
    "anti_revoke" to "show as deleted native deleted message layout"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen() {
    val context = LocalContext.current
    val colors = WaexTheme.colors
    val spacing = WaexTheme.spacing
    val typography = WaexTheme.typography
    val navController = LocalWaexNavController.current

    var query by remember { mutableStateOf("") }
    val preferenceRegistry = FeatureCatalog.ALL_FEATURES
    val filteredPreferences = remember(query, context) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            preferenceRegistry
        } else {
            val terms = trimmed.lowercase().split("\\s+".toRegex()).filter { it.isNotEmpty() }
            preferenceRegistry.filter { preference ->
                val haystack = buildString {
                    append(LocalizationHelper.getTitle(context, preference))
                    append(' ')
                    append(LocalizationHelper.getDesc(context, preference))
                    append(' ')
                    append(LocalizationHelper.getSection(context, preference))
                    append(' ')
                    append(LocalizationHelper.getTabTitle(context, preference.tabId))
                    append(' ')
                    append(preference.key)
                    append(' ')
                    append(preferenceSearchAliases[preference.key].orEmpty())
                }.lowercase()
                terms.all(haystack::contains)
            }
        }
    }
    val groupedPreferences = remember(filteredPreferences, context) {
        filteredPreferences.groupBy { LocalizationHelper.getSection(context, it) }
    }
    val filteredDestinations = remember(query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            screenDestinations
        } else {
            val terms = trimmed.lowercase().split("\\s+".toRegex()).filter { it.isNotEmpty() }
            screenDestinations.filter { destination ->
                val haystack = "${destination.title} ${destination.description} ${destination.keywords}".lowercase()
                terms.all(haystack::contains)
            }
        }
    }
    val hasResults = filteredPreferences.isNotEmpty() || filteredDestinations.isNotEmpty()

    Scaffold(
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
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
                                .yamikazePressable(onClick = navController::popBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = WaexIcons.Back,
                                contentDescription = UiText.get(R.string.action_back, "Back"),
                                tint = colors.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        WaexSearchBar(
                            query = query,
                            onQueryChange = { query = it },
                            placeholder = stringResource(R.string.search_placeholder),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = colors.outlineVariant.copy(alpha = 0.55f)
                    )
                }
            }
        },
        containerColor = colors.background
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            if (!hasResults) {
                WaexEmptyState(
                    title = stringResource(R.string.no_results_found),
                    description = stringResource(R.string.no_results_description),
                    icon = WaexIcons.Search,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (filteredDestinations.isNotEmpty()) {
                        stickyHeader(key = "section_destinations") {
                            SearchSectionHeader(DESTINATIONS_SECTION)
                        }
                        items(filteredDestinations, key = { "dest_${it.screen.route}" }) { destination ->
                            SearchDestinationRow(
                                destination = destination,
                                onClick = { navController.navigateTo(destination.screen) }
                            )
                        }
                    }
                    groupedPreferences.forEach { (section, preferences) ->
                        stickyHeader(key = "section_$section") {
                            SearchSectionHeader(section)
                        }
                        items(preferences, key = { it.key }) { preference ->
                            SearchResultRow(
                                preference = preference,
                                onClick = {
                                    navController.navigateToPreference(
                                        tabIndex = preference.tabIndex,
                                        subTabId = preference.subTabId,
                                        preferenceKey = preference.key
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(section: String) {
    val colors = WaexTheme.colors
    val spacing = WaexTheme.spacing

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .padding(horizontal = spacing.pageMargin, vertical = 10.dp)
    ) {
        YamikazeSectionLabel(title = section)
    }
}

@Composable
private fun SearchDestinationRow(
    destination: SearchableDestination,
    onClick: () -> Unit
) {
    val colors = WaexTheme.colors
    val spacing = WaexTheme.spacing
    val typography = WaexTheme.typography
    val radius = WaexTheme.radius

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = spacing.pageMargin)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp, end = spacing.pageMargin, bottom = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = destination.title,
                    style = typography.titleMd,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = destination.description,
                    style = typography.bodyMd,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                color = colors.primaryContainer,
                contentColor = colors.primary,
                shape = radius.fullShape,
                modifier = Modifier.widthIn(max = 96.dp)
            ) {
                Text(
                    text = destination.tabLabel,
                    style = typography.labelSm,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = WaexIcons.ChevronRight,
                contentDescription = null,
                tint = colors.outline,
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)
    }
}

@Composable
private fun SearchResultRow(
    preference: SearchablePreference,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val colors = WaexTheme.colors
    val spacing = WaexTheme.spacing
    val typography = WaexTheme.typography
    val radius = WaexTheme.radius

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = spacing.pageMargin)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp, end = spacing.pageMargin, bottom = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = LocalizationHelper.getTitle(context, preference),
                    style = typography.titleMd,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = LocalizationHelper.getDesc(context, preference),
                    style = typography.bodyMd,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                color = colors.primaryContainer,
                contentColor = colors.primary,
                shape = radius.fullShape,
                modifier = Modifier.widthIn(max = 96.dp)
            ) {
                Text(
                    text = LocalizationHelper.getTabTitle(context, preference.tabId),
                    style = typography.labelSm,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = WaexIcons.ChevronRight,
                contentDescription = null,
                tint = colors.outline,
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)
    }
}
