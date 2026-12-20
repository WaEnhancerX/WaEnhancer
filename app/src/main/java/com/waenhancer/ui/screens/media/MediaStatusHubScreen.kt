 package com.waenhancer.ui.screens.media

import com.waenhancer.ui.components.YamikazeBentoTile
import com.waenhancer.ui.components.YamikazeCategoryJumpRow
import com.waenhancer.ui.components.YamikazeMotion
import com.waenhancer.ui.components.YamikazeQuickFilterBar
import com.waenhancer.ui.components.YamikazeSegmentedCardRow
import com.waenhancer.ui.components.YamikazeSurfaceCard
import com.waenhancer.ui.components.neumorphicInset
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.waenhancer.utils.UiText

import com.waenhancer.app.R
import androidx.compose.ui.res.stringResource

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.PaddingValues
import com.waenhancer.ui.components.WaexCategoryHeader
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import kotlin.math.roundToInt
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waenhancer.ui.components.StitchSwitch
import com.waenhancer.ui.designsystem.WaexIcons
import com.waenhancer.ui.designsystem.WaexTheme
import android.widget.Toast
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.waenhancer.config.FeatureCatalog
import com.waenhancer.config.FeatureItem
import com.waenhancer.ui.navigation.LocalWaexNavController
import com.waenhancer.utils.LocalizationHelper
import kotlinx.coroutines.delay
import androidx.compose.foundation.BorderStroke
import com.waenhancer.ui.navigation.LocalWaexPreferenceManager
import com.waenhancer.ui.navigation.Screen


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaStatusHubScreen(targetEpoch: Int = 0) {
    val colors = WaexTheme.colors
    val spacing = WaexTheme.spacing
    val typography = WaexTheme.typography
    val radius = WaexTheme.radius

    val navController = LocalWaexNavController.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var activeJumpId by remember { mutableStateOf<String?>(null) }

    val preferenceManager = LocalWaexPreferenceManager.current
    val mediaKeys = remember {
        listOf(
            "statusdowload", "status_downloader", "videoquality", "imagequality",
            "media_upload_quality",
            "download_profile", "download_video_note",
            "downloadviewonce", "download_view_once", "media_preview", "enable_media_preview",
            "parallel_downloading"
        )
    }

    val expandedSections = remember { mutableStateMapOf<String, Boolean>() }

    val mediaGroups = remember {
        FeatureCatalog.groupsFor(2, null).map { group ->
            MediaGroup(group.id, if (group.id == "media_quality_status") WaexIcons.Image else WaexIcons.Folder, group.items())
        }
    }

    val density = LocalDensity.current

    LaunchedEffect(navController.scrollToTargetKey) {
        val target = navController.scrollToTargetKey
        if (target != null) {
            delay(100)
            val groupIdx = mediaGroups.indexOfFirst { grp -> grp.items.any { it.key == target } }
            if (groupIdx != -1) {
                val group = mediaGroups[groupIdx]
                expandedSections[group.title] = true
                val itemIdx = group.items.indexOfFirst { it.key == target }.coerceAtLeast(0)
                val cardIndex = 2 + (groupIdx * 2)
                val estimatedRowHeight = with(density) { 72.dp.roundToPx() }
                val offsetPx = itemIdx * estimatedRowHeight
                listState.animateScrollToItem(cardIndex, offsetPx)
            }
            navController.scrollToTargetKey = null
        }
    }

    LaunchedEffect(navController.highlightTargetKey) {
        val target = navController.highlightTargetKey
        if (target != null) {
            delay(2000)
            if (navController.highlightTargetKey == target) {
                navController.highlightTargetKey = null
            }
        }
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    fun readMediaKey(key: String): Boolean {
        // The UI must reflect the settings consumed by hooks, not stale legacy aliases.
        if (key == "media_upload_quality"
            || key == "downloadviewonce" || key == "download_view_once") {
            return MediaQuickSettingPolicy.isEnabled(key) { storedKey ->
                preferenceManager.getBoolean(storedKey, false)
            }
        }
        return preferenceManager.getBoolean(key, false)
    }

    val settingsState = remember(preferenceManager, targetEpoch) {
        mutableStateMapOf<String, Boolean>().apply {
            mediaKeys.forEach { key -> put(key, readMediaKey(key)) }
        }
    }
    var saveProfileDuplicates by remember(preferenceManager, targetEpoch) {
        mutableStateOf(preferenceManager.getBoolean("download_profile_save_duplicates", true))
    }
    var saveStatusDuplicates by remember(preferenceManager, targetEpoch) {
        mutableStateOf(preferenceManager.getBoolean("status_download_save_duplicates", true))
    }
    var parallelConnections by remember(preferenceManager, targetEpoch) {
        mutableStateOf(preferenceManager.getInt("parallel_downloading_connections", 4))
    }

    // Refresh after returning from another settings screen (e.g. the Calls hub).
    // Never auto-migrate a legacy call_recording=true value into the recorder key:
    // that could enable audio recording without a new user action.
    DisposableEffect(lifecycleOwner, preferenceManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                mediaKeys.forEach { key -> settingsState[key] = readMediaKey(key) }
                saveProfileDuplicates = preferenceManager.getBoolean("download_profile_save_duplicates", true)
                saveStatusDuplicates = preferenceManager.getBoolean("status_download_save_duplicates", true)
                parallelConnections = preferenceManager.getInt("parallel_downloading_connections", 4)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val updatePreference: (String, Boolean) -> Unit = { key, value ->
        val changes = MediaQuickSettingPolicy.changesFor(key, value)
        if (preferenceManager.putBooleans(changes)) {
            // Read back committed canonical values. Both switches and row click
            // handlers use settingsState, so never show a failed save as successful.
            mediaKeys.forEach { mediaKey -> settingsState[mediaKey] = readMediaKey(mediaKey) }
        } else {
            Toast.makeText(context, UiText.get(R.string.waex_ui_unable_to_save_setting, "Unable to save setting"), Toast.LENGTH_SHORT).show()
        }
    }

    var filterQuery by remember { mutableStateOf("") }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "filter_bar") {
            Column(
                modifier = Modifier.padding(horizontal = spacing.pageMargin),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                YamikazeQuickFilterBar(
                    query = filterQuery,
                    onQueryChange = { filterQuery = it },
                    placeholder = "Filter media & download tools..."
                )
                if (filterQuery.isBlank() && mediaGroups.size > 1) {
                    YamikazeCategoryJumpRow(
                        categories = mediaGroups.map {
                            it.title to LocalizationHelper.getLocalizedSectionTitle(context, it.title)
                        },
                        activeId = activeJumpId,
                        onSelect = { groupId ->
                            activeJumpId = groupId
                            expandedSections[groupId] = true
                            val idx = mediaGroups.indexOfFirst { it.title == groupId }
                            if (idx >= 0) {
                                coroutineScope.launch { listState.animateScrollToItem(2 + (idx * 2)) }
                            }
                        }
                    )
                }
            }
        }

        if (filterQuery.isBlank()) {
            item(key = "card_call_recording") {
                YamikazeBentoTile(
                    title = stringResource(R.string.call_recording_config_title),
                    subtitle = stringResource(R.string.call_recording_config_desc),
                    icon = WaexIcons.Mic,
                    badge = "STUDIO",
                    darkSpotlight = true,
                    onClick = { navController.navigateTo(Screen.CallRecordingSettings) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.pageMargin)
                )
            }
        }

        val normalizedQuery = filterQuery.trim()
        mediaGroups.forEach { group ->
            val filteredItems = if (normalizedQuery.isEmpty()) {
                group.items
            } else {
                group.items.filter { item ->
                    LocalizationHelper.getTitle(context, item).contains(normalizedQuery, ignoreCase = true) ||
                        LocalizationHelper.getDesc(context, item).contains(normalizedQuery, ignoreCase = true)
                }
            }
            if (filteredItems.isEmpty()) return@forEach
            val isExpanded = if (normalizedQuery.isNotEmpty()) true else (expandedSections[group.title] ?: true)
            val activeCount = filteredItems.count { settingsState[it.key] == true }
            stickyHeader(key = "header_${group.title}") {
                WaexCategoryHeader(
                    title = LocalizationHelper.getLocalizedSectionTitle(context, group.title),
                    icon = group.icon,
                    isExpanded = isExpanded,
                    activeCount = activeCount,
                    totalCount = filteredItems.size,
                    onToggleExpand = {
                        expandedSections[group.title] = !isExpanded
                    }
                )
            }

            item(key = "card_${group.title}") {
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(YamikazeMotion.defaultSpatial()) + fadeIn(YamikazeMotion.fastEffects()),
                    exit = shrinkVertically(YamikazeMotion.defaultSpatial()) + fadeOut(YamikazeMotion.fastEffects())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.pageMargin),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filteredItems.forEachIndexed { index, item ->
                            val isHighlighted = navController.highlightTargetKey == item.key
                            val bringIntoViewRequester = remember { BringIntoViewRequester() }
                            if (isHighlighted) {
                                LaunchedEffect(Unit) {
                                    delay(200)
                                    bringIntoViewRequester.bringIntoView()
                                }
                            }
                            val highlightBgColor by animateColorAsState(
                                targetValue = if (isHighlighted) colors.primary.copy(alpha = 0.15f) else Color.Transparent,
                                animationSpec = tween(durationMillis = 300),
                                label = "highlight_bg"
                            )
                            val locTitle = LocalizationHelper.getTitle(context, item)
                            val locDesc = LocalizationHelper.getDesc(context, item)
                            YamikazeSegmentedCardRow(
                                index = index,
                                count = filteredItems.size,
                                isActive = settingsState[item.key] == true,
                                onClick = {
                                    val currentVal = settingsState[item.key] ?: false
                                    updatePreference(item.key, !currentVal)
                                }
                            ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bringIntoViewRequester(bringIntoViewRequester)
                                    .background(highlightBgColor)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = locTitle,
                                            style = typography.bodyLg,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.onSurface
                                        )
                                        Text(
                                            text = locDesc,
                                            style = typography.bodyMd,
                                            color = colors.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }
                                    StitchSwitch(
                                        checked = settingsState[item.key] ?: false,
                                        onCheckedChange = { isChecked -> updatePreference(item.key, isChecked) },
                                        enabled = true
                                    )
                                }
                            }
                            if (item.key == "download_profile" && (settingsState[item.key] ?: false)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                        .neumorphicInset(cornerRadius = 14.dp, depth = 3.5.dp)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = UiText.get(R.string.profile_photo_saving, "PROFILE PHOTO SAVING"),
                                        style = typography.labelSm,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.save_profile_duplicates),
                                                style = typography.bodyMd,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.onSurface
                                            )
                                            Text(
                                                text = stringResource(R.string.save_profile_duplicates_desc),
                                                style = typography.labelSm,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                        StitchSwitch(
                                            checked = saveProfileDuplicates,
                                            onCheckedChange = { checked ->
                                                preferenceManager.putBoolean("download_profile_save_duplicates", checked)
                                                saveProfileDuplicates = preferenceManager.getBoolean(
                                                    "download_profile_save_duplicates", true
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                            if (item.key == "status_downloader" && (settingsState[item.key] ?: false)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                        .neumorphicInset(cornerRadius = 14.dp, depth = 3.5.dp)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = UiText.get(R.string.status_download_saving, "STATUS DOWNLOAD SAVING"),
                                        style = typography.labelSm,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.save_status_duplicates),
                                                style = typography.bodyMd,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.onSurface
                                            )
                                            Text(
                                                text = stringResource(R.string.save_status_duplicates_desc),
                                                style = typography.labelSm,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                        StitchSwitch(
                                            checked = saveStatusDuplicates,
                                            onCheckedChange = { checked ->
                                                preferenceManager.putBoolean("status_download_save_duplicates", checked)
                                                saveStatusDuplicates = preferenceManager.getBoolean(
                                                    "status_download_save_duplicates", true
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                            if (item.key == "parallel_downloading" && (settingsState[item.key] ?: false)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                        .neumorphicInset(cornerRadius = 14.dp, depth = 3.5.dp)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.parallel_downloading_connections_title),
                                            style = typography.labelSm,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primary
                                        )
                                        Text(
                                            text = if (parallelConnections == 4) {
                                                "$parallelConnections connections (Recommended)"
                                            } else {
                                                "$parallelConnections connections"
                                            },
                                            style = typography.labelSm,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.primary
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.parallel_downloading_connections_desc),
                                        style = typography.labelSm,
                                        color = colors.onSurfaceVariant
                                    )

                                    var sliderValue by remember(parallelConnections) {
                                        mutableStateOf(parallelConnections.toFloat())
                                    }

                                    Slider(
                                        value = sliderValue,
                                        onValueChange = { sliderValue = it },
                                        onValueChangeFinished = {
                                            val count = sliderValue.roundToInt().coerceIn(2, 8)
                                            sliderValue = count.toFloat()
                                            preferenceManager.putInt("parallel_downloading_connections", count)
                                            parallelConnections = count
                                        },
                                        valueRange = 2f..8f,
                                        steps = 5,
                                        colors = SliderDefaults.colors(
                                            thumbColor = colors.primary,
                                            activeTrackColor = colors.primary,
                                            inactiveTrackColor = colors.outlineVariant
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "2 (Min)",
                                            style = typography.labelSm,
                                            color = colors.onSurfaceVariant
                                        )
                                        Text(
                                            text = "4 (Recommended)",
                                            style = typography.labelSm,
                                            color = if (parallelConnections == 4) colors.primary else colors.onSurfaceVariant,
                                            fontWeight = if (parallelConnections == 4) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Text(
                                            text = "8 (Max)",
                                            style = typography.labelSm,
                                            color = colors.onSurfaceVariant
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
    }
}

private data class MediaGroup(
    val title: String,
    val icon: ImageVector,
    val items: List<FeatureItem>
)

@Preview(showBackground = true)
@Composable
fun MediaStatusHubScreenPreview() {
    WaexTheme {
        MediaStatusHubScreen()
    }
}
