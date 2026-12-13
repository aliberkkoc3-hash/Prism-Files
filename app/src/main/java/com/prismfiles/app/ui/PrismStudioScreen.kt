package com.prismfiles.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismfiles.app.backend.MiniRootManager
import com.prismfiles.app.backend.SyntaxHighlighter
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrismStudioScreen(
    initialFile: File? = null,
    targetDir: File? = null,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val saveFolder = targetDir ?: initialFile?.parentFile ?: MiniRootManager.getMiniRootDir(context)

    var currentFile by remember { mutableStateOf(initialFile) }
    var codeState by remember {
        val initialText = try {
            initialFile?.readText() ?: "// PRISM STÜDYO v1.0\nfun main() {\n    println(\"Hello Prism!\")\n}\n"
        } catch (e: Exception) { "" }
        mutableStateOf(TextFieldValue(initialText))
    }

    var showSaveAsDialog by remember { mutableStateOf(false) }
    var fileNameInput by remember { mutableStateOf(initialFile?.name ?: "script.kt") }

    val lineCount = remember(codeState.text) { codeState.text.count { it == '\n' } + 1 }
    val symbols = listOf("{", "}", "(", ")", "[", "]", "=", ";", "\"", ":", "/", "<", ">", "    ")

    BackHandler { onClose() }

    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("> PRISM STÜDYO", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrismTheme.NeonCyan)
                        Text(currentFile?.name ?: "[ YENİ DOSYA - KAYDEDİLMEDİ ]", fontSize = 11.sp, color = PrismTheme.NeonPink)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Çık", tint = PrismTheme.NeonCyan)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val target = currentFile
                        if (target != null) {
                            try {
                                target.writeText(codeState.text)
                                Toast.makeText(context, "Kaptan Kayıt Ettim Yippi: ${target.name}", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Kaptan Kaydetme hatası!", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            showSaveAsDialog = true
                        }
                    }) { Icon(Icons.Default.Save, contentDescription = "Kaydet", tint = PrismTheme.NeonGreen) }

                    IconButton(onClick = { showSaveAsDialog = true }) {
                        Icon(Icons.Default.SaveAs, contentDescription = "Farklı Kaydet", tint = PrismTheme.NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        },
        bottomBar = {
            Surface(color = PrismTheme.CardBg, border = BorderStroke(1.dp, PrismTheme.NeonPurple.copy(alpha = 0.5f))) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    symbols.forEach { sym ->
                        OutlinedButton(
                            onClick = {
                                val text = codeState.text
                                val sel = codeState.selection
                                val newText = text.replaceRange(sel.start, sel.end, sym)
                                val newCursor = sel.start + sym.length
                                codeState = TextFieldValue(newText, TextRange(newCursor))
                            },
                            shape = PrismTheme.SmallShape,
                            border = BorderStroke(1.dp, PrismTheme.NeonCyan.copy(alpha = 0.4f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(if (sym == "    ") "TAB" else sym, color = PrismTheme.NeonCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(8.dp)
        ) {
            // Satır Numaraları Sütunu
            Column(
                modifier = Modifier
                    .background(PrismTheme.CardBg)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                for (i in 1..lineCount) {
                    Text(
                        text = i.toString(),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = PrismTheme.TextDim
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))

            // Sözdizimi Renklendirmeli Kod Alanı
            BasicTextField(
                value = codeState,
                onValueChange = { codeState = it },
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = PrismTheme.TextPrimary,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(PrismTheme.NeonCyan),
                visualTransformation = { annotated ->
                    TransformedText(SyntaxHighlighter.highlight(annotated.text), OffsetMapping.Identity)
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 400.dp)
                    .padding(vertical = 8.dp)
            )
        }
    }

    if (showSaveAsDialog) {
        AlertDialog(
            onDismissRequest = { showSaveAsDialog = false },
            containerColor = PrismTheme.CardBg,
            title = { Text("> DOSYAYI KAYDET", color = PrismTheme.NeonCyan) },
            text = {
                Column {
                    Text("Klasör: ${saveFolder.name}", fontSize = 11.sp, color = PrismTheme.TextDim)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fileNameInput,
                        onValueChange = { fileNameInput = it },
                        placeholder = { Text("dosya_adi.kt / .py / .txt") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cleanName = fileNameInput.trim()
                    if (cleanName.isNotEmpty()) {
                        try {
                            val newFile = File(saveFolder, cleanName)
                            newFile.writeText(codeState.text)
                            currentFile = newFile
                            showSaveAsDialog = false
                            Toast.makeText(context, "Kaptan Kayıt Ettim :D: $cleanName", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Kaptan Kaydedemedim :(", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) { Text("KAYDET", color = PrismTheme.NeonGreen) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveAsDialog = false }) { Text("İPTAL", color = PrismTheme.TextDim) }
            }
        )
    }
}
