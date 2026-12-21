package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PdfThumbnailCache
import com.example.model.FileCategory
import com.example.model.FolderIconChoice
import com.example.model.FolderIconShape
import com.example.ui.theme.LocalAppDesignTokens

data class FileVisualSpec(
    val icon: ImageVector,
    val tint: Color,
)

fun folderIconVector(choice: FolderIconChoice): ImageVector = when (choice) {
    FolderIconChoice.FOLDER -> Icons.Rounded.Folder
    FolderIconChoice.WORK -> Icons.Rounded.Work
    FolderIconChoice.CODE -> Icons.Rounded.Code
    FolderIconChoice.MUSIC -> Icons.Rounded.MusicNote
    FolderIconChoice.PHOTO -> Icons.Rounded.PhotoLibrary
    FolderIconChoice.VIDEO -> Icons.Rounded.VideoLibrary
    FolderIconChoice.ARCHIVE -> Icons.Rounded.FolderZip
    FolderIconChoice.LOCK -> Icons.Rounded.Lock
    FolderIconChoice.STAR -> Icons.Rounded.Star
    FolderIconChoice.TERMINAL -> Icons.Rounded.Terminal
    FolderIconChoice.CLOUD -> Icons.Rounded.Cloud
    FolderIconChoice.DOC -> Icons.Rounded.Description
}

fun folderShapeFromOption(shapeOption: FolderIconShape, cornerRadius: Dp): Shape = when (shapeOption) {
    FolderIconShape.CIRCLE -> CircleShape
    FolderIconShape.PILL -> RoundedCornerShape(50)
    FolderIconShape.SQUARE -> RoundedCornerShape(3.dp)
    FolderIconShape.ROUNDED -> RoundedCornerShape(12.dp)
}

@Composable
fun fileVisualSpec(category: FileCategory): FileVisualSpec {
    val tokens = LocalAppDesignTokens.current
    return when (category) {
        FileCategory.FOLDER -> FileVisualSpec(Icons.Rounded.Folder, tokens.folder)
        FileCategory.IMAGE -> FileVisualSpec(Icons.Rounded.Image, tokens.secondary)
        FileCategory.PDF -> FileVisualSpec(Icons.Rounded.PictureAsPdf, tokens.accent)
        FileCategory.TEXT -> FileVisualSpec(Icons.Rounded.Description, tokens.file)
        FileCategory.CODE -> FileVisualSpec(Icons.Rounded.Code, tokens.primary)
        FileCategory.AUDIO -> FileVisualSpec(Icons.Rounded.AudioFile, tokens.accent)
        FileCategory.VIDEO -> FileVisualSpec(Icons.Rounded.VideoFile, tokens.secondary)
        FileCategory.ARCHIVE -> FileVisualSpec(Icons.Rounded.FolderZip, tokens.primary)
        FileCategory.APK -> FileVisualSpec(Icons.Rounded.Android, tokens.accent)
        FileCategory.OTHER -> FileVisualSpec(Icons.Rounded.InsertDriveFile, tokens.file)
    }
}

@Composable
fun FileTypeBadge(
    category: FileCategory,
    containerSize: Dp,
    iconSize: Dp,
    customColorArgb: Long? = null,
    customIconKey: String? = null,
    customIconShape: FolderIconShape? = null,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    val baseSpec = fileVisualSpec(category)
    val isFolder = category == FileCategory.FOLDER
    val tint = if (isFolder && customColorArgb != null) Color(customColorArgb) else baseSpec.tint
    val icon = if (isFolder && customIconKey != null) {
        folderIconVector(FolderIconChoice.fromKey(customIconKey))
    } else {
        baseSpec.icon
    }
    val effectiveShapeOption = customIconShape ?: tokens.folderIconShape
    val shape = if (isFolder) {
        folderShapeFromOption(effectiveShapeOption, tokens.cornerRadius)
    } else {
        RoundedCornerShape((tokens.cornerRadius.value * 0.65f).coerceAtLeast(10f).dp)
    }

    val boxWidth = if (isFolder && effectiveShapeOption == FolderIconShape.PILL) {
        (containerSize.value * 1.28f).dp
    } else {
        containerSize
    }
    val boxHeight = if (isFolder && effectiveShapeOption == FolderIconShape.PILL) {
        (containerSize.value * 0.80f).dp
    } else {
        containerSize
    }

    val isBareFolder = isFolder
    val isDefaultFolderGlyph = isFolder && (customIconKey == null || FolderIconChoice.fromKey(customIconKey) == FolderIconChoice.FOLDER)

    val effectiveIconSize = when {
        isDefaultFolderGlyph -> (containerSize.value * 1.38f).dp
        isBareFolder -> (containerSize.value * 1.15f).dp
        else -> iconSize
    }
    val finalWidth = when {
        isDefaultFolderGlyph -> (containerSize.value * 1.16f).dp
        isBareFolder -> (containerSize.value * 1.15f).dp
        else -> boxWidth
    }
    val finalHeight = when {
        isDefaultFolderGlyph -> (containerSize.value * 0.94f).dp
        isBareFolder -> (containerSize.value * 1.15f).dp
        else -> boxHeight
    }

    val bgModifier = if (isBareFolder) {
        Modifier
    } else {
        Modifier.background(tint.copy(alpha = 0.12f))
    }

    Box(
        modifier = modifier
            .width(finalWidth)
            .height(finalHeight)
            .then(if (isBareFolder) Modifier else Modifier.clip(shape))
            .then(bgModifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = if (isDefaultFolderGlyph) {
                Modifier.requiredSize(effectiveIconSize)
            } else {
                Modifier.size(effectiveIconSize)
            },
        )
    }
}

@Composable
fun PdfThumbnailBadge(
    filePath: String,
    lastModifiedMillis: Long,
    contentDescription: String,
    containerWidth: Dp,
    containerHeight: Dp,
    fallbackIconSize: Dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val tokens = LocalAppDesignTokens.current
    val density = LocalDensity.current
    val targetWidthPx = remember(containerWidth, density) {
        with(density) { (containerWidth * 2.2f).roundToPx().coerceIn(120, 320) }
    }

    var bitmap by remember(filePath, lastModifiedMillis, targetWidthPx) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(filePath, lastModifiedMillis, targetWidthPx) {
        bitmap = PdfThumbnailCache.getThumbnail(
            context = context.applicationContext,
            filePath = filePath,
            lastModifiedMillis = lastModifiedMillis,
            targetWidthPx = targetWidthPx,
        )
    }

    val shape = RoundedCornerShape((tokens.cornerRadius.value * 0.45f).coerceIn(6f, 12f).dp)
    val bmp = bitmap
    if (bmp != null && !bmp.isRecycled) {
        Box(
            modifier = modifier
                .width(containerWidth)
                .height(containerHeight)
                .clip(shape)
                .background(Color.White),
        ) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(containerWidth)
                    .height(containerHeight),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(tokens.accent.copy(alpha = 0.92f))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "PDF",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color.White,
                )
            }
        }
    } else {
        FileTypeBadge(
            category = FileCategory.PDF,
            containerSize = containerWidth,
            iconSize = fallbackIconSize,
            modifier = modifier,
        )
    }
}
