package com.prismfiles.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismfiles.app.backend.*
import com.prismfiles.app.states.CategoryItem
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(
    onOpenStorage: (File) -> Unit,
    onOpenStudio: () -> Unit = {},
    onOpenCredits: () -> Unit = {}
) {
    val context = LocalContext.current
    val rootDir = Environment.getExternalStorageDirectory()
    var hasPermission by remember {
        mutableStateOf(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Environment.isExternalStorageManager() else true)
    }

    var globalQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<File>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var rootActive by remember { mutableStateOf(RootManager.isRootEnabled) }
    var shizukuActive by remember { mutableStateOf(ShizukuManager.isShizukuEnabled) }

    LaunchedEffect(globalQuery) {
        if (globalQuery.trim().length >= 2) {
            isScanning = true
            searchResults = SearchHelper.searchGlobal(rootDir, globalQuery)
            isScanning = false
        } else {
            searchResults = emptyList()
            isScanning = false
        }
    }

    val stat = remember { StatFs(rootDir.path) }
    val totalGB = remember { (stat.blockCountLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0) }
    val freeGB = remember { (stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0) }
    val usedGB = totalGB - freeGB
    val progress = if (totalGB > 0) (usedGB / totalGB).toFloat() else 0f

    val categories = listOf(
        CategoryItem("GÖRSELLER", Icons.Default.Image, PrismTheme.NeonPink, "Pictures"),
        CategoryItem("VİDEOLAR", Icons.Default.Movie, PrismTheme.NeonPurple, "Movies"),
        CategoryItem("MÜZİKLER", Icons.Default.MusicNote, PrismTheme.NeonCyan, "Music"),
        CategoryItem("BELGELER", Icons.Default.Description, Color(0xFFFFB74D), "Documents"),
        CategoryItem("İNDİRİLEN", Icons.Default.Download, Color(0xFF00E676), "Download"),
        CategoryItem("KAMERA", Icons.Default.CameraAlt, Color(0xFF40C4FF), "DCIM")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("> PRISM DOSYA YÖNETİCİSİ", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PrismTheme.NeonCyan) },
                actions = {
                    IconButton(onClick = onOpenCredits) {
                        Icon(Icons.Default.Info, contentDescription = "Künye", tint = PrismTheme.NeonPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        },
        containerColor = PrismTheme.BgDark
    ) { padding ->
        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.LockOpen, contentDescription = null, tint = PrismTheme.NeonCyan, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("[ KAPTAN ERİŞİM İZNİ GEREKLİ ]", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { context.startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply { data = Uri.parse("package:${context.packageName}") }) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.NeonPurple)
                ) { Text("İZİN VER", color = Color.White) }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = { hasPermission = Environment.isExternalStorageManager() }, border = PrismTheme.NeonBorder) {
                    Text("DEVAM ET", color = PrismTheme.NeonCyan)
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                OutlinedTextField(
                    value = globalQuery,
                    onValueChange = { globalQuery = it },
                    placeholder = { Text("> TÜM TELEFONDA ARA...", color = PrismTheme.TextDim) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrismTheme.NeonCyan) },
                    trailingIcon = {
                        if (globalQuery.isNotEmpty()) {
                            IconButton(onClick = { globalQuery = "" }) { Icon(Icons.Default.Close, contentDescription = "Temizle", tint = PrismTheme.NeonPink) }
                        }
                    },
                    singleLine = true,
                    shape = PrismTheme.CardShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrismTheme.NeonCyan,
                        unfocusedBorderColor = PrismTheme.NeonPurple.copy(alpha = 0.5f),
                        focusedContainerColor = PrismTheme.CardBg,
                        unfocusedContainerColor = PrismTheme.CardBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (globalQuery.trim().length >= 2) {
                    if (isScanning) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PrismTheme.NeonCyan)
                        }
                    } else if (searchResults.isEmpty()) {
                        Text("[ KAPTAN SONUÇ BULUNAMADI ]", color = PrismTheme.TextDim, modifier = Modifier.padding(16.dp))
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(searchResults) { file ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (file.isDirectory) onOpenStorage(file) else FileOpener.openFile(context, file)
                                    },
                                    shape = PrismTheme.CardShape,
                                    colors = PrismTheme.cardColors(),
                                    border = BorderStroke(1.dp, PrismTheme.NeonCyan.copy(alpha = 0.3f))
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(if (file.isDirectory) Icons.Default.Folder else Icons.Default.Description, contentDescription = null, tint = if (file.isDirectory) PrismTheme.NeonPink else PrismTheme.NeonCyan, modifier = Modifier.size(28.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(file.name, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                            Text(file.parentFile?.name ?: "", style = MaterialTheme.typography.bodyMedium, color = PrismTheme.TextDim)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenStorage(rootDir) },
                            shape = PrismTheme.CardShape,
                            colors = PrismTheme.cardColors(),
                            border = PrismTheme.GlowBorder
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Smartphone, contentDescription = null, tint = PrismTheme.NeonCyan, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("DAHİLİ DEPOLAMA", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                                        Text(String.format("[ %.1f / %.1f GB ]", usedGB, totalGB), fontSize = 12.sp, color = PrismTheme.NeonCyan)
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PrismTheme.NeonCyan)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                    color = PrismTheme.NeonPink,
                                    trackColor = PrismTheme.BgDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenStudio() },
                            shape = PrismTheme.CardShape,
                            colors = PrismTheme.elevatedCardColors(),
                            border = BorderStroke(1.5.dp, PrismTheme.NeonGreen)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Code, contentDescription = null, tint = PrismTheme.NeonGreen, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("PRISM STÜDYO // IDE", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                    Text("[ KOD EDİTÖRÜ & KAYIT EDİCİ ]", fontSize = 11.sp, color = PrismTheme.NeonGreen)
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PrismTheme.NeonGreen)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenStorage(MiniRootManager.getMiniRootDir(context)) },
                            shape = PrismTheme.CardShape,
                            colors = PrismTheme.cardColors(),
                            border = BorderStroke(1.5.dp, PrismTheme.NeonCyan)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Terminal, contentDescription = null, tint = PrismTheme.NeonPink, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("MİNİ ROOT // ÖZEL ALAN", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                    Text("[ İZOLE UYGULAMA KÖK DİZİNİ ]", fontSize = 11.sp, color = PrismTheme.NeonPink)
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PrismTheme.NeonPink)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { if (shizukuActive || rootActive) onOpenStorage(File("/")) },
                            shape = PrismTheme.CardShape,
                            colors = PrismTheme.cardColors(),
                            border = BorderStroke(1.5.dp, if (shizukuActive || rootActive) PrismTheme.NeonCyan else PrismTheme.TextDim.copy(alpha = 0.4f))
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = if (shizukuActive || rootActive) PrismTheme.NeonCyan else PrismTheme.TextDim, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("SHIZUKU // SİSTEM ROOT", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                    val statusText = when {
                                        shizukuActive -> "[ KAPTAN SHIZUKU AKTİF - TIKLA VE GİR ]"
                                        rootActive -> "[ KAPTAN ROOT AKTİF - TIKLA VE GİR ]"
                                        else -> "[ KAPTAN KİLİTLİ ALAN ERİŞİMİ KAPALI ]"
                                    }
                                    Text(statusText, fontSize = 11.sp, color = if (shizukuActive || rootActive) PrismTheme.NeonCyan else PrismTheme.TextDim)
                                }
                                Switch(
                                    checked = shizukuActive || rootActive,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            ShizukuManager.checkAndRequestPermission { granted ->
                                                if (granted) {
                                                    shizukuActive = true
                                                    Toast.makeText(context, "Shizuku izni verildi!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    val rGranted = RootManager.checkAndRequestRoot()
                                                    rootActive = rGranted
                                                    if (!rGranted) Toast.makeText(context, "Kaptan Shizuku servisi kapalı veya Root yok", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        } else {
                                            ShizukuManager.isShizukuEnabled = false
                                            RootManager.isRootEnabled = false
                                            shizukuActive = false
                                            rootActive = false
                                        }
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PrismTheme.NeonCyan, checkedTrackColor = PrismTheme.NeonPurple)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = PrismTheme.CardShape,
                            colors = PrismTheme.cardColors(),
                            border = BorderStroke(1.5.dp, if (ThumbnailLoader.isEnabled) PrismTheme.NeonPurple else PrismTheme.TextDim.copy(alpha = 0.4f))
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PhotoSizeSelectActual, contentDescription = null, tint = if (ThumbnailLoader.isEnabled) PrismTheme.NeonPink else PrismTheme.TextDim, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("IMAGE_PREVIEW // ÖNİZLEME", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                    Text(if (ThumbnailLoader.isEnabled) "[ GÖRSEL ÖNİZLEMELER AÇIK ]" else "[ HIZLI MOD - İKON GÖRÜNÜMÜ ]", fontSize = 11.sp, color = if (ThumbnailLoader.isEnabled) PrismTheme.NeonPink else PrismTheme.TextDim)
                                }
                                Switch(
                                    checked = ThumbnailLoader.isEnabled,
                                    onCheckedChange = { ThumbnailLoader.isEnabled = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PrismTheme.NeonPink, checkedTrackColor = PrismTheme.NeonPurple)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("// KATEGORİLER", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrismTheme.NeonCyan)
                        Spacer(modifier = Modifier.height(10.dp))
                        categories.chunked(2).forEach { rowItems ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowItems.forEach { item ->
                                    Card(
                                        modifier = Modifier.weight(1f).clickable {
                                            val target = File(rootDir, item.folderName)
                                            onOpenStorage(if (target.exists()) target else rootDir)
                                        },
                                        shape = PrismTheme.CardShape,
                                        colors = PrismTheme.cardColors(),
                                        border = BorderStroke(1.dp, item.color.copy(alpha = 0.5f))
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(item.color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                                Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(PrismTheme.CardShape)
                                .background(PrismTheme.CardBg.copy(alpha = 0.6f))
                                .clickable { onOpenCredits() }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "⚡ POWERED BY PRISM CREW ⚡",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrismTheme.NeonCyan,
                                    letterSpacing = 1.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "[ BUILD v1.0 // KÜNYE İÇİN DOKUN ]",
                                    fontSize = 10.sp,
                                    color = PrismTheme.TextDim
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}
