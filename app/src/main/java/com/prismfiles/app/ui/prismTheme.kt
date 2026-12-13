package com.prismfiles.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object PrismTheme {
    // Derin Uzay & Siber Katman Renkleri
    val BgDark = Color(0xFF06070B)           // Daha derin, kontrastı yüksek zifiri arka plan
    val CardBg = Color(0xFF10131F)           // Hafif mavi alt tonlu, cam hissiyatlı kart yüzeyi
    val CardBgElevated = Color(0xFF171C2E)   // Vurgulu veya seçili kartlar için üst katman

    // Doygun & Parlak Neon Prizma Renkleri
    val NeonCyan = Color(0xFF00F5FF)         // Elektrik Turkuazı
    val NeonBlue = Color(0xFF2979FF)         // Derin Siber Mavi (Geçiş yumuşatıcı)
    val NeonPurple = Color(0xFF9D4EDD)       // Canlı Mor
    val NeonPink = Color(0xFFFF1E8A)         // Lazer Pembesi
    val NeonGreen = Color(0xFF00E676)        // Sistem Onay Yeşili
    val NeonAmber = Color(0xFFFFB703)        // Siber Kehribar (Arşiv & Uyarı)

    // Metin Hiyerarşisi
    val TextPrimary = Color(0xFFF8F9FA)      // Göz yormayan saf kırık beyaz
    val TextDim = Color(0xFF7B87A8)          // Soğuk gri-mavi ikincil metin

    // Çok Renkli Prizma Işık Kırılması Gradyanı
    val PrismGradient = Brush.linearGradient(
        colors = listOf(NeonCyan, NeonBlue, NeonPurple, NeonPink)
    )

    // Kart İçi Hafif Cam Parlaması (Glass Reflection)
    val GlassCardBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1A2036).copy(alpha = 0.85f),
            Color(0xFF0E111C).copy(alpha = 0.95f)
        )
    )

    val ColorScheme = darkColorScheme(
        background = BgDark,
        surface = CardBg,
        surfaceVariant = CardBgElevated,
        primary = NeonCyan,
        secondary = NeonPurple,
        tertiary = NeonPink,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
        onSurfaceVariant = TextDim
    )

    // Daha modern, hafif keskin tekno-köşeler
    val CardShape = RoundedCornerShape(16.dp)
    val SmallShape = RoundedCornerShape(10.dp)

    // İnce Neon Kenarlık
    val NeonBorder = BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(NeonCyan.copy(alpha = 0.45f), NeonPurple.copy(alpha = 0.35f))
        )
    )

    // Parlak Vurgulu Prizma Kenarlık
    val GlowBorder = BorderStroke(
        width = 1.5.dp,
        brush = PrismGradient
    )

    @Composable
    fun cardColors() = CardDefaults.cardColors(
        containerColor = CardBg,
        contentColor = TextPrimary
    )

    @Composable
    fun elevatedCardColors() = CardDefaults.cardColors(
        containerColor = CardBgElevated,
        contentColor = TextPrimary
    )
}
