package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BengaliFontOption
import com.example.data.CustomFrameEntity
import com.example.data.HeadlineAlign
import com.example.data.LocalAppStrings
import com.example.data.PhotoSource
import com.example.data.PhotocardCatalog
import com.example.data.PhotocardColorPalettes
import com.example.data.PhotocardEditState
import com.example.data.PhotocardFrameTemplate
import com.example.data.PhotocardQuickFilter
import com.example.data.PhotocardRatio
import com.example.data.PhotocardStudioTab
import com.example.ui.components.PhotoSourceImage
import com.example.ui.components.PhotocardThumbnail
import com.example.ui.components.PhotocardView
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun StudioScreen(
    state: PhotocardEditState,
    customFrames: List<CustomFrameEntity>,
    onPickPhoto: () -> Unit,
    onUploadCustomFrame: () -> Unit,
    onSelectCustomFrame: (CustomFrameEntity) -> Unit,
    onDeleteCustomFrame: (CustomFrameEntity) -> Unit,
    onResetDefaultPhoto: () -> Unit,
    onSelectTab: (PhotocardStudioTab) -> Unit,
    onSelectTemplate: (PhotocardFrameTemplate) -> Unit,
    onHeadlineChanged: (String) -> Unit,
    onBrandChanged: (String) -> Unit,
    onSourceChanged: (String) -> Unit,
    onDateChanged: (String) -> Unit,
    onRatioChanged: (PhotocardRatio) -> Unit,
    onFontChanged: (BengaliFontOption) -> Unit,
    onHeadlineScaleChanged: (Float) -> Unit,
    onToggleBold: (Boolean) -> Unit,
    onAlignChanged: (HeadlineAlign) -> Unit,
    onToggleShadow: (Boolean) -> Unit,
    onHeadlineColorChanged: (Color?) -> Unit,
    onPanelColorChanged: (Color?) -> Unit,
    onAccentColorChanged: (Color?) -> Unit,
    onResetColors: () -> Unit,
    onCustomFrameOpacityChanged: (Float) -> Unit,
    onToggleTextOnCustomFrame: (Boolean) -> Unit,
    onPhotoZoomChanged: (Float) -> Unit,
    onPhotoPanChanged: (Float, Float) -> Unit,
    onRotatePhoto: () -> Unit,
    onFlipPhoto: () -> Unit,
    onSelectFilter: (PhotocardQuickFilter) -> Unit,
    onToggleShowBrand: (Boolean) -> Unit,
    onToggleShowSource: (Boolean) -> Unit,
    onToggleShowDate: (Boolean) -> Unit,
    onToggleShowPattern: (Boolean) -> Unit,
    onResetStudio: () -> Unit,
    onSaveBitmap: (Bitmap) -> Unit,
    onShareBitmap: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val graphicsLayer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val isCustomFrameMode = state.customFrameOverlayPath != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.studioTitle,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isCustomFrameMode) {
                            "${strings.customFramePrefix}: ${state.customFrameName ?: ""}"
                        } else {
                            "#${state.template.number.toString().padStart(2, '0')} • ${state.template.name}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onResetStudio,
                        modifier = Modifier.testTag("studio_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.resetTooltip,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onPickPhoto,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.testTag("studio_pick_photo_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = strings.changePhoto,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.changePhoto,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Live Capturable Photocard Preview
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 360.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .drawWithContent {
                                graphicsLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(graphicsLayer)
                            }
                            .testTag("studio_photocard_preview")
                    ) {
                        PhotocardView(
                            state = state,
                            enablePhotoPan = true,
                            onPhotoPan = onPhotoPanChanged,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = strings.dragHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Studio Tab Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PhotocardStudioTab.entries.forEach { tab ->
                    val selected = state.activeTab == tab
                    val label = strings.studioTabLabel(tab)
                    val icon = when (tab) {
                        PhotocardStudioTab.FRAMES -> Icons.Rounded.GridView
                        PhotocardStudioTab.TEXT -> Icons.Rounded.TextFields
                        PhotocardStudioTab.PHOTO -> Icons.Rounded.Image
                        PhotocardStudioTab.STYLE -> Icons.Rounded.Palette
                    }
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_${tab.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Controls Panel
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (state.activeTab) {
                        PhotocardStudioTab.FRAMES -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.selectOrUploadFrame,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                FilledTonalUploadButton(
                                    label = strings.uploadFrameShort,
                                    onClick = onUploadCustomFrame
                                )
                            }

                            if (customFrames.isNotEmpty()) {
                                Text(
                                    text = strings.myFramesLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(customFrames, key = { it.id }) { cf ->
                                        val selected = state.customFrameOverlayPath == cf.filePath
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .width(92.dp)
                                                .clickable { onSelectCustomFrame(cf) }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(
                                                        width = if (selected) 2.5.dp else 1.dp,
                                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                            ) {
                                                PhotoSourceImage(state.photoSource, null, Modifier.fillMaxSize())
                                                PhotoSourceImage(
                                                    source = PhotoSource.LocalFileSource(cf.filePath),
                                                    contentDescription = cf.name,
                                                    contentScale = ContentScale.FillBounds,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                IconButton(
                                                    onClick = { onDeleteCustomFrame(cf) },
                                                    modifier = Modifier.align(Alignment.TopEnd)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(22.dp)
                                                            .background(Color.Black.copy(alpha = 0.6f), CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.DeleteOutline,
                                                            contentDescription = strings.deleteConfirm,
                                                            modifier = Modifier.size(13.dp),
                                                            tint = Color.White
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = cf.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = strings.demoFramesLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(PhotocardCatalog.allFrames, key = { it.id }) { frame ->
                                    val selected = !isCustomFrameMode && frame.id == state.template.id
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .width(96.dp)
                                            .clickable { onSelectTemplate(frame) }
                                            .testTag("studio_frame_pick_${frame.number}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(
                                                    width = if (selected) 2.5.dp else 0.8.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                        ) {
                                            PhotocardThumbnail(
                                                template = frame,
                                                photoSource = state.photoSource,
                                                headline = state.headline,
                                                brandName = state.brandName,
                                                sourceLabel = state.sourceLabel,
                                                dateText = state.dateText
                                            )
                                        }
                                        Text(
                                            text = "${frame.number}. ${frame.name}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        PhotocardStudioTab.TEXT -> {
                            if (isCustomFrameMode) {
                                ToggleRow(
                                    label = strings.showTextOnCustomFrame,
                                    checked = state.showTextOnCustomFrame,
                                    onCheckedChange = onToggleTextOnCustomFrame
                                )
                            }

                            OutlinedTextField(
                                value = state.headline,
                                onValueChange = onHeadlineChanged,
                                label = { Text(strings.headlineLabel) },
                                minLines = 2,
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("studio_headline_input")
                            )

                            Text(
                                text = strings.chooseFontLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(BengaliFontOption.entries) { fontOpt ->
                                    val selected = state.fontOption == fontOpt
                                    Surface(
                                        onClick = { onFontChanged(fontOpt) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier.testTag("font_opt_${fontOpt.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = fontOpt.previewText,
                                                fontFamily = fontOpt.resolve(state.template.fontStyle),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = fontOpt.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            ColorSwatchRow(
                                label = strings.textColorLabel,
                                defaultLabel = strings.defaultColorLabel,
                                colors = PhotocardColorPalettes.textColors,
                                selectedColor = state.customHeadlineColor,
                                onSelectColor = onHeadlineColorChanged,
                                onReset = { onHeadlineColorChanged(null) }
                            )

                            LabeledStudioSlider(
                                label = strings.fontSizeLabel,
                                valueText = "${(state.headlineScale * 100f).roundToInt()}%",
                                value = state.headlineScale,
                                valueRange = 0.78f..1.35f,
                                onValueChange = onHeadlineScaleChanged
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HeadlineAlign.entries.forEach { align ->
                                    val selected = state.headlineAlign == align
                                    val icon = when (align) {
                                        HeadlineAlign.LEFT -> Icons.AutoMirrored.Rounded.FormatAlignLeft
                                        HeadlineAlign.CENTER -> Icons.Rounded.FormatAlignCenter
                                        HeadlineAlign.RIGHT -> Icons.AutoMirrored.Rounded.FormatAlignRight
                                    }
                                    Surface(
                                        onClick = { onAlignChanged(align) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = align.name,
                                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                FilterChip(
                                    selected = state.headlineBold,
                                    onClick = { onToggleBold(!state.headlineBold) },
                                    label = { Text(strings.boldLabel, fontWeight = FontWeight.Bold) }
                                )
                                FilterChip(
                                    selected = state.textShadowEnabled,
                                    onClick = { onToggleShadow(!state.textShadowEnabled) },
                                    label = { Text(strings.shadowLabel) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.brandName,
                                    onValueChange = onBrandChanged,
                                    label = { Text(strings.brandLabel) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = state.sourceLabel,
                                    onValueChange = onSourceChanged,
                                    label = { Text(strings.sourceLabel) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = state.dateText,
                                onValueChange = onDateChanged,
                                label = { Text(strings.dateLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        PhotocardStudioTab.PHOTO -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onPickPhoto,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.changePhoto)
                                }
                                OutlinedButton(
                                    onClick = onResetDefaultPhoto,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(strings.demoPhotoButton)
                                }
                            }

                            if (isCustomFrameMode) {
                                LabeledStudioSlider(
                                    label = strings.customFrameOpacity,
                                    valueText = "${(state.customFrameOpacity * 100f).roundToInt()}%",
                                    value = state.customFrameOpacity,
                                    valueRange = 0.3f..1f,
                                    onValueChange = onCustomFrameOpacityChanged
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRotatePhoto,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.RotateRight, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.rotateLabel)
                                }
                                OutlinedButton(
                                    onClick = onFlipPhoto,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Flip, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.flipLabel)
                                }
                            }

                            LabeledStudioSlider(
                                label = strings.zoomLabel,
                                valueText = "${(state.photoZoom * 100f).roundToInt()}%",
                                value = state.photoZoom,
                                valueRange = 1f..2.5f,
                                onValueChange = onPhotoZoomChanged
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PhotocardQuickFilter.entries) { filter ->
                                    val selected = state.photoFilter == filter
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectFilter(filter) },
                                        label = { Text(strings.filterLabel(filter)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                        }

                        PhotocardStudioTab.STYLE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PhotocardRatio.entries.forEach { r ->
                                        val selected = state.ratio == r
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onRatioChanged(r) },
                                            label = {
                                                Text(
                                                    if (r == PhotocardRatio.SQUARE) strings.squareRatioLabel else strings.portraitRatioLabel
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }

                                if (state.customPanelColor != null || state.customAccentColor != null || state.customHeadlineColor != null) {
                                    TextButton(onClick = onResetColors) {
                                        Text(strings.resetColorsLabel)
                                    }
                                }
                            }

                            ColorSwatchRow(
                                label = strings.panelColorLabel,
                                defaultLabel = strings.defaultColorLabel,
                                colors = PhotocardColorPalettes.panelColors,
                                selectedColor = state.customPanelColor,
                                onSelectColor = onPanelColorChanged,
                                onReset = { onPanelColorChanged(null) }
                            )

                            ColorSwatchRow(
                                label = strings.accentColorLabel,
                                defaultLabel = strings.defaultColorLabel,
                                colors = PhotocardColorPalettes.accentColors,
                                selectedColor = state.customAccentColor,
                                onSelectColor = onAccentColorChanged,
                                onReset = { onAccentColorChanged(null) }
                            )

                            ToggleRow(strings.showBrandLabel, state.showBrand, onToggleShowBrand)
                            ToggleRow(strings.showSourceLabel, state.showSourceBadge, onToggleShowSource)
                            ToggleRow(strings.showDateLabel, state.showDateBar, onToggleShowDate)
                            ToggleRow(strings.showPatternLabel, state.showPattern, onToggleShowPattern)
                        }
                    }
                }
            }

            // Save & Share Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            runCatching { graphicsLayer.toImageBitmap().asAndroidBitmap() }
                                .onSuccess { onShareBitmap(it) }
                        }
                    },
                    enabled = !state.isExporting,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("studio_share_button")
                ) {
                    Icon(Icons.Rounded.Share, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.shareButton)
                }

                Button(
                    onClick = {
                        scope.launch {
                            runCatching { graphicsLayer.toImageBitmap().asAndroidBitmap() }
                                .onSuccess { onSaveBitmap(it) }
                        }
                    },
                    enabled = !state.isExporting,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("studio_save_button")
                ) {
                    if (state.isExporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(strings.savingLabel)
                    } else {
                        Icon(Icons.Rounded.Download, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.saveButton)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilledTonalUploadButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.testTag("studio_upload_frame_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.FileUpload,
                contentDescription = label,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    defaultLabel: String,
    colors: List<Color>,
    selectedColor: Color?,
    onSelectColor: (Color) -> Unit,
    onReset: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            if (selectedColor != null) {
                Text(
                    text = defaultLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable(onClick = onReset)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(colors) { color ->
                val isSelected = selectedColor == color
                val checkTint = if (color.luminance() > 0.5f) Color(0xFF1A1614) else Color.White
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onSelectColor(color) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, "Selected", tint = checkTint, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun LabeledStudioSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        )
    }
}
