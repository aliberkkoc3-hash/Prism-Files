package com.prismfiles.app.ui

import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontViewerScreen(file: File, onClose: () -> Unit) {
    var sampleText by remember {
        mutableStateOf("Pijamalı hasta yağız şoföre çabucak güvendi.\nPRISM DOSYA YÖNETİCİSİ // 0123456789")
    }

    val loadedFontFamily = remember(file) {
        try {
            FontFamily(Typeface.createFromFile(file))
        } catch (e: Exception) {
            null
        }
    }

    BackHandler { onClose() }

    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("> ${file.name}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrismTheme.NeonCyan, maxLines = 1)
                        Text("[ YAZI TİPİ İNCELEME // ${file.extension.uppercase()} ]", fontSize = 11.sp, color = PrismTheme.NeonPink)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = PrismTheme.NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        }
    ) { padding ->
        if (loadedFontFamily == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyFolderView(
                    isRestricted = true,
                    message = "[ KAPTAN FONT YÜKLENEMEDİ ]",
                    subMessage = "Kaptan Dosya bozuk veya desteklenmeyen bir font formatında!"
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = sampleText,
                    onValueChange = { sampleText = it },
                    label = { Text("Kaptan Buraya Canlı Test Metni Yazmalısın...", color = PrismTheme.NeonCyan) },
                    shape = PrismTheme.CardShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrismTheme.NeonCyan,
                        unfocusedBorderColor = PrismTheme.NeonPurple.copy(alpha = 0.5f),
                        focusedContainerColor = PrismTheme.CardBg,
                        unfocusedContainerColor = PrismTheme.CardBg,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                listOf(14, 20, 28, 36).forEach { sizeSp ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = PrismTheme.CardShape,
                        colors = PrismTheme.cardColors(),
                        border = BorderStroke(1.dp, PrismTheme.NeonCyan.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FontDownload, contentDescription = null, tint = PrismTheme.NeonPink, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("// BOYUT: ${sizeSp} SP", fontSize = 11.sp, color = PrismTheme.TextDim)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = sampleText.ifBlank { "Kaptan Seni Seviyorum (Örnek Metin)" },
                                fontFamily = loadedFontFamily,
                                fontSize = sizeSp.sp,
                                color = Color.White,
                                lineHeight = (sizeSp + 6).sp
                            )
                        }
                    }
                }
            }
        }
    }
}
