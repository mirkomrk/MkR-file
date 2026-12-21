package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ButtonFillStyle
import com.example.model.ButtonIconStyle
import com.example.model.ButtonShapeOption
import com.example.ui.theme.LocalAppDesignTokens

@Composable
fun buttonShapeFromConfig(option: ButtonShapeOption, cornerRadius: Dp): Shape {
    return when (option) {
        ButtonShapeOption.CIRCLE -> CircleShape
        ButtonShapeOption.PILL -> RoundedCornerShape(50)
        ButtonShapeOption.ROUNDED -> RoundedCornerShape((cornerRadius.value * 0.8f).dp)
    }
}

@Composable
fun CircularCommandButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    active: Boolean = false,
    sizeOverride: Dp? = null,
    tintOverride: Color? = null,
) {
    val tokens = LocalAppDesignTokens.current
    val style = tokens.buttonStyle
    val visualSize = sizeOverride ?: style.size.visualDp.dp
    val shape = buttonShapeFromConfig(style.shape, tokens.cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "btn_scale",
    )

    val containerColor: Color
    val contentColor: Color
    val border: BorderStroke?

    when {
        emphasized || active -> {
            when (style.fillStyle) {
                ButtonFillStyle.FILLED -> {
                    containerColor = tokens.button
                    contentColor = tokens.onButton
                    border = if (style.borderWidthDp > 0f) {
                        BorderStroke(style.borderWidthDp.dp, tokens.border.copy(alpha = 0.5f))
                    } else null
                }
                ButtonFillStyle.TRANSLUCENT -> {
                    containerColor = tokens.button.copy(alpha = 0.20f)
                    contentColor = tokens.button
                    border = BorderStroke(
                        style.borderWidthDp.coerceAtLeast(1f).dp,
                        tokens.button.copy(alpha = 0.55f),
                    )
                }
                ButtonFillStyle.OUTLINED -> {
                    containerColor = tokens.surface
                    contentColor = tokens.button
                    border = BorderStroke(
                        style.borderWidthDp.coerceAtLeast(1.25f).dp,
                        tokens.button,
                    )
                }
            }
        }
        else -> {
            containerColor = tokens.surfaceElevated
            contentColor = tintOverride ?: tokens.icon
            border = if (style.borderWidthDp > 0f) {
                BorderStroke(style.borderWidthDp.dp, tokens.border)
            } else null
        }
    }

    val iconSize = if (style.iconStyle == ButtonIconStyle.BOLD) 24.dp else 20.dp

    Surface(
        onClick = onClick,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
        shadowElevation = if (emphasized) 6.dp else 0.dp,
        interactionSource = interactionSource,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(visualSize.coerceAtLeast(48.dp))
            .scale(scale),
    ) {
        val gradientMod = if ((emphasized || active) && tokens.gradientEnabled && style.fillStyle == ButtonFillStyle.FILLED) {
            Modifier.background(
                Brush.linearGradient(
                    colors = listOf(tokens.button, tokens.accent.copy(alpha = 0.9f)),
                ),
            )
        } else {
            Modifier
        }
        Box(
            modifier = gradientMod,
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Composable
fun MinimalTopBar(
    title: String,
    subtitle: String? = null,
    leadingImageRes: Int? = null,
    leadingBadge: (@Composable () -> Unit)? = null,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    extraActions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            CircularCommandButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.action_go_up),
                onClick = onBack,
                sizeOverride = 48.dp,
                modifier = Modifier.testTag("top_back_button"),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }

        if (leadingImageRes != null) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = leadingImageRes),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, tokens.primary.copy(alpha = 0.7f), CircleShape)
                        .testTag("home_brand_avatar"),
                )
            }
        } else {
            if (leadingBadge != null) {
                leadingBadge()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            extraActions()
            CircularCommandButton(
                icon = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.action_search),
                onClick = onSearchClick,
                sizeOverride = 48.dp,
                modifier = Modifier.testTag("top_search_button"),
            )
            CircularCommandButton(
                icon = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.nav_settings),
                onClick = onSettingsClick,
                sizeOverride = 48.dp,
                modifier = Modifier.testTag("top_settings_button"),
            )
        }
    }
}

@Composable
fun BottomDualCommandRow(
    onAddClick: () -> Unit,
    addContent: @Composable () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            CircularCommandButton(
                icon = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.action_add),
                onClick = onAddClick,
                emphasized = true,
                modifier = Modifier.testTag("bottom_add_button"),
            )
            addContent()
        }
    }
}
