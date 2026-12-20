package com.waenhancer.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.waenhancer.ui.designsystem.WaexTheme

@Composable
fun WaexCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colors = WaexTheme.colors
    val shape = RoundedCornerShape(20.dp)
    val border = BorderStroke(0.85.dp, colors.outlineVariant.copy(alpha = 0.7f))

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = colors.surfaceContainerLow,
            border = border,
            shadowElevation = if (colors.isLight) 1.5.dp else 0.dp
        ) {
            Box(modifier = Modifier.padding(WaexTheme.spacing.stackLg)) {
                content()
            }
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = colors.surfaceContainerLow,
            border = border,
            shadowElevation = if (colors.isLight) 1.5.dp else 0.dp
        ) {
            Box(modifier = Modifier.padding(WaexTheme.spacing.stackLg)) {
                content()
            }
        }
    }
}
