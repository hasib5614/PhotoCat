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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LocalAppStrings
import com.example.data.PhotoSource
import com.example.data.PhotocardFrameTemplate
import com.example.data.SavedCreationEntity
import com.example.ui.SavedSectionTab
import com.example.ui.components.EmptyPawIcon
import com.example.ui.components.PhotoSourceImage

@Composable
fun SavedScreen(
    activeSection: SavedSectionTab,
    favoriteFrames: List<PhotocardFrameTemplate>,
    previewPhoto: PhotoSource,
    creations: List<SavedCreationEntity>,
    isWideScreen: Boolean,
    onSelectSection: (SavedSectionTab) -> Unit,
    onFrameClick: (PhotocardFrameTemplate) -> Unit,
    onToggleFavoriteFrame: (PhotocardFrameTemplate) -> Unit,
    onCreationClick: (SavedCreationEntity) -> Unit,
    onShareCreation: (SavedCreationEntity) -> Unit,
    onDeleteCreation: (SavedCreationEntity) -> Unit,
    onExploreFrames: () -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var pendingDelete by remember { mutableStateOf<SavedCreationEntity?>(null) }
    val columns = if (isWideScreen) 3 else 2

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = strings.savedTitle,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.savedSummary(favoriteFrames.size, creations.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(18.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SavedSectionTab.entries.forEach { tab ->
                            val selected = activeSection == tab
                            val label = if (tab == SavedSectionTab.FAVORITES) {
                                "${strings.savedFavoritesTab} (${favoriteFrames.size})"
                            } else {
                                "${strings.savedEditsTab} (${creations.size})"
                            }
                            Surface(
                                onClick = { onSelectSection(tab) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("saved_tab_${tab.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (activeSection == SavedSectionTab.FAVORITES) {
                if (favoriteFrames.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptySavedState(
                            title = strings.emptyFavoritesTitle,
                            body = strings.emptyFavoritesBody,
                            actionLabel = strings.exploreFrames,
                            onAction = onExploreFrames
                        )
                    }
                } else {
                    items(favoriteFrames, key = { it.id }) { frame ->
                        PhotocardFrameTile(
                            template = frame,
                            photoSource = previewPhoto,
                            isFavorite = true,
                            onClick = { onFrameClick(frame) },
                            onToggleFavorite = { onToggleFavoriteFrame(frame) }
                        )
                    }
                }
            } else {
                if (creations.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptySavedState(
                            title = strings.emptyEditsTitle,
                            body = strings.emptyEditsBody,
                            actionLabel = strings.openStudio,
                            onAction = onOpenStudio
                        )
                    }
                } else {
                    items(creations, key = { it.id }) { creation ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(creation.aspectRatio.coerceIn(0.75f, 1.15f))
                                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                                        .clickable { onCreationClick(creation) }
                                ) {
                                    PhotoSourceImage(
                                        source = PhotoSource.LocalFileSource(creation.filePath),
                                        contentDescription = creation.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 4.dp)
                                ) {
                                    Text(
                                        text = creation.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${creation.filterName} • ${creation.cropLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = { onShareCreation(creation) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Share,
                                                contentDescription = strings.shareButton,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(onClick = { pendingDelete = creation }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = strings.deleteConfirm,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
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

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(strings.deleteTitle) },
            text = { Text(strings.deleteBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCreation(target)
                        pendingDelete = null
                    }
                ) {
                    Text(
                        text = strings.deleteConfirm,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun EmptySavedState(
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 56.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EmptyPawIcon()
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = onAction,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.testTag("empty_saved_action_button")
        ) {
            Text(actionLabel)
        }
    }
}
