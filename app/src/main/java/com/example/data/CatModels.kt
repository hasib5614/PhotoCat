package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class CatCategory(val label: String) {
    ALL("All"),
    KITTENS("Kittens"),
    COZY("Cozy"),
    PLAYFUL("Playful"),
    PORTRAIT("Portrait"),
    ONLINE("Web Cats")
}

sealed interface PhotoSource {
    data class DrawableResSource(@DrawableRes val resId: Int) : PhotoSource
    data class RemoteUrlSource(val url: String) : PhotoSource
    data class LocalFileSource(val path: String) : PhotoSource
    data class ContentUriSource(val uriString: String) : PhotoSource

    fun toStorageRef(): String = when (this) {
        is DrawableResSource -> "drawable:$resId"
        is RemoteUrlSource -> "url:$url"
        is LocalFileSource -> "file:$path"
        is ContentUriSource -> "uri:$uriString"
    }

    fun toCoilModel(): Any = when (this) {
        is DrawableResSource -> resId
        is RemoteUrlSource -> url
        is LocalFileSource -> java.io.File(path)
        is ContentUriSource -> android.net.Uri.parse(uriString)
    }

    companion object {
        fun fromStorageRef(ref: String): PhotoSource {
            return when {
                ref.startsWith("drawable:") -> {
                    val id = ref.removePrefix("drawable:").toIntOrNull()
                        ?: R.drawable.img_cat_ginger_sunlight_1798426789607
                    DrawableResSource(id)
                }
                ref.startsWith("url:") -> RemoteUrlSource(ref.removePrefix("url:"))
                ref.startsWith("file:") -> LocalFileSource(ref.removePrefix("file:"))
                ref.startsWith("uri:") -> ContentUriSource(ref.removePrefix("uri:"))
                ref.startsWith("http") -> RemoteUrlSource(ref)
                else -> LocalFileSource(ref)
            }
        }
    }
}

data class CatPhoto(
    val id: String,
    val title: String,
    val subtitle: String,
    val source: PhotoSource,
    val category: CatCategory,
    val aspectRatio: Float,
    val tags: List<String>,
    val isFeatured: Boolean = false
)

enum class StudioCropPreset(val label: String, val ratio: Float?, val isCircle: Boolean = false) {
    ORIGINAL("Free", null),
    SQUARE("1:1", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    TALL_3_4("3:4", 3f / 4f),
    WIDE_16_9("16:9", 16f / 9f),
    CIRCLE("Circle", 1f, isCircle = true)
}

enum class StudioFilter(val label: String, val matrixValues: FloatArray) {
    NATURAL(
        "Natural",
        floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    WARM_SUN(
        "Warm Sun",
        floatArrayOf(
            1.12f, 0.04f, 0f, 0f, 12f,
            0.02f, 1.04f, 0f, 0f, 4f,
            0f, 0f, 0.90f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    SOFT_FILM(
        "Soft Film",
        floatArrayOf(
            0.96f, 0.08f, 0.04f, 0f, 10f,
            0.04f, 0.94f, 0.06f, 0f, 8f,
            0.02f, 0.06f, 0.88f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    NOIR(
        "Noir",
        floatArrayOf(
            0.34f, 0.56f, 0.14f, 0f, -8f,
            0.34f, 0.56f, 0.14f, 0f, -8f,
            0.34f, 0.56f, 0.14f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    GOLDEN(
        "Golden",
        floatArrayOf(
            1.18f, 0.10f, 0f, 0f, 16f,
            0.06f, 1.06f, 0.02f, 0f, 6f,
            0f, 0.04f, 0.78f, 0f, -12f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    DREAMY(
        "Dreamy",
        floatArrayOf(
            1.04f, 0.06f, 0.08f, 0f, 16f,
            0.02f, 0.98f, 0.06f, 0f, 12f,
            0.06f, 0.04f, 1.06f, 0f, 16f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    COOL_MINT(
        "Cool Mint",
        floatArrayOf(
            0.90f, 0f, 0.02f, 0f, -6f,
            0.02f, 1.04f, 0.04f, 0f, 6f,
            0.02f, 0.08f, 1.08f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    VIVID(
        "Vivid",
        floatArrayOf(
            1.22f, -0.06f, -0.04f, 0f, -4f,
            -0.06f, 1.20f, -0.04f, 0f, -4f,
            -0.04f, -0.06f, 1.22f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

enum class StudioFrameStyle(val label: String) {
    NONE("None"),
    POLAROID("Polaroid"),
    GALLERY("Cream Mat"),
    OBSIDIAN("Obsidian")
}

enum class StudioToolTab(val label: String) {
    CROP("Crop"),
    FILTERS("Filters"),
    ADJUST("Adjust"),
    FRAME("Frame")
}

data class StudioEditState(
    val sourcePhoto: CatPhoto,
    val cropPreset: StudioCropPreset = StudioCropPreset.ORIGINAL,
    val filter: StudioFilter = StudioFilter.NATURAL,
    val frameStyle: StudioFrameStyle = StudioFrameStyle.NONE,
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false,
    val zoom: Float = 1f,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val brightness: Float = 0f,   // -0.4 .. 0.4
    val contrast: Float = 1f,     // 0.6 .. 1.6
    val saturation: Float = 1f,   // 0.0 .. 2.0
    val warmth: Float = 0f,       // -0.4 .. 0.4
    val caption: String = "",
    val activeTool: StudioToolTab = StudioToolTab.CROP,
    val isExporting: Boolean = false
)

object CuratedCatCatalog {
    val defaultPhotos: List<CatPhoto> = listOf(
        CatPhoto(
            id = "curated_ginger_sunlight",
            title = "Morning Sunbeam",
            subtitle = "Ginger tabby kitten by the linen window",
            source = PhotoSource.DrawableResSource(R.drawable.img_cat_ginger_sunlight_1798426789607),
            category = CatCategory.KITTENS,
            aspectRatio = 3f / 4f,
            tags = listOf("ginger", "kitten", "sunlight", "window", "warm"),
            isFeatured = true
        ),
        CatPhoto(
            id = "curated_british_linen",
            title = "Sunday Linen Nap",
            subtitle = "British Shorthair curled in calm oatmeal sheets",
            source = PhotoSource.DrawableResSource(R.drawable.img_cat_british_shorthair_1798426792393),
            category = CatCategory.COZY,
            aspectRatio = 4f / 3f,
            tags = listOf("cozy", "sleepy", "british", "cream", "linen")
        ),
        CatPhoto(
            id = "curated_calico_garden",
            title = "Terracotta Peek",
            subtitle = "Curious calico nestled among sunlit ferns",
            source = PhotoSource.DrawableResSource(R.drawable.img_cat_calico_garden_1798426791336),
            category = CatCategory.PLAYFUL,
            aspectRatio = 1f,
            tags = listOf("calico", "playful", "plants", "green", "garden")
        ),
        CatPhoto(
            id = "curated_black_velvet",
            title = "Amber Silhouette",
            subtitle = "Velvet black portrait on matte terracotta",
            source = PhotoSource.DrawableResSource(R.drawable.img_cat_black_velvet_1798426792209),
            category = CatCategory.PORTRAIT,
            aspectRatio = 3f / 4f,
            tags = listOf("black", "portrait", "amber", "studio", "minimal")
        )
    )
}
