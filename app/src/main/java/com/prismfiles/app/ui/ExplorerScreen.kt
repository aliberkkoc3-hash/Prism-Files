package com.prismfiles.app.ui

import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismfiles.app.backend.*
import com.prismfiles.app.states.SortOption
import com.prismfiles.app.ui.toasts.BulkDeleteDialog
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FileExplorerScreen(initialDir: File, onBackToMenu: () -> Unit) {
    val context = LocalContext.current
    val rootDir = Environment.getExternalStorageDirectory()
    var currentDir by remember { mutableStateOf(initialDir) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(SortOption.NAME_ASC) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    var selectedFiles by remember { mutableStateOf<Set<File>>(emptySet()) }
    val isSelectionMode = selectedFiles.isNotEmpty()
    var showBulkDeleteDialog by remember { mutableStateOf(false) }

    var showNewFolderDialog by remember { mutableStateOf(false) }
    var folderNameInput by remember { mutableStateOf("") }
    var fileToRename by remember { mutableStateOf<File?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var editingCodeFile by remember { mutableStateOf<File?>(null) }
    var viewingImageFile by remember { mutableStateOf<File?>(null) }
    var playingAudioFile by remember { mutableStateOf<File?>(null) }
    var playingVideoFile by remember { mutableStateOf<File?>(null) }
    var viewingZipFile by remember { mutableStateOf<File?>(null) }
    var viewingFontFile by remember { mutableStateOf<File?>(null) }
    var viewingPdfFile by remember { mutableStateOf<File?>(null) }
    var scanningFile by remember { mutableStateOf<File?>(null) }

    fun toggleSelection(file: File) {
        selectedFiles = if (file in selectedFiles) selectedFiles - file else selectedFiles + file
    }

    BackHandler {
        when {
            isSelectionMode -> selectedFiles = emptySet()
            viewingPdfFile != null -> viewingPdfFile = null
            viewingFontFile != null -> viewingFontFile = null
            viewingZipFile != null -> viewingZipFile = null
            playingVideoFile != null -> playingVideoFile = null
            playingAudioFile != null -> playingAudioFile = null
            viewingImageFile != null -> viewingImageFile = null
            editingCodeFile != null -> editingCodeFile = null
            isSearching -> { isSearching = false; searchQuery = "" }
            currentDir != rootDir && currentDir != initialDir && currentDir.parentFile != null -> currentDir = currentDir.parentFile!!
            else -> onBackToMenu()
        }
    }

    if (viewingPdfFile != null) { PdfViewerScreen(file = viewingPdfFile!!, onClose = { viewingPdfFile = null }); return }
    if (viewingFontFile != null) { FontViewerScreen(file = viewingFontFile!!, onClose = { viewingFontFile = null }); return }
    if (viewingZipFile != null) {
        ZipViewerScreen(
            zipFile = viewingZipFile!!,
            onExtracted = { viewingZipFile = null; refreshTrigger++ },
            onClose = { viewingZipFile = null }
        )
        return
    }
    if (playingVideoFile != null) { VideoPlayerScreen(file = playingVideoFile!!, onClose = { playingVideoFile = null }); return }
    if (playingAudioFile != null) { AudioPlayerScreen(file = playingAudioFile!!, onClose = { playingAudioFile = null }); return }
    if (viewingImageFile != null) { ImageViewerScreen(file = viewingImageFile!!, onClose = { viewingImageFile = null }); return }
    if (editingCodeFile != null) {
        PrismStudioScreen(initialFile = editingCodeFile!!, targetDir = currentDir, onClose = { editingCodeFile = null; refreshTrigger++ })
        return
    }
    val itemsList = remember(currentDir, searchQuery, sortOption, refreshTrigger) {
        SearchHelper.filterFiles(currentDir, searchQuery, sortOption)
    }

    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            if (isSelectionMode) {
                TopAppBar(
                    title = {
                        Text("> ${selectedFiles.size} SEÇİLDİ", fontWeight = FontWeight.Bold, color = PrismTheme.NeonPink)
                    },
                    navigationIcon = {
                        IconButton(onClick = { selectedFiles = emptySet() }) {
                            Icon(Icons.Default.Close, contentDescription = "Seçimi İptal Et", tint = PrismTheme.NeonPink)
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val allFiles = itemsList?.map { it.file }?.toSet() ?: emptySet()
                            selectedFiles = if (selectedFiles.size == allFiles.size) emptySet() else allFiles
                        }) {
                            Icon(Icons.Default.SelectAll, contentDescription = "Tümünü Seç", tint = PrismTheme.NeonCyan)
                        }
                        IconButton(onClick = { showBulkDeleteDialog = true }) {
                            Icon(Icons.Default.DeleteForever, contentDescription = "Seçilenleri Sil", tint = PrismTheme.NeonPink)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBgElevated)
                )
            } else {
                TopAppBar(
                    title = {
                        if (isSearching) {
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("> ARA...", color = PrismTheme.TextDim) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = PrismTheme.NeonCyan,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            val headerText = when {
                                currentDir == rootDir -> "> /ROOT"
                                currentDir.absolutePath == "/" -> "> /SİSTEM ROOT"
                                currentDir.name == "PrismMiniRoot" -> "> ~/MİNİ ROOT"
                                else -> "> /${currentDir.name.uppercase()}"
                            }
                            Text(text = headerText, fontWeight = FontWeight.Bold, color = PrismTheme.NeonCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            when {
                                isSearching -> { isSearching = false; searchQuery = "" }
                                currentDir != rootDir && currentDir != initialDir && currentDir.parentFile != null -> currentDir = currentDir.parentFile!!
                                else -> onBackToMenu()
                            }
                        }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = PrismTheme.NeonCyan) }
                    },
                    actions = {
                        IconButton(onClick = {
                            if (isSearching) { isSearching = false; searchQuery = "" } else isSearching = true
                        }) { Icon(if (isSearching) Icons.Default.Close else Icons.Default.Search, contentDescription = "Ara", tint = PrismTheme.NeonCyan) }

                        Box {
                            IconButton(onClick = { sortMenuExpanded = true }) {
                                Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sırala", tint = PrismTheme.NeonCyan)
                            }
                            DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                                SortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label, color = if (sortOption == option) PrismTheme.NeonPink else Color.White) },
                                        onClick = { sortOption = option; sortMenuExpanded = false }
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { isGridView = !isGridView }) {
                            Icon(if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView, contentDescription = "Görünüm", tint = PrismTheme.NeonCyan)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
                )
            }
        },
        bottomBar = {
            if (!isSelectionMode) {
                ClipboardManager.clipboardFile?.let { clipFile ->
                    Surface(color = PrismTheme.CardBg, border = BorderStroke(1.dp, PrismTheme.NeonCyan)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, tint = PrismTheme.NeonPink, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (ClipboardManager.isCutOperation) "[ TAŞINACAK ]" else "[ KOPYALANDI ]", fontSize = 11.sp, color = PrismTheme.NeonPink)
                                Text(clipFile.name, fontSize = 13.sp, color = Color.White, maxLines = 1)
                            }
                            TextButton(onClick = {
                                if (ClipboardManager.paste(currentDir)) { refreshTrigger++; Toast.makeText(context, "Yapıştırıldı!", Toast.LENGTH_SHORT).show() }
                                else Toast.makeText(context, "Yapıştırma başarısız!", Toast.LENGTH_SHORT).show()
                            }) { Text("YAPIŞTIR", color = PrismTheme.NeonCyan, fontWeight = FontWeight.Bold) }
                            IconButton(onClick = { ClipboardManager.clear() }) { Icon(Icons.Default.Close, contentDescription = "İptal", tint = PrismTheme.TextDim) }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (!isSelectionMode) {
                FloatingActionButton(
                    onClick = { folderNameInput = ""; showNewFolderDialog = true },
                    containerColor = PrismTheme.NeonPurple, contentColor = Color.White, shape = PrismTheme.CardShape
                ) { Icon(Icons.Default.CreateNewFolder, contentDescription = "Yeni Klasör") }
            }
        }
    ) { padding ->
        if (itemsList == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyFolderView(isRestricted = true, message = "[ ERİŞİM ENGELİ ]", subMessage = ShizukuManager.lastError.ifBlank { "Kaptan Buraya Erişimim Henüz Verilmedi Ana Menüden Shizuku / Root Bağlantısını Aç!" })
            }
        } else if (itemsList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyFolderView(isRestricted = false, message = if (isSearching) "[ EŞLEŞME YOK ]" else "[ KLASÖR BOŞ ]", subMessage = if (isSearching) "Kaptan Bulamadım Farklı bir kelime ile tekrar dener misin?" else "Kaptan Yeni klasör eklemek için + butonunu kullanmalısın!")
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().padding(padding).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(itemsList) { item ->
                    val file = item.file
                    val ext = file.extension.lowercase()
                    val isSelected = file in selectedFiles

                    Card(
                        modifier = Modifier.fillMaxWidth().combinedClickable(
                            onClick = {
                                if (isSelectionMode) {
                                    toggleSelection(file)
                                } else {
                                    when {
                                        item.isDir -> { isSearching = false; searchQuery = ""; currentDir = file }
                                        ext == "pdf" -> viewingPdfFile = file
                                        ext in listOf("ttf", "otf") -> viewingFontFile = file
                                        ext == "apk" -> scanningFile = file
                                        ext == "zip" -> viewingZipFile = file
                                        ext in listOf("mp4", "mkv", "avi", "webm", "3gp", "mov") -> playingVideoFile = file
                                        ext in listOf("mp3", "wav", "ogg", "m4a", "flac", "aac") -> playingAudioFile = file
                                        ext in listOf("jpg", "jpeg", "png", "webp", "bmp") -> viewingImageFile = file
                                        ext in listOf("txt", "md", "json", "xml", "log", "kt", "py", "js", "html", "css", "prop", "sh") -> editingCodeFile = file
                                        else -> FileOpener.openFile(context, file)
                                    }
                                }
                            },
                            onLongClick = { toggleSelection(file) }
                        ),
                        shape = PrismTheme.CardShape,
                        colors = if (isSelected) PrismTheme.elevatedCardColors() else PrismTheme.cardColors(),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = when {
                                isSelected -> PrismTheme.NeonPink
                                item.isDir -> PrismTheme.NeonPurple.copy(alpha = 0.5f)
                                else -> PrismTheme.NeonCyan.copy(alpha = 0.3f)
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            val iconVector = when {
                                isSelected -> Icons.Default.CheckCircle
                                item.isDir -> Icons.Default.Folder
                                ext == "pdf" -> Icons.Default.PictureAsPdf
                                ext in listOf("ttf", "otf") -> Icons.Default.FontDownload
                                ext == "apk" -> Icons.Default.Android
                                ext == "zip" -> Icons.Default.FolderZip
                                ext in listOf("mp4", "mkv", "avi", "webm", "3gp", "mov") -> Icons.Default.Movie
                                ext in listOf("mp3", "wav", "ogg", "m4a", "flac", "aac") -> Icons.Default.MusicNote
                                ext in listOf("jpg", "jpeg", "png", "webp", "bmp") -> Icons.Default.Image
                                ext in listOf("kt", "py", "js", "html", "css", "json", "xml", "sh") -> Icons.Default.Code
                                else -> Icons.Default.Description
                            }
                            FileThumbnail(
                                file = file,
                                isDir = item.isDir || isSelected,
                                fallbackIcon = iconVector,
                                fallbackTint = when {
                                    isSelected -> PrismTheme.NeonPink
                                    item.isDir -> PrismTheme.NeonPink
                                    ext == "pdf" -> PrismTheme.NeonPink
                                    ext in listOf("ttf", "otf") -> PrismTheme.NeonPurple
                                    ext == "apk" -> PrismTheme.NeonGreen
                                    else -> PrismTheme.NeonCyan
                                },
                                size = 64.dp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(file.name, style = MaterialTheme.typography.bodyMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(itemsList) { item ->
                    val file = item.file
                    val ext = file.extension.lowercase()
                    val isSelected = file in selectedFiles
                    var menuExpanded by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier.fillMaxWidth().combinedClickable(
                            onClick = {
                                if (isSelectionMode) {
                                    toggleSelection(file)
                                } else {
                                    when {
                                        item.isDir -> { isSearching = false; searchQuery = ""; currentDir = file }
                                        ext == "pdf" -> viewingPdfFile = file
                                        ext in listOf("ttf", "otf") -> viewingFontFile = file
                                        ext == "apk" -> scanningFile = file
                                        ext == "zip" -> viewingZipFile = file
                                        ext in listOf("mp4", "mkv", "avi", "webm", "3gp", "mov") -> playingVideoFile = file
                                        ext in listOf("mp3", "wav", "ogg", "m4a", "flac", "aac") -> playingAudioFile = file
                                        ext in listOf("jpg", "jpeg", "png", "webp", "bmp") -> viewingImageFile = file
                                        ext in listOf("txt", "md", "json", "xml", "log", "kt", "py", "js", "html", "css", "prop", "sh") -> editingCodeFile = file
                                        else -> FileOpener.openFile(context, file)
                                    }
                                }
                            },
                            onLongClick = { toggleSelection(file) }
                        ),
                        shape = PrismTheme.CardShape,
                        colors = if (isSelected) PrismTheme.elevatedCardColors() else PrismTheme.cardColors(),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = when {
                                isSelected -> PrismTheme.NeonPink
                                item.isDir -> PrismTheme.NeonPurple.copy(alpha = 0.4f)
                                else -> PrismTheme.NeonCyan.copy(alpha = 0.25f)
                            }
                        )
                    ) {
                        Row(modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            val iconVector = when {
                                isSelected -> Icons.Default.CheckCircle
                                item.isDir -> Icons.Default.Folder
                                ext == "pdf" -> Icons.Default.PictureAsPdf
                                ext in listOf("ttf", "otf") -> Icons.Default.FontDownload
                                ext == "apk" -> Icons.Default.Android
                                ext == "zip" -> Icons.Default.FolderZip
                                ext in listOf("mp4", "mkv", "avi", "webm", "3gp", "mov") -> Icons.Default.Movie
                                ext in listOf("mp3", "wav", "ogg", "m4a", "flac", "aac") -> Icons.Default.MusicNote
                                ext in listOf("jpg", "jpeg", "png", "webp", "bmp") -> Icons.Default.Image
                                ext in listOf("kt", "py", "js", "html", "css", "json", "xml", "sh") -> Icons.Default.Code
                                else -> Icons.Default.Description
                            }
                            FileThumbnail(
                                file = file,
                                isDir = item.isDir || isSelected,
                                fallbackIcon = iconVector,
                                fallbackTint = when {
                                    isSelected -> PrismTheme.NeonPink
                                    item.isDir -> PrismTheme.NeonPink
                                    ext == "pdf" -> PrismTheme.NeonPink
                                    ext in listOf("ttf", "otf") -> PrismTheme.NeonPurple
                                    ext == "apk" -> PrismTheme.NeonGreen
                                    ext == "zip" -> PrismTheme.NeonAmber
                                    ext in listOf("kt", "py", "js", "html", "css", "json", "xml", "sh") -> PrismTheme.NeonGreen
                                    else -> PrismTheme.NeonCyan
                                },
                                size = 38.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                val subInfo = when {
                                    item.isFromRoot -> "[ SİSTEM // ${if (item.isDir) "DIR" else "DOSYA"} ]"
                                    !item.isDir -> "[ ${file.length() / 1024} KB ]"
                                    else -> ""
                                }
                                if (subInfo.isNotEmpty()) Text(subInfo, style = MaterialTheme.typography.bodyMedium, color = PrismTheme.TextDim)
                            }
                            if (!isSelectionMode) {
                                Box {
                                    IconButton(onClick = { menuExpanded = true }) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "Seçenekler", tint = PrismTheme.TextDim)
                                    }
                                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                        if (!item.isDir) {
                                            DropdownMenuItem(
                                                text = { Text("Virüs Taraması (PrismShield)", color = PrismTheme.NeonCyan) },
                                                onClick = { menuExpanded = false; scanningFile = file }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("PrismStudio ile Aç", color = PrismTheme.NeonGreen) },
                                                onClick = { menuExpanded = false; editingCodeFile = file }
                                            )
                                        }
                                        if (ext == "zip") {
                                            DropdownMenuItem(
                                                text = { Text("İçeriği Görüntüle", color = PrismTheme.NeonAmber) },
                                                onClick = { menuExpanded = false; viewingZipFile = file }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Buraya Çıkar (Extract)", color = PrismTheme.NeonCyan) },
                                                onClick = {
                                                    menuExpanded = false
                                                    if (ZipManager.extractZip(file)) { refreshTrigger++; Toast.makeText(context, "Arşiv çıkarıldı!", Toast.LENGTH_SHORT).show() }
                                                    else Toast.makeText(context, "Arşiv açılamadı!", Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        } else {
                                            DropdownMenuItem(
                                                text = { Text("ZIP Sıkıştır") },
                                                onClick = {
                                                    menuExpanded = false
                                                    if (ZipManager.compressToZip(file)) { refreshTrigger++; Toast.makeText(context, "ZIP oluşturuldu!", Toast.LENGTH_SHORT).show() }
                                                    else Toast.makeText(context, "Sıkıştırma başarısız!", Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text("Kopyala") },
                                            onClick = { menuExpanded = false; ClipboardManager.copy(file); Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show() }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Kes (Taşı)") },
                                            onClick = { menuExpanded = false; ClipboardManager.cut(file); Toast.makeText(context, "Taşımak için seçildi", Toast.LENGTH_SHORT).show() }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Yeniden Adlandır") },
                                            onClick = { menuExpanded = false; renameInput = file.name; fileToRename = file }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Sil", color = PrismTheme.NeonPink) },
                                            onClick = {
                                                menuExpanded = false
                                                if (FileActions.deleteFile(file)) { refreshTrigger++; Toast.makeText(context, "Silindi", Toast.LENGTH_SHORT).show() }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showBulkDeleteDialog) {
        BulkDeleteDialog(
            selectedFiles = selectedFiles,
            onConfirmSuccess = {
                selectedFiles = emptySet()
                showBulkDeleteDialog = false
                refreshTrigger++
            },
            onDismiss = { showBulkDeleteDialog = false }
        )
    }

    scanningFile?.let { targetScan ->
        SecurityScanDialog(
            file = targetScan,
            onInstallApk = if (targetScan.extension.lowercase() == "apk") {
                { apk -> ApkInstaller.installApk(context, apk) }
            } else null,
            onDismiss = { scanningFile = null }
        )
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            containerColor = PrismTheme.CardBg,
            title = { Text("> YENİ KLASÖR", color = PrismTheme.NeonCyan) },
            text = { OutlinedTextField(value = folderNameInput, onValueChange = { folderNameInput = it }, placeholder = { Text("Klasör adı") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    if (FileActions.createFolder(currentDir, folderNameInput)) { refreshTrigger++; showNewFolderDialog = false }
                    else Toast.makeText(context, "Kaptan Klasör oluşturulamadı :(", Toast.LENGTH_SHORT).show()
                }) { Text("OLUŞTUR", color = PrismTheme.NeonCyan) }
            },
            dismissButton = { TextButton(onClick = { showNewFolderDialog = false }) { Text("İPTAL", color = PrismTheme.TextDim) } }
        )
    }

    fileToRename?.let { targetFile ->
        AlertDialog(
            onDismissRequest = { fileToRename = null },
            containerColor = PrismTheme.CardBg,
            title = { Text("> YENİDEN ADLANDIR", color = PrismTheme.NeonCyan) },
            text = { OutlinedTextField(value = renameInput, onValueChange = { renameInput = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    if (FileActions.renameFile(targetFile, renameInput)) { refreshTrigger++; fileToRename = null }
                    else Toast.makeText(context, "Kaptan İsim değiştirilemedi :(", Toast.LENGTH_SHORT).show()
                }) { Text("KAYDET", color = PrismTheme.NeonCyan) }
            },
            dismissButton = { TextButton(onClick = { fileToRename = null }) { Text("İPTAL", color = PrismTheme.TextDim) } }
        )
    }
}
