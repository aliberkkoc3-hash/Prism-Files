package com.prismfiles.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen(file: File, onClose: () -> Unit) {
    val context = LocalContext.current
    var content by remember { mutableStateOf(try { file.readText() } catch (e: Exception) { "" }) }

    BackHandler { onClose() }

    Scaffold(
        containerColor = PrismTheme.BgDark,
        topBar = {
            TopAppBar(
                title = { Text("> ${file.name}", fontWeight = FontWeight.Bold, color = PrismTheme.NeonCyan) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = PrismTheme.NeonCyan)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        try {
                            file.writeText(content)
                            Toast.makeText(context, "Kaptan Kayıt Ettim Yippi!", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Kaptan Kaydetme hatası var!", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Kaydet", tint = PrismTheme.NeonPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrismTheme.CardBg)
            )
        }
    ) { padding ->
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
            shape = PrismTheme.CardShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrismTheme.NeonCyan,
                unfocusedBorderColor = PrismTheme.NeonPurple.copy(alpha = 0.4f),
                focusedContainerColor = PrismTheme.CardBg,
                unfocusedContainerColor = PrismTheme.CardBg,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}
