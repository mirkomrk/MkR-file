package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalFileRepository
import com.example.model.StorageVolumeInfo
import com.example.ui.theme.LocalAppDesignTokens
import java.io.File

@Composable
fun StorageSelectorAndBreadcrumbs(
    volumes: List<StorageVolumeInfo>,
    activeVolume: StorageVolumeInfo?,
    currentPath: String,
    onSelectVolume: (StorageVolumeInfo) -> Unit,
    onNavigateToPath: (String) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    Column(modifier = modifier.fillMaxWidth()) {
        if (volumes.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = if (compact) 8.dp else 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(volumes, key = { it.id }) { volume ->
                    val selected = activeVolume?.rootPath == volume.rootPath
                    val icon = when {
                        volume.isRemovable -> Icons.Rounded.SdStorage
                        volume.id == "app_private" -> Icons.Rounded.Security
                        else -> Icons.Rounded.PhoneAndroid
                    }
                    val shape = RoundedCornerShape(50)
                    Surface(
                        onClick = { onSelectVolume(volume) },
                        shape = shape,
                        color = if (selected) tokens.selection else tokens.surface.copy(alpha = 0.72f),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("volume_chip_${volume.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) tokens.primary else tokens.textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Column {
                                Text(
                                    text = volume.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) tokens.textPrimary else tokens.textSecondary,
                                )
                                if (!compact && volume.totalBytes > 0L) {
                                    Text(
                                        text = "${LocalFileRepository.formatBytes(volume.availableBytes)} liberi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeVolume != null && currentPath.isNotEmpty()) {
            BreadcrumbStrip(
                rootLabel = activeVolume.label,
                rootPath = activeVolume.rootPath,
                currentPath = currentPath,
                onNavigateToPath = onNavigateToPath,
                compact = compact,
            )
        }
    }
}

@Composable
private fun BreadcrumbStrip(
    rootLabel: String,
    rootPath: String,
    currentPath: String,
    onNavigateToPath: (String) -> Unit,
    compact: Boolean,
) {
    val tokens = LocalAppDesignTokens.current
    val segments = buildList {
        add(rootLabel to rootPath)
        val relative = currentPath.removePrefix(rootPath).trimStart(File.separatorChar)
        if (relative.isNotEmpty()) {
            var acc = rootPath
            relative.split(File.separatorChar).filter { it.isNotEmpty() }.forEach { segment ->
                acc = "$acc/$segment"
                add(segment to acc)
            }
        }
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(currentPath) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Surface(
        color = tokens.surface.copy(alpha = 0.55f),
        shape = RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 8.dp else 14.dp, vertical = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(scrollState)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            segments.forEachIndexed { index, (label, path) ->
                val isLast = index == segments.lastIndex
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = !isLast) { onNavigateToPath(path) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("breadcrumb_$index"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium,
                        color = if (isLast) tokens.primary else tokens.textSecondary,
                    )
                }
                if (!isLast) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = tokens.textSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
