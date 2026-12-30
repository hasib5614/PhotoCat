package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R

enum class FrameCategory(val label: String) {
    ALL("সব (২৫)"),
    NEWS("নিউজ"),
    ISLAMIC("ইসলামিক"),
    MINIMAL("মিনিমাল"),
    CREATIVE("ক্রিয়েটিভ")
}

enum class FrameLayoutStyle {
    SPLIT_BOTTOM,      // Classic newspaper split: photo top, bold headline panel bottom
    TOP_HEADLINE,      // Headline panel top, photo bottom
    OVERLAY_GRADIENT,  // Full bleed photo with deep bottom gradient & crisp text
    FLOATING_CARD,     // Rounded floating headline box overlapping photo boundary
    INSET_BORDER,      // Outer frame border wrapping inset photo + headline panel
    DOUBLE_FRAME,      // Elegant double-line inner border around full card
    DIAGONAL_CUT,      // Dynamic slanted accent divider separating photo and panel
    SIDE_STRIPE,       // Vertical bold accent stripe along headline panel
    ARCH_CUTOUT,       // Editorial arched photo window inside poster frame
    BREAKING_BAR       // Urgent broadcast ribbon banner intersecting photo
}

enum class FramePatternType {
    HALFTONE_DOTS,
    DIAGONAL_STRIPES,
    DIAMOND_MESH,
    GRID_LINES,
    CORNER_ARCS,
    CLEAN
}

enum class FrameFontStyle {
    BOLD_SANS,     // Hind Siliguri bold broadcast news look
    CLASSIC_SERIF  // Noto Serif Bengali editorial literary look
}

enum class PhotocardRatio(val label: String, val ratio: Float) {
    SQUARE("1:1", 1f),
    PORTRAIT("4:5", 4f / 5f)
}

data class PhotocardFrameTemplate(
    val id: String,
    val number: Int,
    val name: String,
    val englishTag: String,
    val category: FrameCategory,
    val layout: FrameLayoutStyle,
    val pattern: FramePatternType,
    val fontStyle: FrameFontStyle,
    val panelColor: Color,
    val panelSecondaryColor: Color,
    val accentColor: Color,
    val headlineColor: Color,
    val sourceColor: Color,
    val footerBgColor: Color,
    val footerTextColor: Color,
    val badgeBgColor: Color,
    val badgeTextColor: Color,
    val brandTextColor: Color,
    val isFeatured: Boolean = false
)

object PhotocardCatalog {

    val defaultPhoto = PhotoSource.DrawableResSource(R.drawable.img_user_photocard_sample)
    const val DEFAULT_HEADLINE = "হারামে অশ্রু না ফেলে, হালালের জন্য অপেক্ষা করা সব থেকে উত্তম !"
    const val DEFAULT_BRAND = "আপনার পত্রিকা"
    const val DEFAULT_SOURCE = "সংগৃহীত"
    const val DEFAULT_DATE = "২৬ ডিসেম্বর, ২০২৬"

    val allFrames: List<PhotocardFrameTemplate> = listOf(
        // 1. Exact signature match to the uploaded reference photocard
        PhotocardFrameTemplate(
            id = "frame_01_classic_crimson",
            number = 1,
            name = "আপনার পত্রিকা",
            englishTag = "classic crimson dot news",
            category = FrameCategory.NEWS,
            layout = FrameLayoutStyle.SPLIT_BOTTOM,
            pattern = FramePatternType.HALFTONE_DOTS,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF560A11),
            panelSecondaryColor = Color(0xFF7D0E18),
            accentColor = Color(0xFFE51923),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFF6C231),
            footerBgColor = Color(0xFF3E060B),
            footerTextColor = Color(0xFFF8F1E9),
            badgeBgColor = Color(0xCC2D2D2D),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFFFFFFF),
            isFeatured = true
        ),
        // 2. Clean crisp editorial newspaper white
        PhotocardFrameTemplate(
            id = "frame_02_daily_light",
            number = 2,
            name = "দৈনিক আলো",
            englishTag = "editorial white minimal",
            category = FrameCategory.NEWS,
            layout = FrameLayoutStyle.SIDE_STRIPE,
            pattern = FramePatternType.CLEAN,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFFFDFBF7),
            panelSecondaryColor = Color(0xFFF1ECE2),
            accentColor = Color(0xFFC62828),
            headlineColor = Color(0xFF1A1614),
            sourceColor = Color(0xFFC62828),
            footerBgColor = Color(0xFF1F1915),
            footerTextColor = Color(0xFFF9F4EC),
            badgeBgColor = Color(0xFFC62828),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 3. Urgent Breaking News Broadcast Red
        PhotocardFrameTemplate(
            id = "frame_03_breaking_red",
            number = 3,
            name = "ব্রেকিং নিউজ",
            englishTag = "breaking broadcast red diagonal",
            category = FrameCategory.NEWS,
            layout = FrameLayoutStyle.BREAKING_BAR,
            pattern = FramePatternType.DIAGONAL_STRIPES,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF8E0B10),
            panelSecondaryColor = Color(0xFFB71C1C),
            accentColor = Color(0xFFFFCA28),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFFFD54F),
            footerBgColor = Color(0xFF121212),
            footerTextColor = Color(0xFFFFFFFF),
            badgeBgColor = Color(0xFFFFCA28),
            badgeTextColor = Color(0xFF1A1412),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 4. Emerald Islamic Heritage
        PhotocardFrameTemplate(
            id = "frame_04_emerald_minar",
            number = 4,
            name = "সবুজ মিনার",
            englishTag = "emerald islamic gold pattern",
            category = FrameCategory.ISLAMIC,
            layout = FrameLayoutStyle.SPLIT_BOTTOM,
            pattern = FramePatternType.DIAMOND_MESH,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF0A3D2E),
            panelSecondaryColor = Color(0xFF125A44),
            accentColor = Color(0xFFD9B253),
            headlineColor = Color(0xFFFAF5E8),
            sourceColor = Color(0xFFE6C56A),
            footerBgColor = Color(0xFF062A1F),
            footerTextColor = Color(0xFFE9DFC4),
            badgeBgColor = Color(0xD90A3D2E),
            badgeTextColor = Color(0xFFF3D98C),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 5. Royal Gold & Obsidian Double Frame
        PhotocardFrameTemplate(
            id = "frame_05_golden_quote",
            number = 5,
            name = "সোনালী বাণী",
            englishTag = "gold obsidian islamic double frame",
            category = FrameCategory.ISLAMIC,
            layout = FrameLayoutStyle.DOUBLE_FRAME,
            pattern = FramePatternType.CORNER_ARCS,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF141312),
            panelSecondaryColor = Color(0xFF23201C),
            accentColor = Color(0xFFD4A843),
            headlineColor = Color(0xFFFFF8E8),
            sourceColor = Color(0xFFE5BE5F),
            footerBgColor = Color(0xFF0C0B0A),
            footerTextColor = Color(0xFFD4A843),
            badgeBgColor = Color(0xFFD4A843),
            badgeTextColor = Color(0xFF141312),
            brandTextColor = Color(0xFFF8E8C1)
        ),
        // 6. Deep Ocean Full-Bleed Overlay
        PhotocardFrameTemplate(
            id = "frame_06_ocean_gradient",
            number = 6,
            name = "নীল আকাশ",
            englishTag = "ocean blue navy overlay gradient",
            category = FrameCategory.MINIMAL,
            layout = FrameLayoutStyle.OVERLAY_GRADIENT,
            pattern = FramePatternType.CLEAN,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF0A2442),
            panelSecondaryColor = Color(0xFF164878),
            accentColor = Color(0xFF42A5F5),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFF90CAF9),
            footerBgColor = Color(0xCC06172B),
            footerTextColor = Color(0xFFE3F2FD),
            badgeBgColor = Color(0xCC0A2442),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 7. Reversed Top Headline Magazine
        PhotocardFrameTemplate(
            id = "frame_07_morning_top",
            number = 7,
            name = "সকালের সংবাদ",
            englishTag = "top headline cream navy magazine",
            category = FrameCategory.NEWS,
            layout = FrameLayoutStyle.TOP_HEADLINE,
            pattern = FramePatternType.CLEAN,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFFF7F2E7),
            panelSecondaryColor = Color(0xFFEBE2D0),
            accentColor = Color(0xFF1B3A5C),
            headlineColor = Color(0xFF18222F),
            sourceColor = Color(0xFFAD3E23),
            footerBgColor = Color(0xFF1B3A5C),
            footerTextColor = Color(0xFFF7F2E7),
            badgeBgColor = Color(0xFF1B3A5C),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFF1B3A5C)
        ),
        // 8. Warm Terracotta Saffron Sunset
        PhotocardFrameTemplate(
            id = "frame_08_dawn_saffron",
            number = 8,
            name = "ভোরের আলো",
            englishTag = "warm terracotta saffron sunset",
            category = FrameCategory.CREATIVE,
            layout = FrameLayoutStyle.FLOATING_CARD,
            pattern = FramePatternType.HALFTONE_DOTS,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF9E3A1C),
            panelSecondaryColor = Color(0xFFC85A32),
            accentColor = Color(0xFFFFD180),
            headlineColor = Color(0xFFFFFBF4),
            sourceColor = Color(0xFFFFE082),
            footerBgColor = Color(0xFF6B230E),
            footerTextColor = Color(0xFFFFEBD2),
            badgeBgColor = Color(0xD96B230E),
            badgeTextColor = Color(0xFFFFE082),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 9. Timeless Noir Classic Quote
        PhotocardFrameTemplate(
            id = "frame_09_classic_noir",
            number = 9,
            name = "কালজয়ী",
            englishTag = "black noir timeless quote minimal",
            category = FrameCategory.MINIMAL,
            layout = FrameLayoutStyle.INSET_BORDER,
            pattern = FramePatternType.CLEAN,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF1B1B1D),
            panelSecondaryColor = Color(0xFF2C2C30),
            accentColor = Color(0xFFE5E5E7),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFBDBDC2),
            footerBgColor = Color(0xFF0E0E10),
            footerTextColor = Color(0xFFDADADF),
            badgeBgColor = Color(0xD9FFFFFF),
            badgeTextColor = Color(0xFF141416),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 10. Midnight Teal Mosque Geometry
        PhotocardFrameTemplate(
            id = "frame_10_madina_teal",
            number = 10,
            name = "মদিনা রাত",
            englishTag = "midnight teal islamic diamond",
            category = FrameCategory.ISLAMIC,
            layout = FrameLayoutStyle.DIAGONAL_CUT,
            pattern = FramePatternType.DIAMOND_MESH,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF0B3C49),
            panelSecondaryColor = Color(0xFF145E6E),
            accentColor = Color(0xFFE8BE68),
            headlineColor = Color(0xFFF6F9F9),
            sourceColor = Color(0xFFF0CB7B),
            footerBgColor = Color(0xFF06262E),
            footerTextColor = Color(0xFFD7E9EC),
            badgeBgColor = Color(0xD90B3C49),
            badgeTextColor = Color(0xFFF0CB7B),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 11. Sports & Fresh Cobalt Blue
        PhotocardFrameTemplate(
            id = "frame_11_fresh_cobalt",
            number = 11,
            name = "তাজা খবর",
            englishTag = "cobalt blue yellow news stripe",
            category = FrameCategory.NEWS,
            layout = FrameLayoutStyle.DIAGONAL_CUT,
            pattern = FramePatternType.DIAGONAL_STRIPES,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF0F347A),
            panelSecondaryColor = Color(0xFF1A4EB0),
            accentColor = Color(0xFFFFC400),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFFFD740),
            footerBgColor = Color(0xFF091F4A),
            footerTextColor = Color(0xFFFFEA00),
            badgeBgColor = Color(0xFFFFC400),
            badgeTextColor = Color(0xFF091F4A),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 12. Warm Parchment Literary Poetry
        PhotocardFrameTemplate(
            id = "frame_12_parchment_poetry",
            number = 12,
            name = "কাব্যকথা",
            englishTag = "cream parchment poetry serif minimal",
            category = FrameCategory.MINIMAL,
            layout = FrameLayoutStyle.DOUBLE_FRAME,
            pattern = FramePatternType.HALFTONE_DOTS,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFFF4ECDE),
            panelSecondaryColor = Color(0xFFE7DAC2),
            accentColor = Color(0xFF7B4E2D),
            headlineColor = Color(0xFF2C1E14),
            sourceColor = Color(0xFF8C5327),
            footerBgColor = Color(0xFF3E2A1B),
            footerTextColor = Color(0xFFF6EFE2),
            badgeBgColor = Color(0xFF7B4E2D),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFF2C1E14)
        ),
        // 13. Dusty Rose Editorial Floating Card
        PhotocardFrameTemplate(
            id = "frame_13_rose_evening",
            number = 13,
            name = "গোলাপী সন্ধ্যা",
            englishTag = "rose plum editorial floating",
            category = FrameCategory.CREATIVE,
            layout = FrameLayoutStyle.FLOATING_CARD,
            pattern = FramePatternType.CORNER_ARCS,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF5D2136),
            panelSecondaryColor = Color(0xFF87324F),
            accentColor = Color(0xFFF4A6B8),
            headlineColor = Color(0xFFFFF7F8),
            sourceColor = Color(0xFFFCC9D4),
            footerBgColor = Color(0xFF3D1322),
            footerTextColor = Color(0xFFF8E0E6),
            badgeBgColor = Color(0xCC5D2136),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 14. Royal Plum & Champagne
        PhotocardFrameTemplate(
            id = "frame_14_royal_plum",
            number = 14,
            name = "রাজকীয় বেগুনী",
            englishTag = "royal purple plum gold stripe",
            category = FrameCategory.CREATIVE,
            layout = FrameLayoutStyle.SPLIT_BOTTOM,
            pattern = FramePatternType.DIAGONAL_STRIPES,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF2E1445),
            panelSecondaryColor = Color(0xFF4B216E),
            accentColor = Color(0xFFE7C168),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFF3D487),
            footerBgColor = Color(0xFF1C0A2C),
            footerTextColor = Color(0xFFEADDF7),
            badgeBgColor = Color(0xFFE7C168),
            badgeTextColor = Color(0xFF1C0A2C),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 15. Forest Pine Minimalist
        PhotocardFrameTemplate(
            id = "frame_15_forest_minimal",
            number = 15,
            name = "পাহাড়ি সবুজ",
            englishTag = "forest green sage minimal",
            category = FrameCategory.MINIMAL,
            layout = FrameLayoutStyle.SIDE_STRIPE,
            pattern = FramePatternType.CLEAN,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF1C3829),
            panelSecondaryColor = Color(0xFF28503B),
            accentColor = Color(0xFF91C4A8),
            headlineColor = Color(0xFFF4F8F5),
            sourceColor = Color(0xFFAAD3BC),
            footerBgColor = Color(0xFF11241A),
            footerTextColor = Color(0xFFDCECE2),
            badgeBgColor = Color(0xD91C3829),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 16. Coral Magazine Energy
        PhotocardFrameTemplate(
            id = "frame_16_coral_mag",
            number = 16,
            name = "সূর্যাস্ত বার্তা",
            englishTag = "coral orange magazine creative",
            category = FrameCategory.CREATIVE,
            layout = FrameLayoutStyle.SIDE_STRIPE,
            pattern = FramePatternType.HALFTONE_DOTS,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFFBF3B2C),
            panelSecondaryColor = Color(0xFFDC543E),
            accentColor = Color(0xFFFFE082),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFFFECB3),
            footerBgColor = Color(0xFF8C2418),
            footerTextColor = Color(0xFFFFFFFF),
            badgeBgColor = Color(0xFFFFFFFF),
            badgeTextColor = Color(0xFF9E2B1E),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 17. Digital Bangla Tech Slate
        PhotocardFrameTemplate(
            id = "frame_17_tech_slate",
            number = 17,
            name = "ডিজিটাল বাংলা",
            englishTag = "tech slate blue grid news",
            category = FrameCategory.NEWS,
            layout = FrameLayoutStyle.SPLIT_BOTTOM,
            pattern = FramePatternType.GRID_LINES,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF17202B),
            panelSecondaryColor = Color(0xFF233245),
            accentColor = Color(0xFF38BDF8),
            headlineColor = Color(0xFFF8FAFC),
            sourceColor = Color(0xFF7DD3FC),
            footerBgColor = Color(0xFF0E141C),
            footerTextColor = Color(0xFFCBD5E1),
            badgeBgColor = Color(0xFF0284C7),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 18. Berry Magenta Entertainment
        PhotocardFrameTemplate(
            id = "frame_18_magenta_pop",
            number = 18,
            name = "বিনোদন বার্তা",
            englishTag = "berry magenta entertainment pop",
            category = FrameCategory.CREATIVE,
            layout = FrameLayoutStyle.BREAKING_BAR,
            pattern = FramePatternType.HALFTONE_DOTS,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF6B1445),
            panelSecondaryColor = Color(0xFF9C1D63),
            accentColor = Color(0xFFFFAB40),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFFFD180),
            footerBgColor = Color(0xFF420A2A),
            footerTextColor = Color(0xFFFFE5F2),
            badgeBgColor = Color(0xFFFFAB40),
            badgeTextColor = Color(0xFF330720),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 19. Heritage Antique Bronze
        PhotocardFrameTemplate(
            id = "frame_19_heritage_bronze",
            number = 19,
            name = "ঐতিহ্য",
            englishTag = "bronze espresso islamic heritage",
            category = FrameCategory.ISLAMIC,
            layout = FrameLayoutStyle.DOUBLE_FRAME,
            pattern = FramePatternType.DIAMOND_MESH,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF3A271B),
            panelSecondaryColor = Color(0xFF543928),
            accentColor = Color(0xFFD9A76A),
            headlineColor = Color(0xFFFAF2E7),
            sourceColor = Color(0xFFE7BC84),
            footerBgColor = Color(0xFF24170F),
            footerTextColor = Color(0xFFEEDCC5),
            badgeBgColor = Color(0xCC3A271B),
            badgeTextColor = Color(0xFFF3D4AA),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 20. Soft Cream & Terracotta Morning
        PhotocardFrameTemplate(
            id = "frame_20_soft_morning",
            number = 20,
            name = "শুভ সকাল",
            englishTag = "cream terracotta light minimal",
            category = FrameCategory.MINIMAL,
            layout = FrameLayoutStyle.TOP_HEADLINE,
            pattern = FramePatternType.HALFTONE_DOTS,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFFFBF3EA),
            panelSecondaryColor = Color(0xFFF1E2D1),
            accentColor = Color(0xFFC85A32),
            headlineColor = Color(0xFF291C14),
            sourceColor = Color(0xFFC85A32),
            footerBgColor = Color(0xFFC85A32),
            footerTextColor = Color(0xFFFFFFFF),
            badgeBgColor = Color(0xFFC85A32),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFC85A32)
        ),
        // 21. Navy Framed Gallery Window
        PhotocardFrameTemplate(
            id = "frame_21_gallery_inset",
            number = 21,
            name = "ইনসেট ফোকাস",
            englishTag = "navy inset white gallery news",
            category = FrameCategory.NEWS,
            layout = FrameLayoutStyle.INSET_BORDER,
            pattern = FramePatternType.GRID_LINES,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF16243D),
            panelSecondaryColor = Color(0xFF213659),
            accentColor = Color(0xFFE63946),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFF4A261),
            footerBgColor = Color(0xFF0D1626),
            footerTextColor = Color(0xFFE2E8F0),
            badgeBgColor = Color(0xFFE63946),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 22. Steel Broadcast Desk
        PhotocardFrameTemplate(
            id = "frame_22_steel_desk",
            number = 22,
            name = "রুপালী পর্দা",
            englishTag = "steel charcoal news desk",
            category = FrameCategory.NEWS,
            layout = FrameLayoutStyle.SPLIT_BOTTOM,
            pattern = FramePatternType.DIAGONAL_STRIPES,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF263238),
            panelSecondaryColor = Color(0xFF37474F),
            accentColor = Color(0xFFFF8F00),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFFFCA28),
            footerBgColor = Color(0xFF161E22),
            footerTextColor = Color(0xFFCFD8DC),
            badgeBgColor = Color(0xFFFF8F00),
            badgeTextColor = Color(0xFF1A1410),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 23. Olive Serenity Quote
        PhotocardFrameTemplate(
            id = "frame_23_olive_peace",
            number = 23,
            name = "শান্তিবাণী",
            englishTag = "olive moss islamic peaceful quote",
            category = FrameCategory.ISLAMIC,
            layout = FrameLayoutStyle.FLOATING_CARD,
            pattern = FramePatternType.CORNER_ARCS,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF394726),
            panelSecondaryColor = Color(0xFF4F6235),
            accentColor = Color(0xFFE4CC7A),
            headlineColor = Color(0xFFF9F7EE),
            sourceColor = Color(0xFFEDE0A8),
            footerBgColor = Color(0xFF232C17),
            footerTextColor = Color(0xFFE4ECDA),
            badgeBgColor = Color(0xD9394726),
            badgeTextColor = Color(0xFFF2E6B5),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 24. Modern Dark Glass Floating Card
        PhotocardFrameTemplate(
            id = "frame_24_glass_modern",
            number = 24,
            name = "আধুনিক বার্তা",
            englishTag = "modern glass dark overlay coral",
            category = FrameCategory.CREATIVE,
            layout = FrameLayoutStyle.OVERLAY_GRADIENT,
            pattern = FramePatternType.GRID_LINES,
            fontStyle = FrameFontStyle.BOLD_SANS,
            panelColor = Color(0xFF1A1618),
            panelSecondaryColor = Color(0xFF31282B),
            accentColor = Color(0xFFFF6B6B),
            headlineColor = Color(0xFFFFFFFF),
            sourceColor = Color(0xFFFF9E9E),
            footerBgColor = Color(0xCC110E0F),
            footerTextColor = Color(0xFFF5ECEE),
            badgeBgColor = Color(0xFFFF6B6B),
            badgeTextColor = Color(0xFFFFFFFF),
            brandTextColor = Color(0xFFFFFFFF)
        ),
        // 25. Arch Editorial Special Poster
        PhotocardFrameTemplate(
            id = "frame_25_arch_special",
            number = 25,
            name = "পত্রিকা স্পেশাল",
            englishTag = "arch cutout islamic editorial gold",
            category = FrameCategory.ISLAMIC,
            layout = FrameLayoutStyle.ARCH_CUTOUT,
            pattern = FramePatternType.CORNER_ARCS,
            fontStyle = FrameFontStyle.CLASSIC_SERIF,
            panelColor = Color(0xFF1E2226),
            panelSecondaryColor = Color(0xFF2C3238),
            accentColor = Color(0xFFD9B15F),
            headlineColor = Color(0xFFFCF7EB),
            sourceColor = Color(0xFFE8C87A),
            footerBgColor = Color(0xFF121518),
            footerTextColor = Color(0xFFE8CFA0),
            badgeBgColor = Color(0xFFD9B15F),
            badgeTextColor = Color(0xFF1A1713),
            brandTextColor = Color(0xFFF5E6C4)
        )
    )
}
