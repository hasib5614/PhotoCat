package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.theme.BalooDa2FontFamily
import com.example.ui.theme.GaladaFontFamily
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.NotoSerifBengaliFontFamily

enum class BengaliFontOption(val label: String, val previewText: String) {
    AUTO("অটো", "বাংলা"),
    HIND_SILIGURI("হিন্দ সিলিগুড়ি", "নিউজ"),
    NOTO_SERIF("নোটো সেরিফ", "কাব্য"),
    BALOO_DA_2("বালু দা", "মডার্ন"),
    NOTO_SANS("নোটো সান্স", "ক্লিন"),
    GALADA("গালাদা", "আর্ট");

    fun resolve(defaultStyle: FrameFontStyle): FontFamily = when (this) {
        AUTO -> when (defaultStyle) {
            FrameFontStyle.BOLD_SANS -> HindSiliguriFontFamily
            FrameFontStyle.CLASSIC_SERIF -> NotoSerifBengaliFontFamily
        }
        HIND_SILIGURI -> HindSiliguriFontFamily
        NOTO_SERIF -> NotoSerifBengaliFontFamily
        BALOO_DA_2 -> BalooDa2FontFamily
        NOTO_SANS -> NotoSansBengaliFontFamily
        GALADA -> GaladaFontFamily
    }
}

enum class HeadlineAlign(val label: String) {
    LEFT("বাম"),
    CENTER("মাঝে"),
    RIGHT("ডান");

    fun toTextAlign(): TextAlign = when (this) {
        LEFT -> TextAlign.Start
        CENTER -> TextAlign.Center
        RIGHT -> TextAlign.End
    }
}

object PhotocardColorPalettes {
    val textColors: List<Color> = listOf(
        Color(0xFFFFFFFF), // White
        Color(0xFFFFF8E8), // Warm Cream
        Color(0xFFF6C231), // Golden Yellow
        Color(0xFFFFAB40), // Amber
        Color(0xFF1A1614), // Deep Ink Black
        Color(0xFFE53935), // Crimson Red
        Color(0xFF4CAF50), // Green
        Color(0xFF38BDF8), // Sky Blue
        Color(0xFFFF80AB), // Soft Pink
        Color(0xFF90CAF9), // Ice Blue
        Color(0xFFAAD3BC), // Mint
        Color(0xFFE7C168)  // Champagne Gold
    )

    val panelColors: List<Color> = listOf(
        Color(0xFF560A11), // Classic Maroon
        Color(0xFF0A3D2E), // Emerald
        Color(0xFF141312), // Obsidian
        Color(0xFF0A2442), // Deep Navy
        Color(0xFF8E0B10), // Broadcast Red
        Color(0xFF2E1445), // Royal Plum
        Color(0xFF9E3A1C), // Terracotta
        Color(0xFF0B3C49), // Midnight Teal
        Color(0xFF17202B), // Slate Charcoal
        Color(0xFF5D2136), // Dusty Rose
        Color(0xFFFDFBF7), // Pure Light Cream
        Color(0xFFF4ECDE)  // Warm Parchment
    )

    val accentColors: List<Color> = listOf(
        Color(0xFFE51923), // News Red
        Color(0xFFF6C231), // Gold
        Color(0xFFD9B253), // Antique Gold
        Color(0xFF38BDF8), // Electric Cyan
        Color(0xFF25D366), // Bright Emerald
        Color(0xFFFF6B6B), // Coral
        Color(0xFFFFCA28), // Bright Amber
        Color(0xFFC85A32), // Terracotta
        Color(0xFFF4A6B8), // Blush Rose
        Color(0xFFE5E5E7), // Crisp Silver
        Color(0xFF1B3A5C), // Classic Navy
        Color(0xFFFFFFFF)  // Pure White
    )
}

enum class PhotocardQuickFilter(val label: String, val matrixValues: FloatArray) {
    NATURAL(
        "স্বাভাবিক",
        floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    WARM(
        "উষ্ণ",
        floatArrayOf(
            1.10f, 0.04f, 0f, 0f, 10f,
            0.02f, 1.03f, 0f, 0f, 4f,
            0f, 0f, 0.90f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    SOFT(
        "কোমল",
        floatArrayOf(
            0.96f, 0.06f, 0.04f, 0f, 10f,
            0.04f, 0.95f, 0.05f, 0f, 8f,
            0.02f, 0.05f, 0.92f, 0f, 12f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    NOIR(
        "সাদাকালো",
        floatArrayOf(
            0.34f, 0.56f, 0.14f, 0f, -4f,
            0.34f, 0.56f, 0.14f, 0f, -4f,
            0.34f, 0.56f, 0.14f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    VIVID(
        "উজ্জ্বল",
        floatArrayOf(
            1.18f, -0.05f, -0.03f, 0f, -2f,
            -0.05f, 1.18f, -0.03f, 0f, -2f,
            -0.03f, -0.05f, 1.18f, 0f, -2f,
            0f, 0f, 0f, 1f, 0f
        )
    );

    fun toColorFilter(): ColorFilter? = if (this == NATURAL) {
        null
    } else {
        ColorFilter.colorMatrix(ColorMatrix(matrixValues))
    }
}

enum class PhotocardStudioTab(val label: String) {
    FRAMES("ফ্রেম"),
    TEXT("লেখা"),
    PHOTO("ছবি"),
    STYLE("স্টাইল")
}

data class PhotocardEditState(
    val template: PhotocardFrameTemplate = PhotocardCatalog.allFrames.first(),
    val photoSource: PhotoSource = PhotocardCatalog.defaultPhoto,
    val headline: String = PhotocardCatalog.DEFAULT_HEADLINE,
    val brandName: String = PhotocardCatalog.DEFAULT_BRAND,
    val sourceLabel: String = PhotocardCatalog.DEFAULT_SOURCE,
    val dateText: String = PhotocardCatalog.DEFAULT_DATE,
    val ratio: PhotocardRatio = PhotocardRatio.SQUARE,
    val fontOption: BengaliFontOption = BengaliFontOption.AUTO,
    val headlineScale: Float = 1f,
    val headlineBold: Boolean = true,
    val headlineAlign: HeadlineAlign = HeadlineAlign.CENTER,
    val textShadowEnabled: Boolean = false,
    val customHeadlineColor: Color? = null,
    val customPanelColor: Color? = null,
    val customAccentColor: Color? = null,
    val customSourceColor: Color? = null,
    val customFrameOverlayPath: String? = null,
    val customFrameName: String? = null,
    val customFrameOpacity: Float = 1f,
    val showTextOnCustomFrame: Boolean = false,
    val photoZoom: Float = 1f,
    val photoPanX: Float = 0f,
    val photoPanY: Float = 0f,
    val photoRotation: Int = 0,
    val photoFlipH: Boolean = false,
    val photoFilter: PhotocardQuickFilter = PhotocardQuickFilter.NATURAL,
    val showBrand: Boolean = true,
    val showSourceBadge: Boolean = true,
    val showDateBar: Boolean = true,
    val showPattern: Boolean = true,
    val activeTab: PhotocardStudioTab = PhotocardStudioTab.FRAMES,
    val isExporting: Boolean = false
)
