package com.waenhancer.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waenhancer.ui.designsystem.WaexTheme

@Composable
fun WaexCategoryHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isExpanded: Boolean = true,
    onToggleExpand: (() -> Unit)? = null,
    subtitle: String? = null,
    activeCount: Int = 0,
    totalCount: Int = 0
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography
    val spacing = WaexTheme.spacing

    val rotationDegrees by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "collapse_chevron"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .then(
                if (onToggleExpand != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleExpand
                    )
                } else Modifier
            )
            .padding(horizontal = spacing.pageMargin, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (icon != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (activeCount > 0) colors.primaryContainer else colors.surfaceContainerLow,
                    border = BorderStroke(
                        0.85.dp,
                        if (activeCount > 0) colors.primary.copy(alpha = 0.25f) else colors.outlineVariant.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (activeCount > 0) colors.primary else colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    style = typography.titleMd,
                    fontWeight = FontWeight.Bold,
                    color = if (activeCount > 0) colors.primary else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = typography.bodySm,
                        fontSize = 11.sp,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (totalCount > 0 && activeCount > 0) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = colors.primaryContainer
                ) {
                    Text(
                        text = "$activeCount active",
                        style = typography.labelSm,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            if (onToggleExpand != null) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(0.85.dp, colors.outlineVariant.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggleExpand
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse section" else "Expand section",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier
                                .size(17.dp)
                                .graphicsLayer { rotationZ = rotationDegrees }
                        )
                    }
                }
            }
        }
    }
}
