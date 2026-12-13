package com.prismfiles.app.ui.toasts

import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.prismfiles.app.backend.FileActions
import com.prismfiles.app.ui.PrismTheme
import java.io.File

@Composable
fun BulkDeleteDialog(
    selectedFiles: Set<File>,
    onConfirmSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PrismTheme.CardBg,
        title = { Text("> TOPLU SİLME", color = PrismTheme.NeonPink) },
        text = { Text("Kaptan Seçilen ${selectedFiles.size} öğeyi kalıcı olarak silmek istiyor musun?", color = Color.White) },
        confirmButton = {
            TextButton(onClick = {
                var deletedCount = 0
                selectedFiles.forEach { target ->
                    if (FileActions.deleteFile(target)) deletedCount++
                }
                Toast.makeText(context, "Kaptan $deletedCount öğe sildim!", Toast.LENGTH_SHORT).show()
                onConfirmSuccess()
            }) {
                Text("HEPSİNİ SİL", color = PrismTheme.NeonPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İPTAL", color = PrismTheme.TextDim)
            }
        }
    )
}
