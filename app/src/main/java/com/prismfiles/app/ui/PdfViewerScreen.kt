package com.prismfiles.app.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(file: File, onClose: () -> Unit) {
    var pageIndex by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var currentBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var loadError by remember { mutableStateOf(false) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 4f)
        offset = if (scale > 1f) offset + offsetChange else Offset.Zero
    }

    LaunchedEffect(file, pageIndex) {
        scale = 1f
        offset = Offset.Zero
        withContext(Dispatchers.IO) {
            try {
                val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(pfd)
                pageCount = renderer.pageCount
                if (pageCount > 0 && pageIndex in 0 until pageCount) {
                    val page = renderer.openPage(pageIndex)
                    val bmp = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bmp)
                    canvas.drawColor(AndroidColor.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    currentBitmap = bmp.asImageBitmap()
                    loadError = false
                }
                renderer.close()
                pfd.close()
            } catch (e: Exception) {
                loadError = true
            }
        }
    }

    BackHandler { onClose() }
    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("> ${file.name}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrismTheme.NeonCyan, maxLines = 1)
                        Text("[ PDF_READER // SAYFA ${if (pageCount > 0) pageIndex + 1 else 0} / $pageCount ]", fontSize = 11.sp, color = PrismTheme.NeonPink)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = PrismTheme.NeonCyan)
                    }
                },
                actions = {
                    if (scale > 1f) {
                        IconButton(onClick = { scale = 1f; offset = Offset.Zero }) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Sıfırla", tint = PrismTheme.NeonPink)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        },
        bottomBar = {
            if (pageCount > 1) {
                Surface(color = PrismTheme.CardBg) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (pageIndex > 0) pageIndex-- },
                            enabled = pageIndex > 0,
                            border = PrismTheme.NeonBorder,
                            shape = PrismTheme.SmallShape
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null, tint = PrismTheme.NeonCyan)
                            Text("ÖNCEKİ", color = PrismTheme.NeonCyan, fontSize = 12.sp)
                        }
                        Text("${pageIndex + 1} / $pageCount", fontWeight = FontWeight.Bold, color = Color.White)
                        OutlinedButton(
                            onClick = { if (pageIndex < pageCount - 1) pageIndex++ },
                            enabled = pageIndex < pageCount - 1,
                            border = PrismTheme.NeonBorder,
                            shape = PrismTheme.SmallShape
                        ) {
                            Text("SONRAKİ", color = PrismTheme.NeonCyan, fontSize = 12.sp)
                            Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null, tint = PrismTheme.NeonCyan)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(PrismTheme.BgDark)
                .transformable(state = transformState),
            contentAlignment = Alignment.Center
        ) {
            when {
                loadError -> EmptyFolderView(isRestricted = true, message = "[ PDF AÇILAMADI ]", subMessage = "Dosya şifreli veya bozuk olabilir")
                currentBitmap == null -> CircularProgressIndicator(color = PrismTheme.NeonCyan)
                else -> Image(
                    bitmap = currentBitmap!!,
                    contentDescription = "PDF Sayfası",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                )
            }
        }
    }
}
