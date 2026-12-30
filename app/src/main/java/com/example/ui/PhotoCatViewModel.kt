package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.BengaliFontOption
import com.example.data.CatCategory
import com.example.data.CatPhoto
import com.example.data.CustomFrameEntity
import com.example.data.FrameCategory
import com.example.data.HeadlineAlign
import com.example.data.PhotoCatDatabase
import com.example.data.PhotoCatRepository
import com.example.data.PhotoSource
import com.example.data.PhotocardCatalog
import com.example.data.PhotocardEditState
import com.example.data.PhotocardExporter
import com.example.data.PhotocardFrameTemplate
import com.example.data.PhotocardQuickFilter
import com.example.data.PhotocardRatio
import com.example.data.PhotocardStudioTab
import com.example.data.SavedCreationEntity
import com.example.data.stringsFor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class AppDestination {
    GALLERY,
    STUDIO,
    SAVED,
    ADMIN
}

enum class SavedSectionTab(val label: String) {
    FAVORITES("পছন্দের ফ্রেম"),
    EDITS("তৈরি কার্ড")
}

sealed interface UiEvent {
    data class ShowMessage(val text: String) : UiEvent
    data class LaunchShare(val intent: Intent) : UiEvent
}

data class FramesGalleryUiState(
    val selectedCategory: FrameCategory = FrameCategory.ALL,
    val searchQuery: String = "",
    val frames: List<PhotocardFrameTemplate> = PhotocardCatalog.allFrames,
    val featuredFrame: PhotocardFrameTemplate? = PhotocardCatalog.allFrames.first(),
    val previewPhoto: PhotoSource = PhotocardCatalog.defaultPhoto
)

class PhotoCatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PhotoCatRepository(
        dao = PhotoCatDatabase.getInstance(application).photoCatDao()
    )

    private val prefs = application.getSharedPreferences("photocat_prefs", Context.MODE_PRIVATE)

    private val _appLanguage = MutableStateFlow(
        AppLanguage.fromCode(prefs.getString("app_language", AppLanguage.ENGLISH.code))
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private fun currentStrings(): AppStrings = stringsFor(_appLanguage.value)

    fun setLanguage(language: AppLanguage) {
        _appLanguage.value = language
        prefs.edit().putString("app_language", language.code).apply()
    }

    private val _activeDestination = MutableStateFlow(AppDestination.GALLERY)
    val activeDestination: StateFlow<AppDestination> = _activeDestination.asStateFlow()

    private val _savedSection = MutableStateFlow(SavedSectionTab.FAVORITES)
    val savedSection: StateFlow<SavedSectionTab> = _savedSection.asStateFlow()

    private val _selectedCategory = MutableStateFlow(FrameCategory.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedPhoto = MutableStateFlow<PhotoSource>(PhotocardCatalog.defaultPhoto)

    private val _studioState = MutableStateFlow(PhotocardEditState())
    val studioState: StateFlow<PhotocardEditState> = _studioState.asStateFlow()

    private val _viewerPhoto = MutableStateFlow<CatPhoto?>(null)
    val viewerPhoto: StateFlow<CatPhoto?> = _viewerPhoto.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val creations: StateFlow<List<SavedCreationEntity>> = repository.creations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customFrames: StateFlow<List<CustomFrameEntity>> = repository.customFrames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val galleryState: StateFlow<FramesGalleryUiState> = combine(
        _selectedCategory,
        _searchQuery,
        _selectedPhoto
    ) { category, query, photo ->
        val trimmed = query.trim().lowercase()
        val filtered = PhotocardCatalog.allFrames.filter { frame ->
            val matchesCat = category == FrameCategory.ALL || frame.category == category
            val matchesQuery = trimmed.isEmpty() ||
                frame.name.lowercase().contains(trimmed) ||
                frame.englishTag.lowercase().contains(trimmed) ||
                frame.category.label.lowercase().contains(trimmed) ||
                frame.number.toString() == trimmed
            matchesCat && matchesQuery
        }
        val featured = if (category == FrameCategory.ALL && trimmed.isEmpty()) {
            filtered.firstOrNull { it.isFeatured }
        } else {
            null
        }
        FramesGalleryUiState(
            selectedCategory = category,
            searchQuery = query,
            frames = filtered,
            featuredFrame = featured,
            previewPhoto = photo
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        FramesGalleryUiState()
    )

    val favoriteFrames: StateFlow<List<PhotocardFrameTemplate>> = combine(
        favoriteIds
    ) { (ids) ->
        PhotocardCatalog.allFrames.filter { it.id in ids }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun navigateTo(destination: AppDestination) {
        _activeDestination.value = destination
    }

    fun showMessage(text: String) {
        _events.tryEmit(UiEvent.ShowMessage(text))
    }

    fun selectSavedSection(tab: SavedSectionTab) {
        _savedSection.value = tab
    }

    fun selectCategory(category: FrameCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearFilters() {
        _selectedCategory.value = FrameCategory.ALL
        _searchQuery.value = ""
    }

    fun onPhotoPicked(uri: Uri) {
        val newSource = PhotoSource.ContentUriSource(uri.toString())
        _selectedPhoto.value = newSource
        _studioState.update {
            it.copy(
                photoSource = newSource,
                photoZoom = 1f,
                photoPanX = 0f,
                photoPanY = 0f,
                photoRotation = 0
            )
        }
        _events.tryEmit(UiEvent.ShowMessage(currentStrings().photoUpdatedAllMsg))
    }

    fun onCustomFrameUploaded(context: Context, uri: Uri, openInStudio: Boolean = true) {
        viewModelScope.launch {
            val nextNumber = customFrames.value.size + 1
            val result = repository.importCustomFrame(
                context = context,
                uri = uri,
                frameName = "Frame #$nextNumber"
            )
            result.onSuccess { entity ->
                _events.tryEmit(UiEvent.ShowMessage(currentStrings().frameUploadedMsg))
                if (openInStudio) {
                    useCustomFrameInStudio(entity)
                }
            }.onFailure {
                _events.tryEmit(UiEvent.ShowMessage(currentStrings().frameUploadFailedMsg))
            }
        }
    }

    fun useCustomFrameInStudio(entity: CustomFrameEntity) {
        _studioState.update {
            it.copy(
                customFrameOverlayPath = entity.filePath,
                customFrameName = entity.name,
                customFrameOpacity = 1f,
                photoSource = _selectedPhoto.value
            )
        }
        _activeDestination.value = AppDestination.STUDIO
    }

    fun deleteCustomFrame(entity: CustomFrameEntity) {
        viewModelScope.launch {
            repository.deleteCustomFrame(entity)
            if (_studioState.value.customFrameOverlayPath == entity.filePath) {
                _studioState.update {
                    it.copy(customFrameOverlayPath = null, customFrameName = null)
                }
            }
            _events.tryEmit(UiEvent.ShowMessage(currentStrings().frameDeletedMsg))
        }
    }

    fun resetToDefaultPhoto() {
        _selectedPhoto.value = PhotocardCatalog.defaultPhoto
        _studioState.update {
            it.copy(
                photoSource = PhotocardCatalog.defaultPhoto,
                photoZoom = 1f,
                photoPanX = 0f,
                photoPanY = 0f,
                photoRotation = 0,
                photoFlipH = false,
                photoFilter = PhotocardQuickFilter.NATURAL
            )
        }
    }

    fun openFrameInStudio(template: PhotocardFrameTemplate) {
        _studioState.update {
            it.copy(
                template = template,
                customFrameOverlayPath = null,
                customFrameName = null,
                photoSource = _selectedPhoto.value
            )
        }
        _activeDestination.value = AppDestination.STUDIO
    }

    fun toggleFavoriteFrame(template: PhotocardFrameTemplate) {
        val isFav = template.id in favoriteIds.value
        val placeholderPhoto = CatPhoto(
            id = template.id,
            title = template.name,
            subtitle = template.category.label,
            source = _selectedPhoto.value,
            category = CatCategory.PORTRAIT,
            aspectRatio = 1f,
            tags = listOf(template.englishTag)
        )
        viewModelScope.launch {
            repository.toggleFavorite(placeholderPhoto, isFav)
            _events.tryEmit(
                UiEvent.ShowMessage(
                    if (isFav) currentStrings().favoriteRemovedMsg else currentStrings().favoriteAddedMsg
                )
            )
        }
    }

    fun selectStudioTab(tab: PhotocardStudioTab) {
        _studioState.update { it.copy(activeTab = tab) }
    }

    fun selectTemplate(template: PhotocardFrameTemplate) {
        _studioState.update {
            it.copy(
                template = template,
                customFrameOverlayPath = null,
                customFrameName = null
            )
        }
    }

    fun updateHeadline(text: String) {
        _studioState.update { it.copy(headline = text) }
    }

    fun updateBrandName(text: String) {
        _studioState.update { it.copy(brandName = text) }
    }

    fun updateSourceLabel(text: String) {
        _studioState.update { it.copy(sourceLabel = text) }
    }

    fun updateDateText(text: String) {
        _studioState.update { it.copy(dateText = text) }
    }

    fun setRatio(ratio: PhotocardRatio) {
        _studioState.update { it.copy(ratio = ratio) }
    }

    fun setFontOption(font: BengaliFontOption) {
        _studioState.update { it.copy(fontOption = font) }
    }

    fun setHeadlineScale(scale: Float) {
        _studioState.update { it.copy(headlineScale = scale.coerceIn(0.75f, 1.35f)) }
    }

    fun toggleHeadlineBold(bold: Boolean) {
        _studioState.update { it.copy(headlineBold = bold) }
    }

    fun setHeadlineAlign(align: HeadlineAlign) {
        _studioState.update { it.copy(headlineAlign = align) }
    }

    fun toggleTextShadow(enabled: Boolean) {
        _studioState.update { it.copy(textShadowEnabled = enabled) }
    }

    fun setCustomHeadlineColor(color: Color?) {
        _studioState.update { it.copy(customHeadlineColor = color) }
    }

    fun setCustomPanelColor(color: Color?) {
        _studioState.update { it.copy(customPanelColor = color) }
    }

    fun setCustomAccentColor(color: Color?) {
        _studioState.update { it.copy(customAccentColor = color) }
    }

    fun setCustomSourceColor(color: Color?) {
        _studioState.update { it.copy(customSourceColor = color) }
    }

    fun resetCustomColors() {
        _studioState.update {
            it.copy(
                customHeadlineColor = null,
                customPanelColor = null,
                customAccentColor = null,
                customSourceColor = null
            )
        }
    }

    fun setCustomFrameOpacity(opacity: Float) {
        _studioState.update { it.copy(customFrameOpacity = opacity.coerceIn(0.25f, 1f)) }
    }

    fun toggleShowTextOnCustomFrame(show: Boolean) {
        _studioState.update { it.copy(showTextOnCustomFrame = show) }
    }

    fun setPhotoZoom(zoom: Float) {
        _studioState.update { it.copy(photoZoom = zoom.coerceIn(1f, 2.5f)) }
    }

    fun updatePhotoPan(dx: Float, dy: Float) {
        _studioState.update {
            it.copy(
                photoPanX = (it.photoPanX + dx).coerceIn(-0.85f, 0.85f),
                photoPanY = (it.photoPanY + dy).coerceIn(-0.85f, 0.85f)
            )
        }
    }

    fun rotatePhoto90() {
        _studioState.update { it.copy(photoRotation = (it.photoRotation + 90) % 360) }
    }

    fun togglePhotoFlipH() {
        _studioState.update { it.copy(photoFlipH = !it.photoFlipH) }
    }

    fun setPhotoFilter(filter: PhotocardQuickFilter) {
        _studioState.update { it.copy(photoFilter = filter) }
    }

    fun toggleShowBrand(show: Boolean) {
        _studioState.update { it.copy(showBrand = show) }
    }

    fun toggleShowSourceBadge(show: Boolean) {
        _studioState.update { it.copy(showSourceBadge = show) }
    }

    fun toggleShowDateBar(show: Boolean) {
        _studioState.update { it.copy(showDateBar = show) }
    }

    fun toggleShowPattern(show: Boolean) {
        _studioState.update { it.copy(showPattern = show) }
    }

    fun resetStudio() {
        val currentTemplate = _studioState.value.template
        val customPath = _studioState.value.customFrameOverlayPath
        val customName = _studioState.value.customFrameName
        _studioState.value = PhotocardEditState(
            template = currentTemplate,
            photoSource = _selectedPhoto.value,
            customFrameOverlayPath = customPath,
            customFrameName = customName,
            activeTab = _studioState.value.activeTab
        )
    }

    fun saveCapturedBitmap(context: Context, bitmap: Bitmap) {
        val current = _studioState.value
        if (current.isExporting) return
        viewModelScope.launch {
            _studioState.update { it.copy(isExporting = true) }
            val result = PhotocardExporter.saveBitmap(context, bitmap)
            _studioState.update { it.copy(isExporting = false) }
            result.onSuccess { export ->
                val title = current.headline.trim().take(48)
                    .ifBlank { current.customFrameName ?: current.template.name }
                val usedFrameName = current.customFrameName ?: current.template.name
                repository.recordCreation(
                    title = title,
                    filePath = export.internalFile.absolutePath,
                    filterName = usedFrameName,
                    cropLabel = current.ratio.label,
                    frameName = current.brandName.ifBlank { "PhotoCat" },
                    aspectRatio = export.aspectRatio
                )
                val msg = if (export.savedToDeviceGallery) {
                    currentStrings().savedGalleryMsg
                } else {
                    currentStrings().savedLocalMsg
                }
                _events.tryEmit(UiEvent.ShowMessage(msg))
            }.onFailure {
                _events.tryEmit(UiEvent.ShowMessage(currentStrings().saveFailedMsg))
            }
        }
    }

    fun shareCapturedBitmap(context: Context, bitmap: Bitmap) {
        val current = _studioState.value
        if (current.isExporting) return
        viewModelScope.launch {
            _studioState.update { it.copy(isExporting = true) }
            val result = PhotocardExporter.createShareIntent(context, bitmap)
            _studioState.update { it.copy(isExporting = false) }
            result.onSuccess { intent ->
                _events.tryEmit(UiEvent.LaunchShare(intent))
            }.onFailure {
                _events.tryEmit(UiEvent.ShowMessage(currentStrings().shareFailedMsg))
            }
        }
    }

    fun openCreationViewer(creation: SavedCreationEntity) {
        _viewerPhoto.value = CatPhoto(
            id = "creation_${creation.id}",
            title = creation.title,
            subtitle = "${creation.filterName} • ${creation.cropLabel}",
            source = PhotoSource.LocalFileSource(creation.filePath),
            category = CatCategory.PORTRAIT,
            aspectRatio = creation.aspectRatio.coerceIn(0.65f, 1.4f),
            tags = listOf("photocard", creation.filterName)
        )
    }

    fun closePhotoViewer() {
        _viewerPhoto.value = null
    }

    fun shareCreation(context: Context, creation: SavedCreationEntity) {
        val file = File(creation.filePath)
        if (file.exists()) {
            _events.tryEmit(UiEvent.LaunchShare(PhotocardExporter.buildShareIntent(context, file)))
        } else {
            _events.tryEmit(UiEvent.ShowMessage(currentStrings().fileNotFoundMsg))
        }
    }

    fun deleteCreation(creation: SavedCreationEntity) {
        viewModelScope.launch {
            repository.deleteCreation(creation)
            _events.tryEmit(UiEvent.ShowMessage(currentStrings().creationDeletedMsg))
        }
    }
}
