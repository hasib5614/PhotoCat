package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_photos")
data class FavoritePhotoEntity(
    @PrimaryKey val photoId: String,
    val title: String,
    val subtitle: String,
    val imageRef: String,
    val categoryName: String,
    val aspectRatio: Float,
    val tagsCsv: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_creations")
data class SavedCreationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val filePath: String,
    val filterName: String,
    val cropLabel: String,
    val frameName: String,
    val aspectRatio: Float,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_frames")
data class CustomFrameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface PhotoCatDao {
    @Query("SELECT * FROM favorite_photos ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<FavoritePhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoritePhotoEntity)

    @Query("DELETE FROM favorite_photos WHERE photoId = :photoId")
    suspend fun deleteFavorite(photoId: String)

    @Query("SELECT * FROM saved_creations ORDER BY createdAt DESC")
    fun observeCreations(): Flow<List<SavedCreationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreation(creation: SavedCreationEntity): Long

    @Query("DELETE FROM saved_creations WHERE id = :id")
    suspend fun deleteCreation(id: Long)

    @Query("SELECT * FROM custom_frames ORDER BY createdAt DESC")
    fun observeCustomFrames(): Flow<List<CustomFrameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomFrame(frame: CustomFrameEntity): Long

    @Query("DELETE FROM custom_frames WHERE id = :id")
    suspend fun deleteCustomFrame(id: Long)
}

@Database(
    entities = [FavoritePhotoEntity::class, SavedCreationEntity::class, CustomFrameEntity::class],
    version = 2,
    exportSchema = false
)
abstract class PhotoCatDatabase : RoomDatabase() {
    abstract fun photoCatDao(): PhotoCatDao

    companion object {
        @Volatile
        private var instance: PhotoCatDatabase? = null

        fun getInstance(context: Context): PhotoCatDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PhotoCatDatabase::class.java,
                    "photocat_local.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
