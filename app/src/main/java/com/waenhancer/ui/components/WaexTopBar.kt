package com.waenhancer.ui.components

import com.waenhancer.app.R
import com.waenhancer.utils.UiText

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.waenhancer.ui.designsystem.WaexIcons
import com.waenhancer.ui.designsystem.WaexTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaexTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    titleStyle: TextStyle? = null,
    titleLeadingIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = WaexTheme.colors
    val typography = WaexTheme.typography
    Column(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                if (titleLeadingIcon != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        titleLeadingIcon()
                        Text(
                            text = title,
                            style = titleStyle ?: typography.headlineMd,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = title,
                        style = titleStyle ?: typography.headlineMd,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            navigationIcon = {
                if (onBackClick != null) {
                    Surface(
                        onClick = onBackClick,
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(0.85.dp, colors.outlineVariant.copy(alpha = 0.7f)),
                        shadowElevation = if (colors.isLight) 1.dp else 0.dp,
                        modifier = Modifier
                            .padding(start = 12.dp, end = 6.dp)
                            .size(38.dp)
                    ) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = WaexIcons.Back,
                                contentDescription = UiText.get(R.string.action_back, "Back"),
                                tint = colors.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            },
            actions = { actions?.invoke(this) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
                navigationIconContentColor = colors.onSurface,
                actionIconContentColor = colors.onSurfaceVariant,
                titleContentColor = colors.onSurface
            )
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = colors.outlineVariant.copy(alpha = 0.45f)
        )
    }
}
