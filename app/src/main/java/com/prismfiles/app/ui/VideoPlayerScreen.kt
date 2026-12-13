package com.prismfiles.app.ui

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(file: File, onClose: () -> Unit) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentPos by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(1) }

    LaunchedEffect(isPlaying, videoViewRef) {
        while (isPlaying && videoViewRef != null) {
            try {
                currentPos = videoViewRef?.currentPosition ?: 0
                val d = videoViewRef?.duration ?: 1
                if (d > 0) duration = d
            } catch (_: Exception) {}
            delay(300)
        }
    }

    BackHandler {
        videoViewRef?.stopPlayback()
        onClose()
    }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text("> ${file.name}", fontWeight = FontWeight.Bold, color = PrismTheme.NeonCyan, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = { videoViewRef?.stopPlayback(); onClose() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = PrismTheme.NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg.copy(alpha = 0.85f))
            )
        },
        bottomBar = {
            Surface(color = PrismTheme.CardBg.copy(alpha = 0.9f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Slider(
                        value = currentPos.toFloat().coerceIn(0f, duration.toFloat()),
                        onValueChange = { newPos ->
                            currentPos = newPos.toInt()
                            videoViewRef?.seekTo(currentPos)
                        },
                        valueRange = 0f..duration.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = PrismTheme.NeonPink,
                            activeTrackColor = PrismTheme.NeonCyan,
                            inactiveTrackColor = PrismTheme.BgDark
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatVideoTime(currentPos), fontSize = 12.sp, color = PrismTheme.TextDim)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                val target = (currentPos - 10000).coerceAtLeast(0)
                                videoViewRef?.seekTo(target)
                                currentPos = target
                            }) { Icon(Icons.Default.Replay10, contentDescription = "Geri", tint = PrismTheme.NeonCyan) }

                            FilledIconButton(
                                onClick = {
                                    videoViewRef?.let { vv ->
                                        if (vv.isPlaying) { vv.pause(); isPlaying = false } else { vv.start(); isPlaying = true }
                                    }
                                },
                                shape = PrismTheme.CardShape,
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = PrismTheme.NeonPurple)
                            ) {
                                Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Oynat", tint = Color.White)
                            }

                            IconButton(onClick = {
                                val target = (currentPos + 10000).coerceAtMost(duration)
                                videoViewRef?.seekTo(target)
                                currentPos = target
                            }) { Icon(Icons.Default.Forward10, contentDescription = "İleri", tint = PrismTheme.NeonCyan) }
                        }
                        Text(formatVideoTime(duration), fontSize = 12.sp, color = PrismTheme.TextDim)
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.fromFile(file))
                        setOnPreparedListener { mp ->
                            duration = mp.duration.coerceAtLeast(1)
                            start()
                            isPlaying = true
                        }
                        setOnCompletionListener { isPlaying = false }
                        videoViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun formatVideoTime(ms: Int): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format("%02d:%02d", min, sec)
}
