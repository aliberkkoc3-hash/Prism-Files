package com.prismfiles.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismfiles.app.backend.ZipManager
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZipViewerScreen(
    zipFile: File,
    onExtracted: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val items = remember(zipFile) { ZipManager.listZipContents(zipFile) }

    BackHandler { onClose() }

    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("> ${zipFile.name}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrismTheme.NeonAmber, maxLines = 1)
                        Text("[ ${items.size} ÖĞE // ZIP ARŞİVİ ]", fontSize = 11.sp, color = PrismTheme.NeonCyan)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = PrismTheme.NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        },
        bottomBar = {
            Surface(color = PrismTheme.BgDark) {
                Button(
                    onClick = {
                        if (ZipManager.extractZip(zipFile)) {
                            Toast.makeText(context, "Kaptan Klasöre çıkardım Yippi: ${zipFile.nameWithoutExtension}", Toast.LENGTH_SHORT).show()
                            onExtracted()
                        } else {
                            Toast.makeText(context, "Kaptan Arşivi Çıkaramadım :(", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = PrismTheme.CardShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.NeonPurple),
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp)
                ) {
                    Icon(Icons.Default.Unarchive, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("TÜMÜNÜ BURAYA ÇIKAR", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyFolderView(message = "[ KAPTAN ARŞİV BOŞ ]", subMessage = "Kaptan Bu ZIP dosyasının içinde öğe bulunamadım")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = PrismTheme.CardShape,
                        colors = PrismTheme.cardColors(),
                        border = BorderStroke(1.dp, if (entry.isDirectory) PrismTheme.NeonPurple.copy(alpha = 0.4f) else PrismTheme.NeonAmber.copy(alpha = 0.3f))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (entry.isDirectory) Icons.Default.Folder else Icons.Default.Description,
                                contentDescription = null,
                                tint = if (entry.isDirectory) PrismTheme.NeonPink else PrismTheme.NeonAmber,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.name, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                if (!entry.isDirectory) {
                                    Text("[ ${entry.sizeBytes / 1024} KB ]", fontSize = 11.sp, color = PrismTheme.TextDim)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
