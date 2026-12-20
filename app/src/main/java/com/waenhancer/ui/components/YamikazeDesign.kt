package com.waenhancer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waenhancer.ui.designsystem.WaexIcons
import com.waenhancer.ui.designsystem.WaexTheme

object YamikazeMotion {
    fun <T> fastSpatial(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.7f,
        stiffness = 760f
    )

    fun <T> defaultSpatial(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.75f,
        stiffness = 380f
    )

    fun <T> slowSpatial(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.8f,
        stiffness = 220f
    )

    fun <T> fastEffects(): FiniteAnimationSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 760f
    )

    fun <T> defaultEffects(): FiniteAnimationSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f
    )
}

fun Modifier.neumorphicRaised(
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 3.dp,
    containerColor: Color? = null,
    isCircular: Boolean = false
): Modifier = composed {
    val colors = WaexTheme.colors
    val surface = containerColor ?: colors.surfaceContainerLow
    val shape = RoundedCornerShape(cornerRadius)
    val shadowAmbient = if (colors.isLight) Color(0xFF94A3B8).copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.5f)
    val shadowSpot = if (colors.isLight) Color(0xFF64748B).copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.6f)
    val hairline = if (colors.isLight) {
        colors.outlineVariant.copy(alpha = 0.7f)
    } else {
        colors.outlineVariant.copy(alpha = 0.85f)
    }
    val topSheen = if (colors.isLight) Color.White.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.06f)

    this
        .shadow(
            elevation = if (colors.isLight) elevation else (elevation * 0.7f),
            shape = shape,
            clip = false,
            ambientColor = shadowAmbient,
            spotColor = shadowSpot
        )
        .background(surface, shape)
        .border(
            width = 0.85.dp,
            brush = Brush.verticalGradient(
                colors = listOf(topSheen, hairline)
            ),
            shape = shape
        )
}

fun Modifier.neumorphicInset(
    cornerRadius: Dp = 16.dp,
    depth: Dp = 4.dp,
    containerColor: Color? = null,
    isCircular: Boolean = false
): Modifier = composed {
    val colors = WaexTheme.colors
    val surface = containerColor ?: colors.surfaceContainer
    val innerShade = if (colors.isLight) {
        Color(0xFF8C9BB0).copy(alpha = 0.18f)
    } else {
        Color.Black.copy(alpha = 0.45f)
    }
    val rimColor = if (colors.isLight) {
        colors.outlineVariant.copy(alpha = 0.75f)
    } else {
        colors.outlineVariant.copy(alpha = 0.65f)
    }

    this.drawWithContent {
        val radiusPx = if (isCircular) size.minDimension / 2f else cornerRadius.toPx()
        val depthPx = depth.toPx()
        val path = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    cornerRadius = CornerRadius(radiusPx, radiusPx)
                )
            )
        }

        drawPath(path = path, color = surface)

        clipPath(path) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(innerShade, Color.Transparent),
                    startY = 0f,
                    endY = depthPx * 2f
                ),
                size = Size(size.width, depthPx * 2f)
            )
        }

        drawRoundRect(
            color = rimColor,
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = 0.75.dp.toPx())
        )

        drawContent()
    }
}

fun Modifier.yamikazePressable(
    enabled: Boolean = true,
    scaleDown: Float = 0.978f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) scaleDown else 1f,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun YamikazeSectionLabel(
    title: String,
    modifier: Modifier = Modifier,
    eyebrowTag: String? = null
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = typography.labelLg,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (eyebrowTag != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.surfaceContainer,
                border = BorderStroke(0.75.dp, colors.outlineVariant.copy(alpha = 0.65f))
            ) {
                Text(
                    text = eyebrowTag,
                    style = typography.labelSm,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun YamikazeSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = WaexTheme.colors.surfaceContainerLow,
    borderColor: Color? = WaexTheme.colors.outlineVariant.copy(alpha = 0.7f),
    shape: Shape = WaexTheme.radius.cardShape,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = WaexTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "card_scale"
    )
    val resolvedShape = RoundedCornerShape(cornerRadius)
    val resolvedColor = if (pressed && onClick != null) colors.surface else containerColor

    Surface(
        shape = resolvedShape,
        color = resolvedColor,
        shadowElevation = if (colors.isLight) 1.5.dp else 0.dp,
        border = borderColor?.let { BorderStroke(0.85.dp, it) },
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(resolvedShape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun YamikazeSegmentedCardRow(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = WaexTheme.colors.surfaceContainerLow,
    borderColor: Color? = null,
    isActive: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = WaexTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val isFirst = index == 0
    val isLast = index == count - 1
    val outerTarget = if (pressed && onClick != null) 18.dp else 20.dp
    val innerTarget = if (pressed && onClick != null) 16.dp else 10.dp

    val topRadius by animateDpAsState(
        targetValue = if (isFirst) outerTarget else innerTarget,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "seg_top_radius"
    )
    val bottomRadius by animateDpAsState(
        targetValue = if (isLast) outerTarget else innerTarget,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "seg_bottom_radius"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.986f else 1f,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "seg_scale"
    )
    val effectiveBg by animateColorAsState(
        targetValue = when {
            isActive -> lerp(containerColor, colors.primaryContainer, if (colors.isLight) 0.28f else 0.34f)
            pressed && onClick != null -> colors.surfaceContainer
            else -> containerColor
        },
        animationSpec = YamikazeMotion.fastEffects(),
        label = "seg_bg"
    )
    val effectiveBorder = borderColor ?: if (isActive) {
        colors.primary.copy(alpha = 0.42f)
    } else {
        colors.outlineVariant.copy(alpha = 0.68f)
    }

    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    Surface(
        shape = shape,
        color = effectiveBg,
        shadowElevation = if (colors.isLight && !isActive) 1.dp else 0.dp,
        border = BorderStroke(if (isActive) 1.dp else 0.8.dp, effectiveBorder),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun YamikazeBentoTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    badge: String? = null,
    darkSpotlight: Boolean = false,
    accented: Boolean = false,
    onClick: () -> Unit
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.968f else 1f,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "bento_scale"
    )
    val corner by animateDpAsState(
        targetValue = if (pressed) 16.dp else 20.dp,
        animationSpec = YamikazeMotion.fastSpatial(),
        label = "bento_corner"
    )

    val containerColor = when {
        darkSpotlight -> colors.primary
        accented -> colors.primaryContainer
        else -> colors.surfaceContainerLow
    }
    val borderStroke = when {
        darkSpotlight -> null
        accented -> BorderStroke(0.9.dp, colors.primary.copy(alpha = 0.25f))
        else -> BorderStroke(0.85.dp, colors.outlineVariant.copy(alpha = 0.7f))
    }
    val titleColor = when {
        darkSpotlight -> colors.onPrimary
        accented -> colors.onPrimaryContainer
        else -> colors.onSurface
    }
    val subtitleColor = when {
        darkSpotlight -> colors.onPrimary.copy(alpha = 0.82f)
        accented -> colors.onPrimaryContainer.copy(alpha = 0.82f)
        else -> colors.onSurfaceVariant
    }
    val iconWellColor = when {
        darkSpotlight -> colors.onPrimary.copy(alpha = 0.16f)
        accented -> colors.surfaceContainerLow
        else -> colors.primaryContainer.copy(alpha = 0.75f)
    }
    val iconTint = if (darkSpotlight) colors.onPrimary else colors.primary

    val shape = RoundedCornerShape(corner)

    Surface(
        shape = shape,
        color = containerColor,
        shadowElevation = if (colors.isLight && !darkSpotlight) 1.5.dp else 0.dp,
        border = borderStroke,
        modifier = modifier
            .heightIn(min = 114.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconWellColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }

                if (badge != null) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (darkSpotlight) colors.onPrimary.copy(alpha = 0.18f) else colors.primaryContainer
                    ) {
                        Text(
                            text = badge,
                            style = typography.labelSm,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (darkSpotlight) colors.onPrimary else colors.onPrimaryContainer,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Rounded.NorthEast,
                        contentDescription = null,
                        tint = subtitleColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = typography.titleMd,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = typography.bodySm,
                    color = subtitleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun YamikazeActionRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    badge: String? = null,
    value: String? = null,
    showDivider: Boolean = false,
    onHelpClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primaryContainer.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = typography.titleMd,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = colors.primaryContainer
                        ) {
                            Text(
                                text = badge,
                                style = typography.labelSm,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimaryContainer,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = typography.bodySm,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (value != null) {
                    Text(
                        text = value,
                        style = typography.labelSm,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                }
            }

            if (onHelpClick != null) {
                IconButton(
                    onClick = onHelpClick,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = WaexIcons.Help,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Icon(
                imageVector = WaexIcons.ChevronRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp)
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .padding(start = if (icon != null) 70.dp else 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(colors.outlineVariant.copy(alpha = 0.55f))
            )
        }
    }
}

@Composable
fun YamikazeSegmentedTabs(
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .neumorphicInset(cornerRadius = 16.dp, depth = 3.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val count = options.size
            val tabWidth = maxWidth / count
            val activeIndex = options.indexOfFirst { it.first == selectedId }.coerceAtLeast(0)
            val animatedOffset by animateDpAsState(
                targetValue = tabWidth * activeIndex,
                animationSpec = YamikazeMotion.defaultSpatial(),
                label = "yamikaze_tab_offset"
            )

            Box(
                modifier = Modifier
                    .offset(x = animatedOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .neumorphicRaised(cornerRadius = 12.dp, elevation = 2.dp)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                options.forEach { (id, label) ->
                    val isSelected = id == selectedId
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) colors.primary else colors.onSurfaceVariant,
                        animationSpec = YamikazeMotion.fastEffects(),
                        label = "yamikaze_tab_text"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = typography.bodyMd,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun YamikazeCategoryJumpRow(
    categories: List<Pair<String, String>>,
    activeId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (categories.isEmpty()) return
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { (id, label) ->
            val isSelected = activeId == id
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colors.primaryContainer else colors.surfaceContainerLow,
                border = BorderStroke(
                    0.85.dp,
                    if (isSelected) colors.primary.copy(alpha = 0.45f) else colors.outlineVariant.copy(alpha = 0.7f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .yamikazePressable(onClick = { onSelect(id) })
            ) {
                Text(
                    text = label,
                    style = typography.labelSm,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun YamikazeInlineChoiceGroup(
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .neumorphicInset(cornerRadius = 14.dp, depth = 3.dp)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label) ->
            val selected = selectedId == value
            val textColor by animateColorAsState(
                targetValue = if (selected) colors.primary else colors.onSurfaceVariant,
                animationSpec = YamikazeMotion.fastEffects(),
                label = "choice_fg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (selected) {
                            Modifier.neumorphicRaised(cornerRadius = 10.dp, elevation = 2.dp)
                        } else Modifier
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelect(value) }
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = typography.labelSm,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun YamikazeQuickFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = colors.surfaceContainerLow,
        shadowElevation = if (colors.isLight) 1.dp else 0.dp,
        border = BorderStroke(
            width = if (query.isNotEmpty()) 1.2.dp else 0.85.dp,
            color = if (query.isNotEmpty()) colors.primary else colors.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = WaexIcons.Search,
                contentDescription = null,
                tint = if (query.isNotEmpty()) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = typography.bodyMd,
                        color = colors.onSurfaceVariant.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = typography.bodyMd.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceContainer)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun YamikazeRippleBackdrop(
    modifier: Modifier = Modifier,
    tint: Color = WaexTheme.colors.primary
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    tint.copy(alpha = 0.055f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
    }
}
