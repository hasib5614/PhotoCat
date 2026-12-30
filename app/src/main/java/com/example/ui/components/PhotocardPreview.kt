package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BengaliFontOption
import com.example.data.FrameLayoutStyle
import com.example.data.FramePatternType
import com.example.data.HeadlineAlign
import com.example.data.PhotoSource
import com.example.data.PhotocardCatalog
import com.example.data.PhotocardEditState
import com.example.data.PhotocardFrameTemplate
import com.example.data.PhotocardQuickFilter
import com.example.data.PhotocardRatio
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.NotoSerifBengaliFontFamily

@Composable
fun PhotocardView(
    state: PhotocardEditState,
    modifier: Modifier = Modifier,
    enablePhotoPan: Boolean = false,
    onPhotoPan: ((Float, Float) -> Unit)? = null
) {
    // Apply user color overrides cleanly onto a derived template
    val effectivePanel = state.customPanelColor ?: state.template.panelColor
    val effectivePanelSecondary = if (state.customPanelColor != null) {
        if (effectivePanel.luminance() > 0.5f) {
            Color(
                red = (effectivePanel.red * 0.94f).coerceIn(0f, 1f),
                green = (effectivePanel.green * 0.94f).coerceIn(0f, 1f),
                blue = (effectivePanel.blue * 0.94f).coerceIn(0f, 1f)
            )
        } else {
            Color(
                red = (effectivePanel.red + 0.08f).coerceIn(0f, 1f),
                green = (effectivePanel.green + 0.08f).coerceIn(0f, 1f),
                blue = (effectivePanel.blue + 0.08f).coerceIn(0f, 1f)
            )
        }
    } else {
        state.template.panelSecondaryColor
    }
    val effectiveFooterBg = if (state.customPanelColor != null) {
        Color(
            red = (effectivePanel.red * 0.72f).coerceIn(0f, 1f),
            green = (effectivePanel.green * 0.72f).coerceIn(0f, 1f),
            blue = (effectivePanel.blue * 0.72f).coerceIn(0f, 1f)
        )
    } else {
        state.template.footerBgColor
    }

    val effectiveTemplate = state.template.copy(
        panelColor = effectivePanel,
        panelSecondaryColor = effectivePanelSecondary,
        footerBgColor = effectiveFooterBg,
        headlineColor = state.customHeadlineColor ?: state.template.headlineColor,
        accentColor = state.customAccentColor ?: state.template.accentColor,
        sourceColor = state.customSourceColor ?: state.customAccentColor ?: state.template.sourceColor,
        footerTextColor = if (state.customPanelColor != null && effectivePanel.luminance() > 0.5f) {
            Color(0xFFFFFFFF)
        } else {
            state.template.footerTextColor
        }
    )

    PhotocardCanvas(
        template = effectiveTemplate,
        photoSource = state.photoSource,
        headline = state.headline,
        brandName = state.brandName,
        sourceLabel = state.sourceLabel,
        dateText = state.dateText,
        ratio = state.ratio,
        fontOption = state.fontOption,
        headlineScale = state.headlineScale,
        headlineBold = state.headlineBold,
        headlineAlign = state.headlineAlign,
        textShadowEnabled = state.textShadowEnabled,
        customFrameOverlayPath = state.customFrameOverlayPath,
        customFrameOpacity = state.customFrameOpacity,
        showTextOnCustomFrame = state.showTextOnCustomFrame,
        photoZoom = state.photoZoom,
        photoPanX = state.photoPanX,
        photoPanY = state.photoPanY,
        photoRotation = state.photoRotation,
        photoFlipH = state.photoFlipH,
        photoFilter = state.photoFilter,
        showBrand = state.showBrand,
        showSourceBadge = state.showSourceBadge,
        showDateBar = state.showDateBar,
        showPattern = state.showPattern,
        enablePhotoPan = enablePhotoPan,
        onPhotoPan = onPhotoPan,
        modifier = modifier
    )
}

@Composable
fun PhotocardThumbnail(
    template: PhotocardFrameTemplate,
    photoSource: PhotoSource,
    headline: String = PhotocardCatalog.DEFAULT_HEADLINE,
    brandName: String = PhotocardCatalog.DEFAULT_BRAND,
    sourceLabel: String = PhotocardCatalog.DEFAULT_SOURCE,
    dateText: String = PhotocardCatalog.DEFAULT_DATE,
    modifier: Modifier = Modifier
) {
    PhotocardCanvas(
        template = template,
        photoSource = photoSource,
        headline = headline,
        brandName = brandName,
        sourceLabel = sourceLabel,
        dateText = dateText,
        ratio = PhotocardRatio.SQUARE,
        fontOption = BengaliFontOption.AUTO,
        headlineScale = 1f,
        headlineBold = true,
        headlineAlign = HeadlineAlign.CENTER,
        textShadowEnabled = false,
        customFrameOverlayPath = null,
        customFrameOpacity = 1f,
        showTextOnCustomFrame = false,
        photoZoom = 1f,
        photoPanX = 0f,
        photoPanY = 0f,
        photoRotation = 0,
        photoFlipH = false,
        photoFilter = PhotocardQuickFilter.NATURAL,
        showBrand = true,
        showSourceBadge = true,
        showDateBar = true,
        showPattern = true,
        enablePhotoPan = false,
        onPhotoPan = null,
        modifier = modifier
    )
}

@Composable
private fun PhotocardCanvas(
    template: PhotocardFrameTemplate,
    photoSource: PhotoSource,
    headline: String,
    brandName: String,
    sourceLabel: String,
    dateText: String,
    ratio: PhotocardRatio,
    fontOption: BengaliFontOption,
    headlineScale: Float,
    headlineBold: Boolean,
    headlineAlign: HeadlineAlign,
    textShadowEnabled: Boolean,
    customFrameOverlayPath: String?,
    customFrameOpacity: Float,
    showTextOnCustomFrame: Boolean,
    photoZoom: Float,
    photoPanX: Float,
    photoPanY: Float,
    photoRotation: Int,
    photoFlipH: Boolean,
    photoFilter: PhotocardQuickFilter,
    showBrand: Boolean,
    showSourceBadge: Boolean,
    showDateBar: Boolean,
    showPattern: Boolean,
    enablePhotoPan: Boolean,
    onPhotoPan: ((Float, Float) -> Unit)?,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ratio.ratio)
            .background(template.panelColor)
    ) {
        val w = maxWidth
        val unit = (w.value / 360f).coerceIn(0.24f, 1.4f)

        val fontFamily = fontOption.resolve(template.fontStyle)
        val weight = if (headlineBold) FontWeight.Bold else FontWeight.Medium
        val textAlign = headlineAlign.toTextAlign()
        val textShadow = if (textShadowEnabled) {
            Shadow(
                color = Color.Black.copy(alpha = 0.65f),
                offset = Offset(2f * unit, 3f * unit),
                blurRadius = 8f * unit
            )
        } else {
            null
        }

        val headlineSize = (20.5f * unit * headlineScale).sp
        val headlineLineHeight = (27.5f * unit * headlineScale).sp
        val sourceSize = (13f * unit).sp
        val brandSize = (12.5f * unit).sp
        val badgeSize = (10.5f * unit).sp
        val dateSize = (10.2f * unit).sp

        // CUSTOM UPLOADED FRAME OVERLAY MODE
        if (customFrameOverlayPath != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                // User Photo underneath (zoomable, draggable, rotatable, filterable!)
                CardPhotoBox(
                    source = photoSource,
                    zoom = photoZoom,
                    panX = photoPanX,
                    panY = photoPanY,
                    rotation = photoRotation,
                    flipH = photoFlipH,
                    filter = photoFilter,
                    enablePan = enablePhotoPan,
                    onPan = onPhotoPan
                )

                // Uploaded PNG/JPG Frame Overlay layered sharply on top
                PhotoSourceImage(
                    source = PhotoSource.LocalFileSource(customFrameOverlayPath),
                    contentDescription = "Custom frame overlay",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(customFrameOpacity.coerceIn(0.2f, 1f))
                )

                // Optional editable Bengali text layered on top of custom frame
                if (showTextOnCustomFrame) {
                    TopOverlayChrome(template, brandName, sourceLabel, showBrand, showSourceBadge, brandSize, badgeSize, unit)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = (16f * unit).dp, vertical = (14f * unit).dp),
                        horizontalAlignment = when (headlineAlign) {
                            HeadlineAlign.LEFT -> Alignment.Start
                            HeadlineAlign.CENTER -> Alignment.CenterHorizontally
                            HeadlineAlign.RIGHT -> Alignment.End
                        },
                        verticalArrangement = Arrangement.spacedBy((4f * unit).dp)
                    ) {
                        Text(
                            text = headline,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = weight,
                                fontSize = headlineSize,
                                lineHeight = headlineLineHeight,
                                color = template.headlineColor,
                                textAlign = textAlign,
                                shadow = textShadow
                            ),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (showDateBar && dateText.isNotBlank()) {
                            Text(
                                text = dateText,
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = dateSize,
                                    color = template.sourceColor,
                                    shadow = textShadow
                                )
                            )
                        }
                    }
                }
            }
            return@BoxWithConstraints
        }

        // BUILT-IN 25 TEMPLATE LAYOUTS
        when (template.layout) {
            FrameLayoutStyle.SPLIT_BOTTOM -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(0.61f)) {
                        CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                        TopOverlayChrome(template, brandName, sourceLabel, showBrand, showSourceBadge, brandSize, badgeSize, unit)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((3.5f * unit).coerceAtLeast(1.2f).dp)
                            .background(template.accentColor)
                    )
                    HeadlinePanel(
                        template = template,
                        headline = headline,
                        sourceLabel = sourceLabel,
                        showPattern = showPattern,
                        fontFamily = fontFamily,
                        fontWeight = weight,
                        textAlign = textAlign,
                        textShadow = textShadow,
                        headlineSize = headlineSize,
                        headlineLineHeight = headlineLineHeight,
                        sourceSize = sourceSize,
                        unit = unit,
                        modifier = Modifier.fillMaxWidth().weight(0.39f)
                    )
                    if (showDateBar) {
                        FooterDateBar(
                            template = template,
                            dateText = dateText,
                            sourceLabel = if (showSourceBadge) "" else sourceLabel,
                            fontSize = dateSize,
                            unit = unit
                        )
                    }
                }
            }

            FrameLayoutStyle.TOP_HEADLINE -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.40f)
                            .background(Brush.verticalGradient(listOf(template.panelColor, template.panelSecondaryColor)))
                            .drawBehind {
                                if (showPattern) drawFramePattern(template.pattern, template.headlineColor.copy(alpha = 0.08f), unit)
                            }
                            .padding(horizontal = (14f * unit).dp, vertical = (10f * unit).dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showBrand) {
                                Text(
                                    text = brandName,
                                    fontFamily = HindSiliguriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = brandSize,
                                    color = template.brandTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Spacer(Modifier.width(1.dp))
                            }
                            if (showSourceBadge) {
                                BadgeChip(sourceLabel, template, badgeSize, unit)
                            }
                        }

                        Text(
                            text = headline,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = weight,
                                fontSize = headlineSize,
                                lineHeight = headlineLineHeight,
                                color = template.headlineColor,
                                textAlign = textAlign,
                                shadow = textShadow
                            ),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = (4f * unit).dp)
                        )

                        Box(
                            modifier = Modifier
                                .width((48f * unit).dp)
                                .height((2.5f * unit).coerceAtLeast(1f).dp)
                                .background(template.accentColor, RoundedCornerShape(2.dp))
                        )
                    }

                    Box(modifier = Modifier.fillMaxWidth().height((3f * unit).coerceAtLeast(1f).dp).background(template.accentColor))

                    Box(modifier = Modifier.fillMaxWidth().weight(0.60f)) {
                        CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                        if (showDateBar) {
                            Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                                FooterDateBar(template, dateText, "", dateSize, unit)
                            }
                        }
                    }
                }
            }

            FrameLayoutStyle.OVERLAY_GRADIENT -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.25f),
                                    0.38f to Color.Transparent,
                                    0.68f to template.panelColor.copy(alpha = 0.85f),
                                    1.0f to template.panelColor.copy(alpha = 0.98f)
                                )
                            )
                    )

                    if (showPattern) {
                        Canvas(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.45f).align(Alignment.BottomCenter)) {
                            drawFramePattern(template.pattern, template.accentColor.copy(alpha = 0.08f), unit)
                        }
                    }

                    TopOverlayChrome(template, brandName, sourceLabel, showBrand, showSourceBadge, brandSize, badgeSize, unit)

                    Column(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = (16f * unit).dp, vertical = (10f * unit).dp),
                            horizontalAlignment = when (headlineAlign) {
                                HeadlineAlign.LEFT -> Alignment.Start
                                HeadlineAlign.CENTER -> Alignment.CenterHorizontally
                                HeadlineAlign.RIGHT -> Alignment.End
                            },
                            verticalArrangement = Arrangement.spacedBy((6f * unit).dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width((46f * unit).dp)
                                    .height((3f * unit).coerceAtLeast(1f).dp)
                                    .background(template.accentColor, RoundedCornerShape(2.dp))
                            )
                            Text(
                                text = headline,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontWeight = weight,
                                    fontSize = headlineSize,
                                    lineHeight = headlineLineHeight,
                                    color = template.headlineColor,
                                    textAlign = textAlign,
                                    shadow = textShadow
                                ),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (sourceLabel.isNotBlank()) {
                                Text(
                                    text = sourceLabel,
                                    fontFamily = HindSiliguriFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = sourceSize,
                                    color = template.sourceColor
                                )
                            }
                        }
                        if (showDateBar) {
                            FooterDateBar(template, dateText, "", dateSize, unit)
                        }
                    }
                }
            }

            FrameLayoutStyle.FLOATING_CARD -> {
                Column(modifier = Modifier.fillMaxSize().background(template.panelColor)) {
                    Box(modifier = Modifier.fillMaxWidth().weight(0.62f)) {
                        CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                        TopOverlayChrome(template, brandName, sourceLabel, showBrand, showSourceBadge, brandSize, badgeSize, unit)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.38f)
                            .drawBehind {
                                if (showPattern) drawFramePattern(template.pattern, template.headlineColor.copy(alpha = 0.08f), unit)
                            }
                    ) {
                        Surface(
                            shape = RoundedCornerShape((14f * unit).dp),
                            color = template.panelSecondaryColor,
                            shadowElevation = (4f * unit).dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = (14f * unit).dp)
                                .offset(y = (-(18f * unit)).dp)
                                .border(
                                    width = (1.5f * unit).coerceAtLeast(0.7f).dp,
                                    color = template.accentColor,
                                    shape = RoundedCornerShape((14f * unit).dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = (12f * unit).dp, vertical = (10f * unit).dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy((4f * unit).dp)
                            ) {
                                Text(
                                    text = headline,
                                    style = TextStyle(
                                        fontFamily = fontFamily,
                                        fontWeight = weight,
                                        fontSize = (headlineSize.value * 0.94f).sp,
                                        lineHeight = (headlineLineHeight.value * 0.94f).sp,
                                        color = template.headlineColor,
                                        textAlign = textAlign,
                                        shadow = textShadow
                                    ),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (sourceLabel.isNotBlank()) {
                                    Text(
                                        text = "— $sourceLabel —",
                                        fontFamily = HindSiliguriFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = (sourceSize.value * 0.92f).sp,
                                        color = template.sourceColor
                                    )
                                }
                            }
                        }

                        if (showDateBar) {
                            Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                                FooterDateBar(template, dateText, "", dateSize, unit)
                            }
                        }
                    }
                }
            }

            FrameLayoutStyle.INSET_BORDER -> {
                val framePad = (12f * unit).dp
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(template.panelColor)
                        .drawBehind {
                            if (showPattern) drawFramePattern(template.pattern, template.headlineColor.copy(alpha = 0.06f), unit)
                        }
                        .padding(start = framePad, end = framePad, top = framePad)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.60f)
                            .clip(RoundedCornerShape((10f * unit).dp))
                            .border((1.5f * unit).coerceAtLeast(0.7f).dp, template.accentColor.copy(alpha = 0.85f), RoundedCornerShape((10f * unit).dp))
                    ) {
                        CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                        TopOverlayChrome(template, brandName, sourceLabel, showBrand, showSourceBadge, brandSize, badgeSize, unit)
                    }

                    HeadlinePanel(
                        template = template,
                        headline = headline,
                        sourceLabel = sourceLabel,
                        showPattern = false,
                        fontFamily = fontFamily,
                        fontWeight = weight,
                        textAlign = textAlign,
                        textShadow = textShadow,
                        headlineSize = (headlineSize.value * 0.94f).sp,
                        headlineLineHeight = (headlineLineHeight.value * 0.94f).sp,
                        sourceSize = sourceSize,
                        unit = unit,
                        modifier = Modifier.fillMaxWidth().weight(0.40f)
                    )

                    if (showDateBar) {
                        FooterDateBar(template, dateText, "", dateSize, unit, fullWidthRounded = true)
                        Spacer(modifier = Modifier.height((6f * unit).dp))
                    }
                }
            }

            FrameLayoutStyle.DOUBLE_FRAME -> {
                Box(modifier = Modifier.fillMaxSize().background(template.panelColor)) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.fillMaxWidth().weight(0.60f)) {
                            CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                            TopOverlayChrome(template, brandName, sourceLabel, showBrand, showSourceBadge, brandSize, badgeSize, unit)
                        }
                        Box(modifier = Modifier.fillMaxWidth().height((2.5f * unit).coerceAtLeast(1f).dp).background(template.accentColor))
                        HeadlinePanel(
                            template = template,
                            headline = headline,
                            sourceLabel = sourceLabel,
                            showPattern = showPattern,
                            fontFamily = fontFamily,
                            fontWeight = weight,
                            textAlign = textAlign,
                            textShadow = textShadow,
                            headlineSize = (headlineSize.value * 0.93f).sp,
                            headlineLineHeight = (headlineLineHeight.value * 0.94f).sp,
                            sourceSize = sourceSize,
                            unit = unit,
                            modifier = Modifier.fillMaxWidth().weight(0.40f)
                        )
                        if (showDateBar) {
                            FooterDateBar(template, dateText, "", dateSize, unit)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding((6f * unit).dp)
                            .border((1.2f * unit).coerceAtLeast(0.6f).dp, template.accentColor.copy(alpha = 0.85f))
                            .padding((3f * unit).dp)
                            .border((0.7f * unit).coerceAtLeast(0.4f).dp, template.accentColor.copy(alpha = 0.45f))
                    )
                }
            }

            FrameLayoutStyle.DIAGONAL_CUT -> {
                val slantShape = GenericShape { size, _ ->
                    moveTo(0f, size.height * 0.14f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.66f).align(Alignment.TopCenter)) {
                        CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                        TopOverlayChrome(template, brandName, sourceLabel, showBrand, showSourceBadge, brandSize, badgeSize, unit)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.445f)
                            .align(Alignment.BottomCenter)
                            .clip(slantShape)
                            .background(template.accentColor)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.43f)
                            .align(Alignment.BottomCenter)
                            .clip(slantShape)
                            .background(Brush.verticalGradient(listOf(template.panelSecondaryColor, template.panelColor)))
                    ) {
                        Spacer(modifier = Modifier.height((14f * unit).dp))
                        HeadlinePanel(
                            template = template,
                            headline = headline,
                            sourceLabel = sourceLabel,
                            showPattern = showPattern,
                            fontFamily = fontFamily,
                            fontWeight = weight,
                            textAlign = textAlign,
                            textShadow = textShadow,
                            headlineSize = (headlineSize.value * 0.94f).sp,
                            headlineLineHeight = (headlineLineHeight.value * 0.94f).sp,
                            sourceSize = sourceSize,
                            unit = unit,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                        if (showDateBar) {
                            FooterDateBar(template, dateText, "", dateSize, unit)
                        }
                    }
                }
            }

            FrameLayoutStyle.SIDE_STRIPE -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(0.61f)) {
                        CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                        TopOverlayChrome(template, brandName, sourceLabel, showBrand, showSourceBadge, brandSize, badgeSize, unit)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.39f)
                            .background(template.panelColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width((8f * unit).coerceAtLeast(3f).dp)
                                .background(template.accentColor)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    if (showPattern) drawFramePattern(template.pattern, template.headlineColor.copy(alpha = 0.08f), unit)
                                }
                                .padding(horizontal = (14f * unit).dp, vertical = (10f * unit).dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = headline,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontWeight = weight,
                                    fontSize = headlineSize,
                                    lineHeight = headlineLineHeight,
                                    color = template.headlineColor,
                                    textAlign = if (headlineAlign == HeadlineAlign.CENTER) TextAlign.Start else textAlign,
                                    shadow = textShadow
                                ),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (sourceLabel.isNotBlank()) {
                                Spacer(modifier = Modifier.height((6f * unit).dp))
                                Text(
                                    text = sourceLabel,
                                    fontFamily = HindSiliguriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = sourceSize,
                                    color = template.sourceColor
                                )
                            }
                        }
                    }
                    if (showDateBar) {
                        FooterDateBar(template, dateText, "", dateSize, unit)
                    }
                }
            }

            FrameLayoutStyle.ARCH_CUTOUT -> {
                val archShape = RoundedCornerShape(topStartPercent = 50, topEndPercent = 50)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(template.panelColor)
                        .drawBehind {
                            if (showPattern) drawFramePattern(template.pattern, template.accentColor.copy(alpha = 0.09f), unit)
                        }
                        .padding(horizontal = (18f * unit).dp, vertical = (10f * unit).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (showBrand || showSourceBadge) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = (6f * unit).dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (showBrand) brandName else "",
                                fontFamily = NotoSerifBengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = brandSize,
                                color = template.brandTextColor
                            )
                            if (showSourceBadge) {
                                BadgeChip(sourceLabel, template, badgeSize, unit)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .weight(0.57f)
                            .clip(archShape)
                            .border((2f * unit).coerceAtLeast(1f).dp, template.accentColor, archShape)
                    ) {
                        CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.40f)
                            .padding(top = (8f * unit).dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width((44f * unit).dp)
                                .height((2f * unit).coerceAtLeast(0.8f).dp)
                                .background(template.accentColor)
                        )
                        Spacer(modifier = Modifier.height((6f * unit).dp))
                        Text(
                            text = headline,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = weight,
                                fontSize = (headlineSize.value * 0.9f).sp,
                                lineHeight = (headlineLineHeight.value * 0.92f).sp,
                                color = template.headlineColor,
                                textAlign = textAlign,
                                shadow = textShadow
                            ),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (showDateBar) {
                            Spacer(modifier = Modifier.height((4f * unit).dp))
                            Text(
                                text = "$sourceLabel  •  $dateText",
                                fontFamily = HindSiliguriFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = dateSize,
                                color = template.sourceColor
                            )
                        }
                    }
                }
            }

            FrameLayoutStyle.BREAKING_BAR -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(0.60f)) {
                        CardPhotoBox(photoSource, photoZoom, photoPanX, photoPanY, photoRotation, photoFlipH, photoFilter, enablePhotoPan, onPhotoPan)
                        TopOverlayChrome(template, brandName, sourceLabel, showBrand, false, brandSize, badgeSize, unit)

                        if (showSourceBadge) {
                            Surface(
                                color = template.accentColor,
                                shape = RoundedCornerShape(topEnd = (10f * unit).dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(end = (24f * unit).dp)
                            ) {
                                Text(
                                    text = "● $sourceLabel",
                                    fontFamily = HindSiliguriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = badgeSize,
                                    color = template.badgeTextColor,
                                    modifier = Modifier.padding(
                                        horizontal = (12f * unit).dp,
                                        vertical = (4f * unit).dp
                                    )
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().height((4f * unit).coerceAtLeast(1.4f).dp).background(template.accentColor))
                    HeadlinePanel(
                        template = template,
                        headline = headline,
                        sourceLabel = "",
                        showPattern = showPattern,
                        fontFamily = fontFamily,
                        fontWeight = weight,
                        textAlign = textAlign,
                        textShadow = textShadow,
                        headlineSize = headlineSize,
                        headlineLineHeight = headlineLineHeight,
                        sourceSize = sourceSize,
                        unit = unit,
                        modifier = Modifier.fillMaxWidth().weight(0.40f)
                    )
                    if (showDateBar) {
                        FooterDateBar(template, dateText, sourceLabel, dateSize, unit)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardPhotoBox(
    source: PhotoSource,
    zoom: Float,
    panX: Float,
    panY: Float,
    rotation: Int,
    flipH: Boolean,
    filter: PhotocardQuickFilter,
    enablePan: Boolean,
    onPan: ((Float, Float) -> Unit)?
) {
    val dragMod = if (enablePan && onPan != null) {
        Modifier.pointerInput(source) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                val w = size.width.coerceAtLeast(1).toFloat()
                val h = size.height.coerceAtLeast(1).toFloat()
                onPan(dragAmount.x / w, dragAmount.y / h)
            }
        }
    } else {
        Modifier
    }

    Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(0.dp)).then(dragMod)) {
        PhotoSourceImage(
            source = source,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = filter.toColorFilter(),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom * if (flipH) -1f else 1f
                    scaleY = zoom
                    rotationZ = rotation.toFloat()
                    translationX = panX * size.width * 0.45f
                    translationY = panY * size.height * 0.45f
                }
        )
    }
}

@Composable
private fun TopOverlayChrome(
    template: PhotocardFrameTemplate,
    brandName: String,
    sourceLabel: String,
    showBrand: Boolean,
    showSourceBadge: Boolean,
    brandSize: TextUnit,
    badgeSize: TextUnit,
    unit: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)))
            .padding(horizontal = (12f * unit).dp, vertical = (9f * unit).dp)
    ) {
        if (showBrand && brandName.isNotBlank()) {
            Text(
                text = brandName,
                fontFamily = HindSiliguriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = brandSize,
                color = template.brandTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
        if (showSourceBadge && sourceLabel.isNotBlank()) {
            BadgeChip(
                text = sourceLabel,
                template = template,
                badgeSize = badgeSize,
                unit = unit,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
private fun BadgeChip(
    text: String,
    template: PhotocardFrameTemplate,
    badgeSize: TextUnit,
    unit: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(template.badgeBgColor, RoundedCornerShape((3f * unit).dp))
            .padding(end = (6f * unit).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width((2.5f * unit).coerceAtLeast(1f).dp)
                .height((16f * unit).dp)
                .background(template.accentColor)
        )
        Spacer(modifier = Modifier.width((5f * unit).dp))
        Text(
            text = text,
            fontFamily = HindSiliguriFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = badgeSize,
            color = template.badgeTextColor,
            maxLines = 1
        )
    }
}

@Composable
private fun HeadlinePanel(
    template: PhotocardFrameTemplate,
    headline: String,
    sourceLabel: String,
    showPattern: Boolean,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    textAlign: TextAlign,
    textShadow: Shadow?,
    headlineSize: TextUnit,
    headlineLineHeight: TextUnit,
    sourceSize: TextUnit,
    unit: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Brush.verticalGradient(listOf(template.panelSecondaryColor, template.panelColor)))
            .drawBehind {
                if (showPattern) {
                    drawFramePattern(template.pattern, template.headlineColor.copy(alpha = 0.08f), unit)
                }
            }
            .padding(horizontal = (14f * unit).dp, vertical = (8f * unit).dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((5f * unit).dp)
        ) {
            Text(
                text = headline,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = fontWeight,
                    fontSize = headlineSize,
                    lineHeight = headlineLineHeight,
                    color = template.headlineColor,
                    textAlign = textAlign,
                    shadow = textShadow
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            if (sourceLabel.isNotBlank()) {
                Text(
                    text = sourceLabel,
                    fontFamily = HindSiliguriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = sourceSize,
                    color = template.sourceColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FooterDateBar(
    template: PhotocardFrameTemplate,
    dateText: String,
    sourceLabel: String,
    fontSize: TextUnit,
    unit: Float,
    fullWidthRounded: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = template.footerBgColor,
                shape = if (fullWidthRounded) RoundedCornerShape((6f * unit).dp) else RoundedCornerShape(0.dp)
            )
            .padding(horizontal = (10f * unit).dp, vertical = (4.5f * unit).dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dateText,
            fontFamily = HindSiliguriFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            color = template.footerTextColor,
            maxLines = 1
        )
        if (sourceLabel.isNotBlank()) {
            Text(
                text = sourceLabel,
                fontFamily = HindSiliguriFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = fontSize,
                color = template.sourceColor,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawFramePattern(
    pattern: FramePatternType,
    color: Color,
    unit: Float
) {
    when (pattern) {
        FramePatternType.HALFTONE_DOTS -> {
            val step = (14f * unit).coerceAtLeast(5f)
            val radius = (1.6f * unit).coerceAtLeast(0.6f)
            var y = step / 2f
            while (y < size.height) {
                var x = step / 2f
                while (x < size.width) {
                    drawCircle(color = color, radius = radius, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
        FramePatternType.DIAGONAL_STRIPES -> {
            val step = (20f * unit).coerceAtLeast(7f)
            val stroke = (2.2f * unit).coerceAtLeast(0.8f)
            var x = -size.height
            while (x < size.width + size.height) {
                drawLine(color, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = stroke)
                x += step
            }
        }
        FramePatternType.GRID_LINES -> {
            val step = (22f * unit).coerceAtLeast(8f)
            val stroke = (0.8f * unit).coerceAtLeast(0.4f)
            var x = step
            while (x < size.width) {
                drawLine(color, Offset(x, 0f), Offset(x, size.height), strokeWidth = stroke)
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke)
                y += step
            }
        }
        FramePatternType.DIAMOND_MESH -> {
            val step = (26f * unit).coerceAtLeast(9f)
            val stroke = (1f * unit).coerceAtLeast(0.5f)
            var y = 0f
            while (y < size.height + step) {
                var x = 0f
                while (x < size.width + step) {
                    val path = Path().apply {
                        moveTo(x, y - step * 0.4f)
                        lineTo(x + step * 0.4f, y)
                        lineTo(x, y + step * 0.4f)
                        lineTo(x - step * 0.4f, y)
                        close()
                    }
                    drawPath(path, color = color, style = Stroke(width = stroke))
                    x += step
                }
                y += step
            }
        }
        FramePatternType.CORNER_ARCS -> {
            val stroke = (1.4f * unit).coerceAtLeast(0.6f)
            listOf(0.28f, 0.44f, 0.60f).forEach { frac ->
                val d = size.height * frac * 2f
                drawArc(color, 270f, 90f, false, Offset(-d / 2f, size.height - d / 2f), Size(d, d), style = Stroke(width = stroke))
                drawArc(color, 180f, 90f, false, Offset(size.width - d / 2f, size.height - d / 2f), Size(d, d), style = Stroke(width = stroke))
            }
        }
        FramePatternType.CLEAN -> Unit
    }
}
