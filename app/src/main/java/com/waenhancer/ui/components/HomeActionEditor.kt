package com.waenhancer.ui.components

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.waenhancer.app.R
import com.waenhancer.config.HomeActionLayout
import com.waenhancer.ui.designsystem.WaexTheme
import com.waenhancer.utils.UiText

@Composable
internal fun HomeActionEditor(value: String, onChange: (String) -> Unit) {
    val entries = remember(value) { HomeActionLayout.parse(value).toList() }
    val latest by rememberUpdatedState(entries)
    val change by rememberUpdatedState(onChange)
    fun move(action: HomeActionLayout, direction: Int): Boolean {
        val list = latest.toMutableList()
        val from = list.indexOfFirst { it.action() == action }
        if (from < 0 || from + direction !in list.indices) return false
        list.add(from + direction, list.removeAt(from))
        change(list.joinToString(",") { it.token() })
        return true
    }
    Text(
        UiText.get(R.string.home_action_hint, "Drag or use arrows to reorder. Checked actions appear on the toolbar, others in the menu. Only enabled shortcuts appear in WhatsApp."),
        style = WaexTheme.typography.bodySm,
        color = WaexTheme.colors.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp)
    )
    entries.forEachIndexed { index, entry ->
        val action = entry.action()
        key(action) {
            val label = when (action) {
                HomeActionLayout.GHOST -> UiText.get(R.string.waex_ui_ghost_mode, "Ghost Mode")
                HomeActionLayout.FREEZE -> UiText.get(R.string.feat_freezelastseen_title, "Freeze Last Seen")
                HomeActionLayout.DND -> UiText.get(R.string.waex_ui_dnd_mode, "DND Mode")
                HomeActionLayout.RESTART -> UiText.get(R.string.waex_ui_restart_whatsapp, "Restart WhatsApp")
                HomeActionLayout.SETTINGS -> UiText.get(R.string.module_settings_title, "Module Settings")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().pointerInput(action) {
                    var distance = 0f
                    detectDragGesturesAfterLongPress(onDragStart = { distance = 0f }) { event, delta ->
                        event.consume()
                        distance += delta.y
                        if (kotlin.math.abs(distance) >= size.height * 0.65f) {
                            move(action, if (distance > 0) 1 else -1)
                            distance = 0f
                        }
                    }
                }
            ) {
                Checkbox(
                    checked = entry.pinned(),
                    onCheckedChange = { checked ->
                        onChange(entries.joinToString(",") {
                            if (it.action() == action) HomeActionLayout.Entry(action, checked).token() else it.token()
                        })
                    },
                    modifier = Modifier.semantics { contentDescription = label }
                )
                Text(label, modifier = Modifier.weight(1f), style = WaexTheme.typography.bodyMd,
                    color = WaexTheme.colors.onSurface)
                IconButton(enabled = index > 0, onClick = { move(action, -1) }) {
                    Icon(Icons.Rounded.KeyboardArrowUp, UiText.get(R.string.home_action_up, "Move %1\$s up", label))
                }
                IconButton(enabled = index < entries.lastIndex, onClick = { move(action, 1) }) {
                    Icon(Icons.Rounded.KeyboardArrowDown, UiText.get(R.string.home_action_down, "Move %1\$s down", label))
                }
            }
        }
    }
}
