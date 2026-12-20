package com.waenhancer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.waenhancer.ui.designsystem.WaexTheme

@Composable
fun StitchSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = WaexTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val grooveColor by animateColorAsState(
        targetValue = if (checked) colors.primary else colors.surfaceContainerHigh,
        animationSpec = YamikazeMotion.fastEffects(),
        label = "switch_groove"
    )
    val knobColor by animateColorAsState(
        targetValue = if (checked) colors.onPrimary else colors.surfaceContainerLow,
        animationSpec = YamikazeMotion.fastEffects(),
        label = "switch_knob"
    )
    val knobWidth by animateDpAsState(
        targetValue = when {
            pressed -> 24.dp
            checked -> 20.dp
            else -> 16.dp
        },
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "switch_knob_w"
    )
    val knobHeight by animateDpAsState(
        targetValue = if (checked) 20.dp else 16.dp,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "switch_knob_h"
    )
    val knobOffset by animateDpAsState(
        targetValue = when {
            checked && pressed -> 21.dp
            checked -> 25.dp
            else -> 5.dp
        },
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "switch_offset"
    )

    Surface(
        shape = CircleShape,
        color = grooveColor,
        border = if (!checked) BorderStroke(1.dp, colors.outlineVariant) else null,
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .size(width = 50.dp, height = 28.dp)
            .clip(CircleShape)
            .then(
                if (enabled && onCheckedChange != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Switch
                    ) { onCheckedChange(!checked) }
                } else {
                    Modifier
                }
            )
    ) {
        Box(contentAlignment = Alignment.CenterStart) {
            Surface(
                shape = CircleShape,
                color = knobColor,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .offset(x = knobOffset)
                    .size(width = knobWidth, height = knobHeight)
            ) {}
        }
    }
}

@Composable
fun WaexSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    showDivider: Boolean = true
) {
    WaexPreferenceItem(
        title = title,
        modifier = modifier,
        description = description,
        icon = icon,
        onClick = if (enabled) { { onCheckedChange(!checked) } } else null,
        showDivider = showDivider,
        trailing = {
            StitchSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled
            )
        }
    )
}
