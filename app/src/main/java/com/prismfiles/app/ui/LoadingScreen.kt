package com.prismfiles.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun LoadingScreen(onFinished: () -> Unit) {
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progressAnim.animateTo(1f, animationSpec = tween(1300))
        delay(200)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(PrismTheme.BgDark),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(progressAnim.value)) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(PrismTheme.CardShape)
                    .background(PrismTheme.CardBg)
                    .border(2.dp, PrismTheme.PrismGradient, PrismTheme.CardShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(64.dp)) {
                    val w = size.width
                    val h = size.height

                    // Neon Turkuaz Klasör Çerçevesi
                    val folderPath = Path().apply {
                        moveTo(w * 0.12f, h * 0.25f)
                        lineTo(w * 0.42f, h * 0.25f)
                        lineTo(w * 0.50f, h * 0.35f)
                        lineTo(w * 0.88f, h * 0.35f)
                        lineTo(w * 0.88f, h * 0.80f)
                        lineTo(w * 0.12f, h * 0.80f)
                        close()
                    }
                    drawPath(folderPath, color = PrismTheme.BgDark)
                    drawPath(folderPath, color = PrismTheme.NeonCyan, style = Stroke(width = 2.5.dp.toPx()))

                    // İç Prizma Üçgeni (Neon Mor & Pembe)
                    val prismPath = Path().apply {
                        moveTo(w * 0.50f, h * 0.43f)
                        lineTo(w * 0.68f, h * 0.72f)
                        lineTo(w * 0.32f, h * 0.72f)
                        close()
                    }
                    drawPath(prismPath, color = PrismTheme.NeonPurple)
                    drawPath(prismPath, color = PrismTheme.NeonPink, style = Stroke(width = 2.dp.toPx()))

                    // Prizma Işık Hüzmeleri
                    drawLine(PrismTheme.NeonCyan, Offset(w * 0.20f, h * 0.58f), Offset(w * 0.38f, h * 0.58f), strokeWidth = 2.dp.toPx())
                    drawLine(PrismTheme.NeonCyan, Offset(w * 0.62f, h * 0.54f), Offset(w * 0.80f, h * 0.48f), strokeWidth = 2.dp.toPx())
                    drawLine(PrismTheme.NeonPink, Offset(w * 0.62f, h * 0.62f), Offset(w * 0.80f, h * 0.68f), strokeWidth = 2.dp.toPx())
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("> PRISM DOSYA YÖNETİCİSİ", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("[ SİSTEM HAZIRLANIYOR... // ${(progressAnim.value * 100).toInt()}% ]", fontSize = 13.sp, color = PrismTheme.NeonCyan)
            Spacer(modifier = Modifier.height(24.dp))
            LinearProgressIndicator(
                progress = { progressAnim.value },
                modifier = Modifier.width(180.dp).height(6.dp).clip(PrismTheme.CardShape),
                color = PrismTheme.NeonCyan,
                trackColor = PrismTheme.CardBg
            )
        }
    }
}
