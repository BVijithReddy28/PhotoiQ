package com.photoiq.ai.presentation.gallery

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.photoiq.ai.core.theme.LocalPhotoIQColors
import com.photoiq.ai.domain.model.ExifMetadata
import com.photoiq.ai.domain.model.LocalGalleryPhoto

@Composable
fun GalleryScreen(
    photos: List<LocalGalleryPhoto>,
    hasPermission: Boolean,
    isLoading: Boolean,
    selectedPhotoUri: String?,
    selectedExif: ExifMetadata?,
    onPermissionChanged: () -> Unit,
    onRefresh: () -> Unit,
    onSelectPhoto: (String) -> Unit,
    onOpenInStudio: (String) -> Unit,
    onSendToAskAi: (String) -> Unit,
    onRequestDeleteIntent: (List<Uri>) -> PendingIntent?,
    onDeletePreAndroid11: (Uri, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalPhotoIQColors.current

    val mediaPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onPermissionChanged() }

    val pickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onSelectPhoto(uri.toString())
    }

    var viewerPhotoUri by remember { mutableStateOf<String?>(null) }
    var showExifDialog by remember { mutableStateOf(false) }
    var confirmLegacyDeleteUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAlbum by remember { mutableStateOf("All") }

    val deleteSenderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            viewerPhotoUri = null
            onRefresh()
        }
    }

    LaunchedEffect(selectedPhotoUri) {
        if (selectedPhotoUri != null && photos.any { it.uriString == selectedPhotoUri }) {
            viewerPhotoUri = selectedPhotoUri
        }
    }

    val albums = remember(photos) {
        listOf("All") + photos.map { it.bucketName }.distinct().take(10)
    }
    val filtered = remember(photos, selectedAlbum) {
        if (selectedAlbum == "All") photos else photos.filter { it.bucketName == selectedAlbum }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Gallery", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                Text("${filtered.size} local photographs", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceVariant)
                ) {
                    Text("Import", color = colors.textPrimary)
                }
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh",
                    tint = colors.purple,
                    modifier = Modifier.size(24.dp).clickable(onClick = onRefresh)
                )
            }
        }

        if (!hasPermission) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = colors.purple, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Gallery Access Needed", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Grant photo read permission to browse local MediaStore images, inspect EXIF data, and open shots in Studio. Or tap Import to pick one image via Android Photo Picker.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = { permLauncher.launch(mediaPermission) },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.purple)
                    ) {
                        Text("Allow Photos")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }) {
                        Text("Open App Settings", color = colors.textSecondary)
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(albums) { alb ->
                    val active = alb == selectedAlbum
                    Text(
                        text = alb,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color.White else colors.textSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) colors.purpleDeep else colors.surface)
                            .border(0.6.dp, if (active) colors.purple else colors.border, RoundedCornerShape(50))
                            .clickable { selectedAlbum = alb }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading && photos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.purple)
                }
            } else if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("No photos found in this folder yet.", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        AsyncImage(
                            model = item.uriString,
                            contentDescription = item.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onSelectPhoto(item.uriString)
                                    viewerPhotoUri = item.uriString
                                }
                        )
                    }
                }
            }
        }
    }

    // Full-screen Photo Viewer with Pinch-to-Zoom, EXIF, Share, Studio, Ask AI & Confirmed Delete
    viewerPhotoUri?.let { uriStr ->
        var scale by remember(uriStr) { mutableFloatStateOf(1f) }
        Dialog(
            onDismissRequest = { viewerPhotoUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                AsyncImage(
                    model = uriStr,
                    contentDescription = "Full screen photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(uriStr) {
                            detectTransformGestures { _, _, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 4f)
                            }
                        }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp).clickable { viewerPhotoUri = null }
                    )
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "EXIF Metadata",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp).clickable { showExifDialog = true }
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(vertical = 12.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ViewerAction("Studio", Icons.Rounded.Tune) {
                        viewerPhotoUri = null
                        onOpenInStudio(uriStr)
                    }
                    ViewerAction("Ask AI", Icons.Rounded.AutoAwesome) {
                        viewerPhotoUri = null
                        onSendToAskAi(uriStr)
                    }
                    ViewerAction("Share", Icons.Rounded.Share) {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/*"
                            putExtra(Intent.EXTRA_STREAM, Uri.parse(uriStr))
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Photo"))
                    }
                    ViewerAction("Delete", Icons.Rounded.Delete, tint = colors.danger) {
                        val targetUri = Uri.parse(uriStr)
                        val pending = onRequestDeleteIntent(listOf(targetUri))
                        if (pending != null) {
                            deleteSenderLauncher.launch(IntentSenderRequest.Builder(pending.intentSender).build())
                        } else {
                            confirmLegacyDeleteUri = targetUri
                        }
                    }
                }
            }
        }
    }

    if (showExifDialog) {
        AlertDialog(
            onDismissRequest = { showExifDialog = false },
            containerColor = colors.surface,
            title = { Text("Photo & EXIF Details", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Camera: ${selectedExif?.cameraMakeModel ?: "Unavailable"}", color = colors.textPrimary)
                    Text("Dimensions: ${selectedExif?.dimensions ?: "Unavailable"}", color = colors.textSecondary)
                    Text("Focal / Aperture: ${selectedExif?.focalLength ?: "—"} • ${selectedExif?.aperture ?: "—"}", color = colors.textSecondary)
                    Text("Shutter / ISO: ${selectedExif?.exposureTime ?: "—"} • ${selectedExif?.iso ?: "—"}", color = colors.textSecondary)
                    Text("Date Taken: ${selectedExif?.dateTaken ?: "Unavailable"}", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showExifDialog = false }) {
                    Text("Close", color = colors.purple)
                }
            }
        )
    }

    confirmLegacyDeleteUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { confirmLegacyDeleteUri = null },
            containerColor = colors.surface,
            title = { Text("Delete Photo?", color = colors.textPrimary) },
            text = { Text("This photo will be permanently deleted from your device gallery.", color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmLegacyDeleteUri = null
                    onDeletePreAndroid11(uri) { viewerPhotoUri = null }
                }) {
                    Text("Delete", color = colors.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLegacyDeleteUri = null }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun ViewerAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}
