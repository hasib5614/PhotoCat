package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class PhotoCatRepository(
    private val dao: PhotoCatDao,
    private val onlineCatService: OnlineCatService = OnlineCatService()
) {
    val curatedPhotos: List<CatPhoto> = CuratedCatCatalog.defaultPhotos

    val favorites: Flow<List<CatPhoto>> = dao.observeFavorites().map { entities ->
        entities.map { entity ->
            CatPhoto(
                id = entity.photoId,
                title = entity.title,
                subtitle = entity.subtitle,
                source = PhotoSource.fromStorageRef(entity.imageRef),
                category = runCatching { CatCategory.valueOf(entity.categoryName) }
                    .getOrDefault(CatCategory.PORTRAIT),
                aspectRatio = entity.aspectRatio,
                tags = entity.tagsCsv.split(",").filter { it.isNotBlank() }
            )
        }
    }

    val favoriteIds: Flow<Set<String>> = dao.observeFavorites().map { list ->
        list.map { it.photoId }.toSet()
    }

    val creations: Flow<List<SavedCreationEntity>> = dao.observeCreations()

    val customFrames: Flow<List<CustomFrameEntity>> = dao.observeCustomFrames()

    suspend fun toggleFavorite(photo: CatPhoto, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            dao.deleteFavorite(photo.id)
        } else {
            dao.insertFavorite(
                FavoritePhotoEntity(
                    photoId = photo.id,
                    title = photo.title,
                    subtitle = photo.subtitle,
                    imageRef = photo.source.toStorageRef(),
                    categoryName = photo.category.name,
                    aspectRatio = photo.aspectRatio,
                    tagsCsv = photo.tags.joinToString(",")
                )
            )
        }
    }

    suspend fun recordCreation(
        title: String,
        filePath: String,
        filterName: String,
        cropLabel: String,
        frameName: String,
        aspectRatio: Float
    ): Long {
        return dao.insertCreation(
            SavedCreationEntity(
                title = title,
                filePath = filePath,
                filterName = filterName,
                cropLabel = cropLabel,
                frameName = frameName,
                aspectRatio = aspectRatio
            )
        )
    }

    suspend fun deleteCreation(entity: SavedCreationEntity) {
        dao.deleteCreation(entity.id)
        runCatching { File(entity.filePath).delete() }
    }

    suspend fun importCustomFrame(
        context: Context,
        uri: Uri,
        frameName: String
    ): Result<CustomFrameEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val framesDir = File(context.filesDir, "custom_frames").apply { mkdirs() }
            val mime = context.contentResolver.getType(uri).orEmpty()
            val ext = when {
                mime.contains("png", ignoreCase = true) -> "png"
                mime.contains("webp", ignoreCase = true) -> "webp"
                else -> "jpg"
            }
            val outFile = File(framesDir, "frame_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: error("Could not read selected frame file")

            val entity = CustomFrameEntity(
                name = frameName.ifBlank { "আমার ফ্রেম" },
                filePath = outFile.absolutePath
            )
            val id = dao.insertCustomFrame(entity)
            entity.copy(id = id)
        }
    }

    suspend fun deleteCustomFrame(entity: CustomFrameEntity) = withContext(Dispatchers.IO) {
        dao.deleteCustomFrame(entity.id)
        runCatching { File(entity.filePath).delete() }
    }

    suspend fun fetchFreshOnlineCats(limit: Int = 8): Result<List<CatPhoto>> {
        return onlineCatService.fetchFreshCats(limit)
    }
}
