package com.prismfiles.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismfiles.app.backend.FontLoader
import com.prismfiles.app.ui.PrismTheme

class CrashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val report = intent.getStringExtra("CRASH_REPORT") ?: "Bilinmeyen sistem hatası oluştu."

        setContent {
            MaterialTheme(
                colorScheme = PrismTheme.ColorScheme,
                typography = FontLoader.getTypography(assets)
            ) {
                CrashScreen(
                    report = report,
                    onRestart = {
                        val restartIntent = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        }
                        startActivity(restartIntent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun CrashScreen(report: String, onRestart: () -> Unit) {
    val context = LocalContext.current

    Surface(modifier = Modifier.fillMaxSize(), color = PrismTheme.BgDark) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.BugReport, contentDescription = null, tint = PrismTheme.NeonPink, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("> SİSTEM ÇÖKTÜ // HATA", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrismTheme.NeonPink)
                    Text("[ RAPOR MINI_ROOT/crash_logs İÇİNE KAYDEDİLDİ ]", fontSize = 11.sp, color = PrismTheme.NeonCyan)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(PrismTheme.CardShape)
                    .background(PrismTheme.CardBg)
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(text = report, fontSize = 11.sp, color = PrismTheme.TextPrimary, lineHeight = 16.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("PrismCrashReport", report))
                        Toast.makeText(context, "Hata raporu kopyalandı!", Toast.LENGTH_SHORT).show()
                    },
                    shape = PrismTheme.SmallShape,
                    border = BorderStroke(1.5.dp, PrismTheme.NeonCyan),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = PrismTheme.NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("KOPYALA", color = PrismTheme.NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = onRestart,
                    shape = PrismTheme.SmallShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.NeonPurple),
                    modifier = Modifier.weight(1.2f).height(48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("YENİDEN BAŞLAT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
