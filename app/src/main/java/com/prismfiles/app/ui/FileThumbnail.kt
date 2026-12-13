package com.prismfiles.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prismfiles.app.backend.ThumbnailLoader
import java.io.File

@Composable
fun FileThumbnail(
    file: File,
    isDir: Boolean,
    fallbackIcon: ImageVector,
    fallbackTint: Color,
    size: Dp = 36.dp
) {
    val ext = file.extension.lowercase()
    val isImage = !isDir && ext in listOf("jpg", "jpeg", "png", "webp", "bmp")
    val previewEnabled = ThumbnailLoader.isEnabled

    var thumb by remember(file.absolutePath, previewEnabled) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(file.absolutePath, previewEnabled) {
        thumb = if (isImage && previewEnabled) {
            ThumbnailLoader.loadThumbnail(file)
        } else {
            null
        }
    }

    if (thumb != null && previewEnabled) {
        Image(
            bitmap = thumb!!,
            contentDescription = file.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, PrismTheme.NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        )
    } else {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = null,
            tint = fallbackTint,
            modifier = Modifier.size(size)
        )
    }
}
