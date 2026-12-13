package com.prismfiles.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    BackHandler { onBack() }

    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            TopAppBar(
                title = { Text("> YAPIMCILAR // KÜNYE", fontWeight = FontWeight.Bold, color = PrismTheme.NeonCyan) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = PrismTheme.NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Üst Rozet Kartı
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(PrismTheme.CardShape)
                    .background(PrismTheme.CardBgElevated)
                    .border(PrismTheme.GlowBorder, PrismTheme.CardShape)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrismTheme.NeonCyan, modifier = Modifier.size(42.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("PRISM DOSYA YÖNETİCİSİ", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("⚡ POWERED BY PRISM CREW ⚡", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrismTheme.NeonPink)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("[ VERSION 1.0.0 // PRISM-CREW ]", fontSize = 11.sp, color = PrismTheme.TextDim)
                }
            }

            CreditSectionCard(
                icon = Icons.Default.Groups,
                title = "// GELİŞTİRİCİ EKİBİ (PRISM CREW)",
                accentColor = PrismTheme.NeonCyan,
                items = listOf(
                    "Lead Developer & Architect: BFAli (Prism Crew)",
                    "UI / UX & Neon Theme Design: Prism Crew Desing",
                    "Security Engine (Prism Shield): Prism SecOps",
                    "Code Editor Module (Prism Studio): Prism DevTools"
                )
            )

            CreditSectionCard(
                icon = Icons.Default.Build,
                title = "// DAHİLİ MODÜLLER",
                accentColor = PrismTheme.NeonGreen,
                items = listOf(
                    "Prism Shield: 5 Katmanlı APK & Bytecode Zararlı Analizi",
                    "Prism Studio: Çok Dilli Mobil IDE & Kayıt Motoru",
                    "Mini Root: İzole & Gizli Uygulama Kök Dizini",
                    "Media Suite: Yerleşik PDF, Font, Video, Müzik & ZIP Okuyucu"
                )
            )

            CreditSectionCard(
                icon = Icons.Default.Code,
                title = "// TEKNOLOJİ & AÇIK KAYNAK TEŞEKKÜRLER",
                accentColor = PrismTheme.NeonPurple,
                items = listOf(
                    "Kotlin & Jetpack Compose UI Framework",
                    "Shizuku API (RikkaApps) - Rootless System Access",
                    "Android PdfRenderer & Media3 Architecture",
                    "VCR OSD Mono Retro Typography"
                )
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tüm hakları Prism Crew'a aittir.\nKullanıcı gizliliği için sıfır veri toplama politikasıyla üretilmiştir.",
                fontSize = 11.sp,
                color = PrismTheme.TextDim,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CreditSectionCard(
    icon: ImageVector,
    title: String,
    accentColor: Color,
    items: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = PrismTheme.CardShape,
        colors = PrismTheme.cardColors(),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
            }
            HorizontalDivider(color = accentColor.copy(alpha = 0.2f))
            items.forEach { line ->
                Text("• $line", fontSize = 12.sp, color = PrismTheme.TextPrimary, lineHeight = 16.sp)
            }
        }
    }
}
