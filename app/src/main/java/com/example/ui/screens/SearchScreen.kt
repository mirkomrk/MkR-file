package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalFileRepository
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.FolderCategory
import com.example.model.FolderCustomization
import com.example.model.IconSizeOption
import com.example.model.SortField
import com.example.model.SortOrder
import com.example.ui.components.CircularCommandButton
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.PdfThumbnailBadge
import com.example.ui.theme.LocalAppDesignTokens
import com.example.ui.viewmodel.SearchScope
import com.example.ui.viewmodel.SearchUiState
import java.io.File

@Composable
fun SearchScreen(
    state: SearchUiState,
    folderCustomizations: List<FolderCustomization> = emptyList(),
    categories: List<FolderCategory> = emptyList(),
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onScopeChange: (SearchScope) -> Unit,
    onSortChange: (SortField, SortOrder) -> Unit,
    onOpenResult: (FileItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    val customizationsByPath = remember(folderCustomizations) {
        folderCustomizations
            .filter { it.sourceId == FolderCustomization.SOURCE_LOCAL }
            .associateBy { it.folderPath.trimEnd('/').ifEmpty { "/" } }
    }
    val categoriesById = remember(categories) { categories.associateBy { it.id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CircularCommandButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.action_close),
                onClick = onBack,
                sizeOverride = 48.dp,
                modifier = Modifier.testTag("search_back_button"),
            )

            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.search_placeholder), color = tokens.textSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.primary)
                },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        CircularCommandButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Pulisci",
                            onClick = { onQueryChange("") },
                            sizeOverride = 48.dp,
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = tokens.surface,
                    unfocusedContainerColor = tokens.surface,
                    focusedBorderColor = tokens.primary,
                    unfocusedBorderColor = tokens.border,
                    focusedTextColor = tokens.textPrimary,
                    unfocusedTextColor = tokens.textPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("minimal_search_input"),
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(SearchScope.entries) { scope ->
                val selected = state.scope == scope
                Surface(
                    onClick = { onScopeChange(scope) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) tokens.selection else tokens.surface,
                    border = BorderStroke(1.dp, if (selected) tokens.primary else tokens.border),
                ) {
                    Text(
                        text = scope.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) tokens.primary else tokens.textSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            items(SortField.entries) { field ->
                val selected = state.sortField == field
                Surface(
                    onClick = {
                        val nextOrder = if (selected && state.sortOrder == SortOrder.ASC) {
                            SortOrder.DESC
                        } else {
                            SortOrder.ASC
                        }
                        onSortChange(field, nextOrder)
                    },
                    shape = RoundedCornerShape(50),
                    color = if (selected) tokens.surfaceElevated else tokens.surface,
                    border = BorderStroke(1.dp, if (selected) tokens.accent else tokens.border),
                ) {
                    val arrow = if (selected) {
                        if (state.sortOrder == SortOrder.ASC) " ↑" else " ↓"
                    } else ""
                    Text(
                        text = "${field.label}$arrow",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) tokens.accent else tokens.textSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.query.isBlank() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = tokens.textSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Cerca file o cartelle per nome",
                            style = MaterialTheme.typography.bodyLarge,
                            color = tokens.textSecondary,
                        )
                    }
                }
                state.isLoading -> {
                    CircularProgressIndicator(
                        color = tokens.primary,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                state.error != null -> {
                    Text(
                        text = state.error,
                        color = tokens.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                    )
                }
                state.results.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.empty_search_subtitle),
                        color = tokens.textSecondary,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(tokens.itemSpacing),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(state.results, key = { it.path }) { item ->
                            val shape = RoundedCornerShape(tokens.cornerRadius)
                            val custom = if (item.isDirectory) {
                                customizationsByPath[item.path.trimEnd('/').ifEmpty { "/" }]
                            } else null
                            val category = custom?.categoryId?.let { categoriesById[it] }
                            val customTint = custom?.colorArgb ?: category?.colorArgb
                            val displayName = custom?.customLabel?.takeIf { it.isNotBlank() } ?: item.name
                            Surface(
                                shape = shape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .clickable { onOpenResult(item) },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = tokens.verticalDensityPadding),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (item.category == FileCategory.PDF) {
                                        PdfThumbnailBadge(
                                            filePath = item.path,
                                            lastModifiedMillis = item.lastModifiedMillis,
                                            contentDescription = item.name,
                                            containerWidth = IconSizeOption.NORMAL.containerDp.dp,
                                            containerHeight = (IconSizeOption.NORMAL.containerDp * 1.15f).dp,
                                            fallbackIconSize = IconSizeOption.NORMAL.iconDp.dp,
                                        )
                                    } else {
                                        FileTypeBadge(
                                            category = item.category,
                                            containerSize = IconSizeOption.NORMAL.containerDp.dp,
                                            iconSize = IconSizeOption.NORMAL.iconDp.dp,
                                            customColorArgb = customTint,
                                            customIconKey = custom?.iconKey,
                                            customIconShape = custom?.iconShape,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = tokens.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (item.isDirectory && category != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(Color(category.colorArgb).copy(alpha = 0.2f))
                                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                                ) {
                                                    Text(
                                                        text = category.name,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(category.colorArgb),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = File(item.path).parent ?: item.path,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (!item.isDirectory) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = LocalFileRepository.formatBytes(item.sizeBytes),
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
        }
    }
}
