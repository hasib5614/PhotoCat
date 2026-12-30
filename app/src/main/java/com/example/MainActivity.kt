package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppStrings
import com.example.data.LocalAppLanguage
import com.example.data.LocalAppStrings
import com.example.data.PhotocardExporter
import com.example.data.stringsFor
import com.example.ui.AppDestination
import com.example.ui.PhotoCatViewModel
import com.example.ui.UiEvent
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.screens.AdminSupportScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.PhotoViewerOverlay
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.PhotoCatTheme
import kotlinx.coroutines.flow.collectLatest
import java.io.File

private data class NavItem(
    val destination: AppDestination,
    val labelSelector: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val photoCatNavItems = listOf(
    NavItem(
        destination = AppDestination.GALLERY,
        labelSelector = { it.navFrames },
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        tag = "nav_frames"
    ),
    NavItem(
        destination = AppDestination.STUDIO,
        labelSelector = { it.navStudio },
        selectedIcon = Icons.Rounded.AutoFixHigh,
        unselectedIcon = Icons.Outlined.AutoFixHigh,
        tag = "nav_studio"
    ),
    NavItem(
        destination = AppDestination.SAVED,
        labelSelector = { it.navSaved },
        selectedIcon = Icons.Rounded.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        tag = "nav_saved"
    ),
    NavItem(
        destination = AppDestination.ADMIN,
        labelSelector = { it.navAdmin },
        selectedIcon = Icons.Rounded.SupportAgent,
        unselectedIcon = Icons.Outlined.SupportAgent,
        tag = "nav_admin"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) Ads.start(this)
        enableEdgeToEdge()
        setContent {
            var splash by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(true) }
            if (splash) {
                Splash { splash = false; Ads.showOpening(this@MainActivity) }
            } else {
            PhotoCatTheme {
                PhotoCatApp()
            }
            }
        }
    }
}

@Composable
private fun PhotoCatApp(
    viewModel: PhotoCatViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val strings = remember(appLanguage) { stringsFor(appLanguage) }
    val layoutDirection = if (appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val activeDestination by viewModel.activeDestination.collectAsStateWithLifecycle()
    val savedSection by viewModel.savedSection.collectAsStateWithLifecycle()
    val galleryState by viewModel.galleryState.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val favoriteFrames by viewModel.favoriteFrames.collectAsStateWithLifecycle()
    val customFrames by viewModel.customFrames.collectAsStateWithLifecycle()
    val creations by viewModel.creations.collectAsStateWithLifecycle()
    val viewerPhoto by viewModel.viewerPhoto.collectAsStateWithLifecycle()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onPhotoPicked(uri)
        }
    }

    val customFramePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onCustomFrameUploaded(context, uri, openInStudio = true)
        }
    }

    val openPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val openCustomFramePicker = {
        customFramePickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                is UiEvent.LaunchShare -> runCatching { context.startActivity(event.intent) }
            }
        }
    }

    BackHandler(enabled = viewerPhoto == null && activeDestination != AppDestination.GALLERY) {
        viewModel.navigateTo(AppDestination.GALLERY)
    }

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 700.dp

            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!isExpanded) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 2.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                photoCatNavItems.forEach { item ->
                                    val selected = activeDestination == item.destination
                                    val label = item.labelSelector(strings)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(item.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(item.tag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isExpanded) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                photoCatNavItems.forEach { item ->
                                    val selected = activeDestination == item.destination
                                    val label = item.labelSelector(strings)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(item.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(item.tag)
                                    )
                                }
                            }
                        }

                        Crossfade(
                            targetState = activeDestination,
                            label = "destination_crossfade",
                            modifier = Modifier.fillMaxSize()
                        ) { destination ->
                            when (destination) {
                                AppDestination.GALLERY -> GalleryScreen(
                                    uiState = galleryState,
                                    customFrames = customFrames,
                                    favoriteIds = favoriteIds,
                                    isWideScreen = isExpanded,
                                    onCategorySelected = viewModel::selectCategory,
                                    onSearchChanged = viewModel::updateSearchQuery,
                                    onClearFilters = viewModel::clearFilters,
                                    onFrameClick = viewModel::openFrameInStudio,
                                    onCustomFrameClick = viewModel::useCustomFrameInStudio,
                                    onDeleteCustomFrame = viewModel::deleteCustomFrame,
                                    onToggleFavorite = viewModel::toggleFavoriteFrame,
                                    onChangePhotoClick = openPhotoPicker,
                                    onUploadFrameClick = openCustomFramePicker,
                                    onOpenLanguagePicker = { showLanguageDialog = true },
                                    onSupportClick = { viewModel.navigateTo(AppDestination.ADMIN) }
                                )

                                AppDestination.STUDIO -> StudioScreen(
                                    state = studioState,
                                    customFrames = customFrames,
                                    onPickPhoto = openPhotoPicker,
                                    onUploadCustomFrame = openCustomFramePicker,
                                    onSelectCustomFrame = viewModel::useCustomFrameInStudio,
                                    onDeleteCustomFrame = viewModel::deleteCustomFrame,
                                    onResetDefaultPhoto = viewModel::resetToDefaultPhoto,
                                    onSelectTab = viewModel::selectStudioTab,
                                    onSelectTemplate = viewModel::selectTemplate,
                                    onHeadlineChanged = viewModel::updateHeadline,
                                    onBrandChanged = viewModel::updateBrandName,
                                    onSourceChanged = viewModel::updateSourceLabel,
                                    onDateChanged = viewModel::updateDateText,
                                    onRatioChanged = viewModel::setRatio,
                                    onFontChanged = viewModel::setFontOption,
                                    onHeadlineScaleChanged = viewModel::setHeadlineScale,
                                    onToggleBold = viewModel::toggleHeadlineBold,
                                    onAlignChanged = viewModel::setHeadlineAlign,
                                    onToggleShadow = viewModel::toggleTextShadow,
                                    onHeadlineColorChanged = viewModel::setCustomHeadlineColor,
                                    onPanelColorChanged = viewModel::setCustomPanelColor,
                                    onAccentColorChanged = viewModel::setCustomAccentColor,
                                    onResetColors = viewModel::resetCustomColors,
                                    onCustomFrameOpacityChanged = viewModel::setCustomFrameOpacity,
                                    onToggleTextOnCustomFrame = viewModel::toggleShowTextOnCustomFrame,
                                    onPhotoZoomChanged = viewModel::setPhotoZoom,
                                    onPhotoPanChanged = viewModel::updatePhotoPan,
                                    onRotatePhoto = viewModel::rotatePhoto90,
                                    onFlipPhoto = viewModel::togglePhotoFlipH,
                                    onSelectFilter = viewModel::setPhotoFilter,
                                    onToggleShowBrand = viewModel::toggleShowBrand,
                                    onToggleShowSource = viewModel::toggleShowSourceBadge,
                                    onToggleShowDate = viewModel::toggleShowDateBar,
                                    onToggleShowPattern = viewModel::toggleShowPattern,
                                    onResetStudio = viewModel::resetStudio,
                                    onSaveBitmap = { bmp ->
                                        viewModel.saveCapturedBitmap(context, bmp)
                                        (context as? android.app.Activity)?.let(Ads::afterTask)
                                    },
                                    onShareBitmap = { bmp -> viewModel.shareCapturedBitmap(context, bmp) }
                                )

                                AppDestination.SAVED -> SavedScreen(
                                    activeSection = savedSection,
                                    favoriteFrames = favoriteFrames,
                                    previewPhoto = galleryState.previewPhoto,
                                    creations = creations,
                                    isWideScreen = isExpanded,
                                    onSelectSection = viewModel::selectSavedSection,
                                    onFrameClick = viewModel::openFrameInStudio,
                                    onToggleFavoriteFrame = viewModel::toggleFavoriteFrame,
                                    onCreationClick = viewModel::openCreationViewer,
                                    onShareCreation = { viewModel.shareCreation(context, it) },
                                    onDeleteCreation = viewModel::deleteCreation,
                                    onExploreFrames = { viewModel.navigateTo(AppDestination.GALLERY) },
                                    onOpenStudio = { viewModel.navigateTo(AppDestination.STUDIO) }
                                )

                                AppDestination.ADMIN -> AdminSupportScreen(
                                    onOpenLanguagePicker = { showLanguageDialog = true },
                                    onShowMessage = viewModel::showMessage
                                )
                            }
                        }
                    }
                }

                PhotoViewerOverlay(
                    photo = viewerPhoto,
                    isFavorite = false,
                    onDismiss = viewModel::closePhotoViewer,
                    onToggleFavorite = {},
                    onEditInStudio = {
                        viewModel.closePhotoViewer()
                        viewModel.navigateTo(AppDestination.STUDIO)
                    },
                    onSaveToGallery = {},
                    onShare = { photo ->
                        val src = photo.source
                        if (src is com.example.data.PhotoSource.LocalFileSource) {
                            val file = File(src.path)
                            if (file.exists()) {
                                runCatching {
                                    context.startActivity(PhotocardExporter.buildShareIntent(context, file))
                                }
                            }
                        }
                    }
                )

                if (showLanguageDialog) {
                    LanguagePickerDialog(
                        currentLanguage = appLanguage,
                        onSelectLanguage = viewModel::setLanguage,
                        onDismiss = { showLanguageDialog = false }
                    )
                }
            }
        }
    }
}
