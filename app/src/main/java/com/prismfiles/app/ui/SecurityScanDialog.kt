package com.prismfiles.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.prismfiles.app.backend.PrismShieldScanner
import com.prismfiles.app.backend.ScanReport
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun SecurityScanDialog(
    file: File,
    onInstallApk: ((File) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var report by remember { mutableStateOf<ScanReport?>(null) }

    LaunchedEffect(file) {
        delay(650) // Siber radar animasyonunun net görünmesi için kısa tarama efekti
        report = PrismShieldScanner.scanFile(context, file)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val outerAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "outer"
    )
    val innerAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "inner"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = PrismTheme.CardShape,
            color = PrismTheme.CardBg,
            border = PrismTheme.GlowBorder
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Üst Başlık Çubuğu
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(PrismTheme.SmallShape)
                            .background(PrismTheme.NeonCyan.copy(alpha = 0.15f))
                            .border(1.dp, PrismTheme.NeonCyan.copy(alpha = 0.5f), PrismTheme.SmallShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = PrismTheme.NeonCyan, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("> PRISM KALKAN // ENGINE", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrismTheme.NeonCyan)
                        Text(file.name, fontSize = 11.sp, color = PrismTheme.TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = PrismTheme.TextDim, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                val res = report
                if (res == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(PrismTheme.CardShape)
                            .background(PrismTheme.BgDark)
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize().rotate(outerAngle)) {
                                drawArc(PrismTheme.NeonCyan, 0f, 240f, false, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                            }
                            Canvas(modifier = Modifier.size(58.dp).rotate(innerAngle)) {
                                drawArc(PrismTheme.NeonPink, 45f, 220f, false, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                            }
                            Icon(Icons.Default.Security, contentDescription = null, tint = PrismTheme.NeonPurple, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("[ KAPTAN DERİN ANALİZ ÇALIŞIYOR ]", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrismTheme.NeonCyan)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Header • Permissions • Signatures", fontSize = 11.sp, color = PrismTheme.TextDim)
                    }
                } else {
                    val statusColor = when {
                        res.riskScore >= 60 -> PrismTheme.NeonPink
                        res.riskScore >= 25 -> PrismTheme.NeonAmber
                        else -> PrismTheme.NeonGreen
                    }
                    val statusIcon = when {
                        res.riskScore >= 60 -> Icons.Default.Dangerous
                        res.riskScore >= 25 -> Icons.Default.Warning
                        else -> Icons.Default.VerifiedUser
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 390.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = PrismTheme.BgDark,
                            shape = PrismTheme.CardShape,
                            border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(statusColor.copy(alpha = 0.15f), style = Stroke(5.dp.toPx()))
                                        drawArc(
                                            color = statusColor,
                                            startAngle = -90f,
                                            sweepAngle = (res.riskScore / 100f) * 360f,
                                            useCenter = false,
                                            style = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Text("${res.riskScore}%", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = statusColor)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("DURUM RAPORU", fontSize = 10.sp, color = PrismTheme.TextDim)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(res.statusLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = statusColor)
                                }
                            }
                        }
                        Text("// KAPTAN TESPİT ETTİĞİM BULGULAR (${res.findings.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrismTheme.NeonCyan)
                        res.findings.forEach { finding ->
                            val isDanger = finding.startsWith("KRİTİK") || finding.startsWith("YÜKSEK") || finding.startsWith("ŞÜPHELİ")
                            val itemColor = if (isDanger) PrismTheme.NeonPink else PrismTheme.NeonGreen
                            Surface(
                                color = itemColor.copy(alpha = 0.08f),
                                shape = PrismTheme.SmallShape,
                                border = BorderStroke(1.dp, itemColor.copy(alpha = 0.35f))
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = if (isDanger) Icons.Default.ErrorOutline else Icons.Default.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = itemColor,
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(finding, fontSize = 11.sp, color = PrismTheme.TextPrimary, lineHeight = 15.sp)
                                }
                            }
                        }

                        Surface(
                            color = PrismTheme.BgDark,
                            shape = PrismTheme.SmallShape,
                            border = BorderStroke(1.dp, PrismTheme.NeonPurple.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Fingerprint, contentDescription = null, tint = PrismTheme.NeonPurple, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("SHA-256 HASH", fontSize = 9.sp, color = PrismTheme.TextDim)
                                    Text(res.sha256.take(22) + "...", fontSize = 11.sp, color = PrismTheme.NeonCyan)
                                }
                                TextButton(onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(ClipData.newPlainText("SHA256", res.sha256))
                                    Toast.makeText(context, "Kaptan SHA-256 kopyaladım!", Toast.LENGTH_SHORT).show()
                                }) { Text("KOPYALA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrismTheme.NeonPink) }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = PrismTheme.SmallShape,
                            border = BorderStroke(1.dp, PrismTheme.TextDim.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) { Text("KAPAT", color = PrismTheme.TextDim, fontWeight = FontWeight.Bold, fontSize = 12.sp) }

                        if (onInstallApk != null) {
                            val isHighRisk = res.riskScore >= 60
                            Button(
                                onClick = { onDismiss(); onInstallApk(file) },
                                shape = PrismTheme.SmallShape,
                                colors = ButtonDefaults.buttonColors(containerColor = if (isHighRisk) PrismTheme.NeonPink else PrismTheme.NeonGreen),
                                modifier = Modifier.weight(1.4f).height(44.dp)
                            ) {
                                Icon(Icons.Default.InstallMobile, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isHighRisk) "KAPTAN EMİN MİSİN?" else "GÜVENLİ // YÜKLE",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
