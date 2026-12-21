package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LocalFileRepository
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.FolderCategory
import com.example.model.FolderCustomization
import com.example.model.IconSizeOption
import com.example.model.MenuStyleOption
import com.example.ui.theme.LocalAppDesignTokens
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileListRow(
    item: FileItem,
    iconSize: IconSizeOption,
    showDetails: Boolean,
    isSelected: Boolean,
    selectionMode: Boolean,
    isFavorite: Boolean,
    hasClipboard: Boolean,
    folderCustomization: FolderCustomization? = null,
    folderCategory: FolderCategory? = null,
    isReadOnlyRemote: Boolean = false,
    compact: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAction: (FileContextAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    var menuExpanded by remember { mutableStateOf(false) }

    val bgColor = if (isSelected) tokens.selection else Color.Transparent
    val borderStroke = if (isSelected) BorderStroke(1.2.dp, tokens.primary) else null
    val shape = RoundedCornerShape(tokens.cornerRadius)
    val displayName = if (item.isDirectory) {
        folderCustomization?.customLabel?.takeIf { it.isNotBlank() } ?: item.name
    } else item.name

    Surface(
        color = bgColor,
        shape = shape,
        border = borderStroke,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (compact) 6.dp else 14.dp,
                vertical = (tokens.itemSpacing.value / 2f).dp,
            )
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .alpha(if (item.isHidden) 0.68f else 1f)
            .testTag("file_row_${item.name}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (compact) 10.dp else 14.dp,
                    end = 4.dp,
                    top = tokens.verticalDensityPadding,
                    bottom = tokens.verticalDensityPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) tokens.primary else tokens.textSecondary,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(20.dp),
                )
            }

            ItemThumbnailOrBadge(
                item = item,
                iconSize = if (compact) IconSizeOption.COMPACT else iconSize,
                folderCustomization = folderCustomization,
                folderCategory = folderCategory,
            )

            Spacer(modifier = Modifier.width(if (compact) 10.dp else 14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (item.isDirectory) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = tokens.textPrimary,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (item.isDirectory && folderCategory != null && !compact) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(folderCategory.colorArgb).copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = folderCategory.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(folderCategory.colorArgb),
                            )
                        }
                    } else if (!item.isDirectory && item.extension.isNotBlank() && showDetails && !compact) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(tokens.border.copy(alpha = 0.45f))
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = item.extension.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textSecondary,
                            )
                        }
                    }
                }
                if (showDetails) {
                    Spacer(modifier = Modifier.height(2.dp))
                    val metaText = if (item.isDirectory) {
                        val countPart = item.childCount?.let { "$it • " } ?: ""
                        "$countPart${LocalFileRepository.formatDate(item.lastModifiedMillis)}"
                    } else {
                        "${LocalFileRepository.formatBytes(item.sizeBytes)} • ${LocalFileRepository.formatDate(item.lastModifiedMillis)}"
                    }
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("file_menu_${item.name}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Menu opzioni per $displayName",
                        tint = tokens.textSecondary,
                    )
                }
                FileContextDropdown(
                    expanded = menuExpanded,
                    item = item,
                    isFavorite = isFavorite,
                    hasClipboard = hasClipboard,
                    isReadOnlyRemote = isReadOnlyRemote,
                    onDismiss = { menuExpanded = false },
                    onAction = {
                        menuExpanded = false
                        onAction(it)
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileGridCard(
    item: FileItem,
    iconSize: IconSizeOption,
    showDetails: Boolean,
    isSelected: Boolean,
    selectionMode: Boolean,
    isFavorite: Boolean,
    hasClipboard: Boolean,
    folderCustomization: FolderCustomization? = null,
    folderCategory: FolderCategory? = null,
    isReadOnlyRemote: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAction: (FileContextAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    var menuExpanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(tokens.cornerRadius)
    val displayName = if (item.isDirectory) {
        folderCustomization?.customLabel?.takeIf { it.isNotBlank() } ?: item.name
    } else item.name

    Surface(
        shape = shape,
        color = if (isSelected) tokens.selection else Color.Transparent,
        border = if (isSelected) BorderStroke(1.3.dp, tokens.primary) else null,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .alpha(if (item.isHidden) 0.68f else 1f)
            .testTag("file_grid_${item.name}"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 6.dp, top = 14.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ItemThumbnailOrBadge(
                    item = item,
                    iconSize = iconSize,
                    folderCustomization = folderCustomization,
                    folderCategory = folderCategory,
                    isGrid = true,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = displayName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = tokens.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )

                val subText = if (item.isDirectory) {
                    item.childCount?.toString()
                } else if (showDetails) {
                    LocalFileRepository.formatBytes(item.sizeBytes)
                } else {
                    null
                }
                if (subText != null) {
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = subText,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (selectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) tokens.primary else tokens.textSecondary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .size(18.dp),
                )
            }

            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("file_grid_menu_${item.name}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Menu opzioni per $displayName",
                        tint = tokens.textSecondary.copy(alpha = 0.72f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                FileContextDropdown(
                    expanded = menuExpanded,
                    item = item,
                    isFavorite = isFavorite,
                    hasClipboard = hasClipboard,
                    isReadOnlyRemote = isReadOnlyRemote,
                    onDismiss = { menuExpanded = false },
                    onAction = {
                        menuExpanded = false
                        onAction(it)
                    },
                )
            }
        }
    }
}

@Composable
private fun ItemThumbnailOrBadge(
    item: FileItem,
    iconSize: IconSizeOption,
    folderCustomization: FolderCustomization?,
    folderCategory: FolderCategory?,
    isGrid: Boolean = false,
) {
    val tokens = LocalAppDesignTokens.current
    val targetBadgeSize = if (isGrid) {
        (iconSize.containerDp.coerceAtLeast(48) + 4).dp
    } else {
        iconSize.containerDp.dp
    }
    when (item.category) {
        FileCategory.IMAGE -> {
            AsyncImage(
                model = File(item.path),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(targetBadgeSize)
                    .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.55f).coerceAtLeast(8f).dp)),
            )
        }
        FileCategory.PDF -> {
            val thumbWidth = if (isGrid) 48.dp else iconSize.containerDp.dp
            val thumbHeight = if (isGrid) 60.dp else (iconSize.containerDp * 1.15f).dp
            PdfThumbnailBadge(
                filePath = item.path,
                lastModifiedMillis = item.lastModifiedMillis,
                contentDescription = item.name,
                containerWidth = thumbWidth,
                containerHeight = thumbHeight,
                fallbackIconSize = if (isGrid) (iconSize.iconDp + 4).dp else iconSize.iconDp.dp,
            )
        }
        else -> {
            FileTypeBadge(
                category = item.category,
                containerSize = targetBadgeSize,
                iconSize = if (isGrid) (iconSize.iconDp + 4).dp else iconSize.iconDp.dp,
                customColorArgb = folderCustomization?.colorArgb ?: folderCategory?.colorArgb,
                customIconKey = folderCustomization?.iconKey,
                customIconShape = folderCustomization?.iconShape,
            )
        }
    }
}

enum class FileContextAction {
    OPEN,
    PREVIEW,
    OPEN_EXTERNAL,
    COPY,
    CUT,
    PASTE_INTO,
    MOVE,
    RENAME,
    DELETE,
    SHARE,
    INFO,
    TOGGLE_FAVORITE,
    CUSTOMIZE_FOLDER,
}

@Composable
private fun FileContextDropdown(
    expanded: Boolean,
    item: FileItem,
    isFavorite: Boolean,
    hasClipboard: Boolean,
    isReadOnlyRemote: Boolean,
    onDismiss: () -> Unit,
    onAction: (FileContextAction) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    val menuColor = when (tokens.menuStyle) {
        MenuStyleOption.TRANSLUCENT -> tokens.surfaceElevated.copy(alpha = 0.88f)
        else -> tokens.surfaceElevated
    }
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = menuColor,
        shape = RoundedCornerShape(tokens.cornerRadius),
    ) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.action_open), color = tokens.textPrimary) },
            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = tokens.icon) },
            onClick = { onAction(FileContextAction.OPEN) },
        )
        if (item.isDirectory) {
            DropdownMenuItem(
                text = { Text("Personalizza cartella", color = tokens.primary) },
                leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null, tint = tokens.primary) },
                onClick = { onAction(FileContextAction.CUSTOMIZE_FOLDER) },
                modifier = Modifier.testTag("customize_folder_${item.name}"),
            )
        } else {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_preview), color = tokens.textPrimary) },
                leadingIcon = { Icon(Icons.Rounded.Visibility, contentDescription = null, tint = tokens.icon) },
                onClick = { onAction(FileContextAction.PREVIEW) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_open_external), color = tokens.textPrimary) },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = tokens.icon) },
                onClick = { onAction(FileContextAction.OPEN_EXTERNAL) },
            )
        }
        HorizontalDivider(color = tokens.border.copy(alpha = 0.5f))
        DropdownMenuItem(
            text = { Text(stringResource(R.string.action_copy), color = tokens.textPrimary) },
            leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = tokens.icon) },
            onClick = { onAction(FileContextAction.COPY) },
        )
        if (!isReadOnlyRemote) {
            if (item.isDirectory && hasClipboard) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_paste), color = tokens.primary) },
                    leadingIcon = { Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = tokens.primary) },
                    onClick = { onAction(FileContextAction.PASTE_INTO) },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_cut), color = tokens.textPrimary) },
                leadingIcon = { Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = tokens.icon) },
                onClick = { onAction(FileContextAction.CUT) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_move), color = tokens.textPrimary) },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.DriveFileMove, contentDescription = null, tint = tokens.icon) },
                onClick = { onAction(FileContextAction.MOVE) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_rename), color = tokens.textPrimary) },
                leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, contentDescription = null, tint = tokens.icon) },
                onClick = { onAction(FileContextAction.RENAME) },
            )
        }
        if (!item.isDirectory) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_share), color = tokens.textPrimary) },
                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null, tint = tokens.icon) },
                onClick = { onAction(FileContextAction.SHARE) },
            )
        }
        DropdownMenuItem(
            text = {
                Text(
                    if (isFavorite) stringResource(R.string.action_remove_favorite)
                    else stringResource(R.string.action_add_favorite),
                    color = tokens.textPrimary,
                )
            },
            leadingIcon = {
                Icon(
                    if (isFavorite) Icons.Rounded.BookmarkRemove else Icons.Rounded.BookmarkAdd,
                    contentDescription = null,
                    tint = tokens.primary,
                )
            },
            onClick = { onAction(FileContextAction.TOGGLE_FAVORITE) },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.action_info), color = tokens.textPrimary) },
            leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null, tint = tokens.icon) },
            onClick = { onAction(FileContextAction.INFO) },
        )
        if (!isReadOnlyRemote) {
            HorizontalDivider(color = tokens.border.copy(alpha = 0.5f))
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_delete), color = tokens.error) },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = tokens.error,
                    )
                },
                onClick = { onAction(FileContextAction.DELETE) },
            )
        }
    }
}
