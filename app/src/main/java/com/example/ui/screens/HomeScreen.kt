package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FavoriteSource
import com.example.model.FileCategory
import com.example.model.MenuStyleOption
import com.example.ui.components.BottomDualCommandRow
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.MinimalTopBar
import com.example.ui.theme.LocalAppDesignTokens
import com.example.ui.viewmodel.FavoriteCardModel

@Composable
fun HomeScreen(
    favoriteCards: List<FavoriteCardModel>,
    gridColumns: Int,
    onToggleGridColumns: () -> Unit,
    onOpenFavorite: (String) -> Unit,
    onCustomizeFavorite: (FavoriteCardModel) -> Unit,
    onRelinkFavorite: (FavoriteCardModel) -> Unit,
    onRenameFavorite: (FavoriteCardModel) -> Unit,
    onMoveFavorite: (String, String, Int) -> Unit,
    onRemoveFavorite: (String, String) -> Unit,
    onManageCategoriesClick: () -> Unit,
    onAddFavoriteClick: () -> Unit,
    onCreateFolderClick: () -> Unit,
    onOpenLocalFiles: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    var addMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background),
    ) {
        MinimalTopBar(
            title = stringResource(R.string.app_name),
            leadingImageRes = R.drawable.home_brand_avatar,
            onSearchClick = onOpenSearch,
            onSettingsClick = onOpenSettings,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Cartelle preferite",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.textPrimary,
                )
                Text(
                    text = if (favoriteCards.isEmpty()) "Nessun elemento salvato"
                    else "${favoriteCards.size} in griglia • $gridColumns colonne",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.textSecondary,
                )
            }

            Surface(
                onClick = onToggleGridColumns,
                shape = RoundedCornerShape(50),
                color = tokens.surface,
                border = BorderStroke(1.dp, tokens.border),
                modifier = Modifier.testTag("home_grid_columns_toggle"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "Cambia colonne griglia",
                        tint = tokens.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "${gridColumns}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.textPrimary,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (favoriteCards.isEmpty()) {
                HomeEmptyFavoritesState(
                    onAddFavoriteClick = onAddFavoriteClick,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns.coerceIn(2, 3)),
                    contentPadding = PaddingValues(
                        start = 10.dp,
                        end = 10.dp,
                        top = 6.dp,
                        bottom = 20.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_favorites_grid"),
                ) {
                    itemsIndexed(
                        favoriteCards,
                        key = { _, c -> "${c.customization.sourceId}:${c.customization.folderPath}" },
                    ) { index, card ->
                        HomeFavoriteCard(
                            card = card,
                            canMoveEarlier = index > 0,
                            canMoveLater = index < favoriteCards.lastIndex,
                            onOpen = {
                                if (card.exists) {
                                    onOpenFavorite(card.customization.folderPath)
                                } else {
                                    onRelinkFavorite(card)
                                }
                            },
                            onCustomize = { onCustomizeFavorite(card) },
                            onRelink = { onRelinkFavorite(card) },
                            onRename = { onRenameFavorite(card) },
                            onMoveEarlier = {
                                onMoveFavorite(card.customization.sourceId, card.customization.folderPath, -1)
                            },
                            onMoveLater = {
                                onMoveFavorite(card.customization.sourceId, card.customization.folderPath, 1)
                            },
                            onRemove = {
                                onRemoveFavorite(card.customization.sourceId, card.customization.folderPath)
                            },
                        )
                    }
                }
            }
        }

        BottomDualCommandRow(
            onAddClick = { addMenuExpanded = true },
            addContent = {
                val menuBg = if (tokens.menuStyle == MenuStyleOption.TRANSLUCENT) {
                    tokens.surfaceElevated.copy(alpha = 0.88f)
                } else tokens.surfaceElevated
                DropdownMenu(
                    expanded = addMenuExpanded,
                    onDismissRequest = { addMenuExpanded = false },
                    containerColor = menuBg,
                    shape = RoundedCornerShape(tokens.cornerRadius),
                ) {
                    DropdownMenuItem(
                        text = { Text("Aggiungi cartella ai preferiti", color = tokens.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = tokens.primary) },
                        onClick = {
                            addMenuExpanded = false
                            onAddFavoriteClick()
                        },
                        modifier = Modifier.testTag("home_add_favorite_option"),
                    )
                    DropdownMenuItem(
                        text = { Text("Gestisci categorie e stili", color = tokens.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null, tint = tokens.primary) },
                        onClick = {
                            addMenuExpanded = false
                            onManageCategoriesClick()
                        },
                        modifier = Modifier.testTag("home_manage_categories_option"),
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_new_folder), color = tokens.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = tokens.icon) },
                        onClick = {
                            addMenuExpanded = false
                            onCreateFolderClick()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.nav_local_files), color = tokens.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = tokens.icon) },
                        onClick = {
                            addMenuExpanded = false
                            onOpenLocalFiles()
                        },
                    )
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeFavoriteCard(
    card: FavoriteCardModel,
    canMoveEarlier: Boolean,
    canMoveLater: Boolean,
    onOpen: () -> Unit,
    onCustomize: () -> Unit,
    onRelink: () -> Unit,
    onRename: () -> Unit,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onRemove: () -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    var menuExpanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(tokens.cornerRadius)
    val customTint = card.customization.colorArgb ?: card.category?.colorArgb

    Surface(
        shape = shape,
        color = Color.Transparent,
        border = if (!card.exists) BorderStroke(1.dp, tokens.error.copy(alpha = 0.7f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                onClick = onOpen,
                onLongClick = { menuExpanded = true },
            )
            .testTag("home_fav_${card.displayLabel}"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 6.dp, top = 14.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FileTypeBadge(
                    category = FileCategory.FOLDER,
                    containerSize = 52.dp,
                    iconSize = 28.dp,
                    customColorArgb = customTint,
                    customIconKey = card.customization.iconKey,
                    customIconShape = card.customization.iconShape,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = card.displayLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = tokens.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )

                val countLabel = card.childCount?.toString()
                    ?: if (!card.exists) "Mancante" else null
                if (countLabel != null) {
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (card.exists) tokens.textSecondary else tokens.error,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Opzioni per ${card.displayLabel}",
                        tint = tokens.textSecondary.copy(alpha = 0.72f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                val menuBg = if (tokens.menuStyle == MenuStyleOption.TRANSLUCENT) {
                    tokens.surfaceElevated.copy(alpha = 0.88f)
                } else tokens.surfaceElevated
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = menuBg,
                    shape = RoundedCornerShape(tokens.cornerRadius),
                ) {
                    if (card.exists) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_open), color = tokens.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = tokens.icon) },
                            onClick = {
                                menuExpanded = false
                                onOpen()
                            },
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("Correggi percorso", color = tokens.error) },
                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, tint = tokens.error) },
                            onClick = {
                                menuExpanded = false
                                onRelink()
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Personalizza stile", color = tokens.primary) },
                        leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null, tint = tokens.primary) },
                        onClick = {
                            menuExpanded = false
                            onCustomize()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Modifica nome", color = tokens.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, contentDescription = null, tint = tokens.icon) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        },
                    )
                    if (canMoveEarlier) {
                        DropdownMenuItem(
                            text = { Text("Sposta prima", color = tokens.textPrimary) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = tokens.icon) },
                            onClick = {
                                menuExpanded = false
                                onMoveEarlier()
                            },
                        )
                    }
                    if (canMoveLater) {
                        DropdownMenuItem(
                            text = { Text("Sposta dopo", color = tokens.textPrimary) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = tokens.icon) },
                            onClick = {
                                menuExpanded = false
                                onMoveLater()
                            },
                        )
                    }
                    HorizontalDivider(color = tokens.border.copy(alpha = 0.5f))
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_remove_favorite), color = tokens.error) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = tokens.error) },
                        onClick = {
                            menuExpanded = false
                            onRemove()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeEmptyFavoritesState(
    onAddFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    Surface(
        shape = RoundedCornerShape(tokens.cornerRadius),
        color = tokens.surface,
        border = BorderStroke(1.dp, tokens.border.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(tokens.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkAdd,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Nessuna cartella preferita",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = tokens.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Aggiungi le tue cartelle più usate per aprirle subito dalla schermata iniziale.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onAddFavoriteClick,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("empty_home_add_favorite"),
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Aggiungi cartella")
                }
            }
        }
    }
}
