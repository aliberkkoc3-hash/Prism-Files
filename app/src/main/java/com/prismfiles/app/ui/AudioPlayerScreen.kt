package com.prismfiles.app.ui

import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerScreen(file: File, onClose: () -> Unit) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    var currentPos by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(1) }

    val mediaPlayer = remember(file) {
        MediaPlayer.create(context, Uri.fromFile(file))?.apply {
            isLooping = false
            start()
        }
    }

    DisposableEffect(mediaPlayer) {
        duration = (mediaPlayer?.duration ?: 1).coerceAtLeast(1)
        mediaPlayer?.setOnCompletionListener { isPlaying = false }
        onDispose {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        while (isPlaying && mediaPlayer != null) {
            currentPos = mediaPlayer.currentPosition
            delay(300)
        }
    }

    BackHandler { onClose() }

    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            TopAppBar(
                title = { Text("> AUDIO_DECK", fontWeight = FontWeight.Bold, color = PrismTheme.NeonCyan) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = PrismTheme.NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(PrismTheme.CardShape)
                    .background(PrismTheme.CardBg)
                    .border(2.dp, PrismTheme.PrismGradient, PrismTheme.CardShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = PrismTheme.NeonCyan, modifier = Modifier.size(80.dp))
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(file.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))
            Text(if (isPlaying) "[ PLAYING // STEREO ]" else "[ PAUSED ]", fontSize = 12.sp, color = PrismTheme.NeonPink)
            Spacer(modifier = Modifier.height(32.dp))

            Slider(
                value = currentPos.toFloat(),
                onValueChange = { newPos ->
                    currentPos = newPos.toInt()
                    mediaPlayer?.seekTo(currentPos)
                },
                valueRange = 0f..duration.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = PrismTheme.NeonPink,
                    activeTrackColor = PrismTheme.NeonCyan,
                    inactiveTrackColor = PrismTheme.CardBg
                )
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatMillis(currentPos), fontSize = 12.sp, color = PrismTheme.TextDim)
                Text(formatMillis(duration), fontSize = 12.sp, color = PrismTheme.TextDim)
            }
            Spacer(modifier = Modifier.height(28.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val target = (currentPos - 10000).coerceAtLeast(0)
                    mediaPlayer?.seekTo(target)
                    currentPos = target
                }) { Icon(Icons.Default.Replay10, contentDescription = "10sn Geri", tint = PrismTheme.NeonCyan, modifier = Modifier.size(36.dp)) }

                FilledIconButton(
                    onClick = {
                        mediaPlayer?.let { mp ->
                            if (mp.isPlaying) { mp.pause(); isPlaying = false } else { mp.start(); isPlaying = true }
                        }
                    },
                    modifier = Modifier.size(68.dp),
                    shape = PrismTheme.CardShape,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = PrismTheme.NeonPurple)
                ) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Oynat/Duraklat", tint = Color.White, modifier = Modifier.size(38.dp))
                }

                IconButton(onClick = {
                    val target = (currentPos + 10000).coerceAtMost(duration)
                    mediaPlayer?.seekTo(target)
                    currentPos = target
                }) { Icon(Icons.Default.Forward10, contentDescription = "10sn İleri", tint = PrismTheme.NeonCyan, modifier = Modifier.size(36.dp)) }
            }
        }
    }
}

private fun formatMillis(ms: Int): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format("%02d:%02d", min, sec)
}
