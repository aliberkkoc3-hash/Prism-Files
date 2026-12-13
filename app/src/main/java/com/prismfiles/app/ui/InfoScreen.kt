package com.prismfiles.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(onContinue: () -> Unit) {
    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            TopAppBar(
                title = { Text("> SİSTEM HAKKINDA", fontWeight = FontWeight.Bold, color = PrismTheme.NeonCyan) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        },
        bottomBar = {
            Surface(color = PrismTheme.BgDark) {
                Button(
                    onClick = onContinue,
                    shape = PrismTheme.CardShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.NeonPurple),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(54.dp)
                ) {
                    Text("> SİSTEME GİRİŞ YAP", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                icon = Icons.Default.Memory,
                title = "// PRISM DOSYA YÖNETİCİSİ NEDİR?",
                description = "Hız ve gizlilik odaklı yeni nesil dosya yöneticisi. Yerleşik medya oynatıcıları, ZIP arşiv motoru ve izole MiniRoot kasası ile harici uygulamalara ihtiyaç duymaz.",
                borderColor = PrismTheme.NeonCyan
            )
            InfoCard(
                icon = Icons.Default.Code,
                title = "// PRISM STÜDYO // KOD EDİTÖRÜ",
                description = "Yerleşik sözdizimi renklendirmeli (Syntax Highlighting) mobil IDE:\n• Kotlin & Java (.kt, .java)\n• Python (.py) & Shell (.sh)\n• Web (.html, .css, .js)\n• Veri & Metin (.json, .xml, .md, .txt)",
                borderColor = PrismTheme.NeonGreen
            )
            InfoCard(
                icon = Icons.Default.Smartphone,
                title = "// HANGİ TELEFONLARDA ÇALIŞIR?",
                description = "• Android 7.0 (Nougat) ve üzeri tüm cihazlar\n• Android 11 - 15+ tam depolama erişim desteği\n• ARM64 ve x86 işlemci mimarileriyle tam uyumlu",
                borderColor = PrismTheme.NeonPurple
            )
            InfoCard(
                icon = Icons.Default.AdminPanelSettings,
                title = "// ROOT & SHIZUKU DESTEĞİ",
                description = "Cihazınızda Root (Magisk/KernelSU) varsa sistem kök dizinine doğrudan erişebilirsiniz. Root olmayan cihazlarda ise Shizuku üzerinden Android/data ve obb klasörlerinin kilidini açabilirsiniz.",
                borderColor = PrismTheme.NeonPink
            )
            InfoCard(
                icon = Icons.Default.Shield,
                title = "// GİZLİLİK & İZOLE ALAN",
                description = "İnternet izni gerektirmez, verileriniz cihaz dışına çıkmaz. MiniRoot dizini dosyalarınızı galeriden ve diğer uygulamalardan gizli tutar.",
                borderColor = PrismTheme.NeonAmber
            )
        }
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    description: String,
    borderColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = PrismTheme.CardShape,
        colors = PrismTheme.cardColors(),
        border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = borderColor, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(description, fontSize = 12.sp, color = PrismTheme.TextDim, lineHeight = 18.sp)
        }
    }
}
