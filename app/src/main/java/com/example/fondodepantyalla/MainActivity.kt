package com.example.fondodepantyalla

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import com.example.fondodepantyalla.ui.theme.FondoDePantyallaTheme
import kotlinx.coroutines.launch

val LocalWallpapers = staticCompositionLocalOf<List<Wallpaper>> {
    emptyList()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        SingletonImageLoader.setSafe { context ->
            ImageLoader.Builder(context)
                .components {
                    if (Build.VERSION.SDK_INT >= 28) {
                        add(AnimatedImageDecoder.Factory())
                    } else {
                        add(GifDecoder.Factory())
                    }
                }
                .build()
        }

        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val wallpaperHelper = remember { WallpaperManagerHelper(context) }
            val allWallpapers = remember { 
                mutableStateListOf<Wallpaper>().apply { 
                    // Añadimos las imágenes de la carpeta drawable (renombradas para cumplir reglas de Android)
                    val localImages = listOf(
                        Wallpaper("user_fondo1", getDrawableUri(context, "fondo1"), "Fondo Personalizado 1"),
                        Wallpaper("user_fondo2", getDrawableUri(context, "fondo2"), "Fondo Personalizado 2"),
                        Wallpaper("user_miku", getDrawableUri(context, "hatsune_miku_in_system_error_bloom_live_wallpaper"), "Hatsune Miku - System Error"),
                        Wallpaper("user_mexico", getDrawableUri(context, "img_mexico"), "Cinco de Mayo - Arte Mexicano"),
                        Wallpaper("user_anime", getDrawableUri(context, "img_anime"), "Vibras Anime - Ojos de Estrella"),
                        Wallpaper("user_house", getDrawableUri(context, "img_house"), "Casa Moderna - Estilo Acuarela"),
                        Wallpaper("user_abstract", getDrawableUri(context, "img_abstract"), "Abstracción Geométrica Azul")
                    )
                    addAll(localImages)
                    addAll(sampleWallpapers) 
                } 
            }
            
            FondoDePantyallaTheme {
                val backStack = rememberNavBackStack(Screen.Gallery)
                
                val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                    if (uri != null) {
                        try {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        val newWallpaper = Wallpaper(
                            id = uri.toString(),
                            url = uri.toString(),
                            title = "Imagen Personal",
                            isLocal = true
                        )
                        if (allWallpapers.none { it.id == newWallpaper.id }) {
                            allWallpapers.add(0, newWallpaper)
                        }
                    }
                }

                val provider: (NavKey) -> NavEntry<NavKey> = entryProvider {
                    entry<Screen.Gallery> {
                        CompositionLocalProvider(LocalWallpapers provides allWallpapers) {
                            GalleryScreen(
                                onWallpaperClick = { id -> backStack.add(Screen.Preview(id)) },
                                onAddClick = {
                                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                onLiveWallpaperClick = {
                                    wallpaperHelper.openLiveWallpaperPicker()
                                }
                            )
                        }
                    }
                    entry<Screen.Preview> { key ->
                        CompositionLocalProvider(LocalWallpapers provides allWallpapers) {
                            PreviewScreen(
                                wallpaperId = key.wallpaperId,
                                onBack = { backStack.removeLastOrNull() }
                            )
                        }
                    }
                }
                
                val entries = rememberDecoratedNavEntries(
                    backStack = backStack,
                    entryProvider = provider
                )

                NavDisplay(
                    entries = entries,
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    private fun getDrawableUri(context: Context, name: String): String {
        val resId = context.resources.getIdentifier(name, "drawable", context.packageName)
        return "android.resource://${context.packageName}/$resId"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    onWallpaperClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onLiveWallpaperClick: () -> Unit
) {
    val wallpapers = LocalWallpapers.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Fondo de Pantalla",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onLiveWallpaperClick) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = "Set Live Wallpaper",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Personal Wallpaper")
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 12.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                end = 12.dp,
                bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 12.dp + 72.dp
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            items(wallpapers) { wallpaper ->
                WallpaperItem(wallpaper = wallpaper, onClick = { onWallpaperClick(wallpaper.id) })
            }
        }
    }
}

@Composable
fun WallpaperItem(wallpaper: Wallpaper, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .aspectRatio(0.7f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        AsyncImage(
            model = wallpaper.url,
            contentDescription = wallpaper.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(wallpaperId: String, onBack: () -> Unit) {
    val wallpapers = LocalWallpapers.current
    val wallpaper = wallpapers.find { it.id == wallpaperId } ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val wallpaperHelper = remember { WallpaperManagerHelper(context) }
    
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = wallpaper.url,
            contentDescription = wallpaper.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Top Overlay controls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.statusBars.asPaddingValues())
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(16.dp)
                    .clip(RoundedCornerShape(50))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        }

        // Bottom Overlay controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = wallpaper.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(24.dp))
            ExtendedFloatingActionButton(
                onClick = { showBottomSheet = true },
                icon = { Icon(Icons.Rounded.Wallpaper, contentDescription = null) },
                text = { Text("Set Wallpaper") },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(24.dp)
            )
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, start = 24.dp, end = 24.dp)
            ) {
                Text(
                    text = "Set as...",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                
                WallpaperOption(
                    title = "Home Screen",
                    onClick = {
                        scope.launch {
                            wallpaperHelper.setWallpaper(wallpaper.url, WallpaperTarget.HOME)
                            showBottomSheet = false
                        }
                    }
                )
                WallpaperOption(
                    title = "Lock Screen",
                    onClick = {
                        scope.launch {
                            wallpaperHelper.setWallpaper(wallpaper.url, WallpaperTarget.LOCK)
                            showBottomSheet = false
                        }
                    }
                )
                WallpaperOption(
                    title = "Both Screens",
                    onClick = {
                        scope.launch {
                            wallpaperHelper.setWallpaper(wallpaper.url, WallpaperTarget.BOTH)
                            showBottomSheet = false
                        }
                    }
                )

                val isGif = remember(wallpaper.url) {
                    wallpaper.url.endsWith(".gif") || 
                    wallpaper.id == "user_miku" || 
                    context.contentResolver.getType(Uri.parse(wallpaper.url)) == "image/gif"
                }

                if (isGif) {
                    Text(
                        text = "Special Options",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                    WallpaperOption(
                        title = "Set as Live GIF",
                        onClick = {
                            GifLiveWallpaperService.setGifUri(context, wallpaper.url)
                            wallpaperHelper.openLiveWallpaperPicker(GifLiveWallpaperService::class.java)
                            showBottomSheet = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WallpaperOption(title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Rounded.Wallpaper,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
