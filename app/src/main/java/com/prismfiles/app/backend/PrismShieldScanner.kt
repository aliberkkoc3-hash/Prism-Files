package com.prismfiles.app.backend

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.util.zip.ZipFile

data class ScanReport(
    val fileName: String,
    val riskScore: Int,
    val statusLabel: String,
    val sha256: String,
    val findings: List<String>
)

object PrismShieldScanner {

    private val highRiskPermissions = mapOf(
        "android.permission.READ_SMS" to "SMS mesajlarını okuyabilir (Banka/2FA hırsızlığı)",
        "android.permission.RECEIVE_SMS" to "Gelen SMS'leri gizlice yakalayabilir",
        "android.permission.SEND_SMS" to "İzinsiz ücretli SMS gönderebilir",
        "android.permission.BIND_ACCESSIBILITY_SERVICE" to "Erişilebilirlik yetkisi (Ekranı izleyip otomatik tıklama yapabilir)",
        "android.permission.SYSTEM_ALERT_WINDOW" to "Diğer uygulamaların üzerine sahte giriş ekranı (Overlay) çizebilir",
        "android.permission.REQUEST_INSTALL_PACKAGES" to "Arka planda gizlice başka APK yükleyebilir (Dropper)",
        "android.permission.RECORD_AUDIO" to "Ortam sesini gizlice kaydedebilir",
        "android.permission.CAMERA" to "Kameraya erişim istiyor",
        "android.permission.READ_CONTACTS" to "Kişi rehberinizi okuyabilir",
        "android.permission.READ_CALL_LOG" to "Arama geçmişinizi okuyabilir",
        "android.permission.MANAGE_EXTERNAL_STORAGE" to "Tüm cihaz depolamasına tam erişim istiyor"
    )

    private val suspiciousDexStrings = mapOf(
        "dalvik/system/DexClassLoader" to "Dinamik dış kod yükleyici (DexClassLoader) tespit edildi",
        "dalvik/system/PathClassLoader" to "Dinamik sınıf enjeksiyonu şüphesi",
        "java/lang/Runtime;->exec" to "Sistem kabuk komutu (Runtime.exec) çalıştırıyor",
        "android/telephony/SmsManager" to "Doğrudan SMS gönderme API'si kullanıyor",
        "accessibilityservice/AccessibilityService" to "Erişilebilirlik servisi kontrol kodu içeriyor",
        "javax/crypto/Cipher" to "Şifreli veri yükü (Payload Encryption) barındırıyor",
        "/system/bin/su" to "Root yetkisi yükseltme (su) girişimi içeriyor"
    )

    suspend fun scanFile(context: Context, file: File): ScanReport = withContext(Dispatchers.IO) {
        val findings = mutableListOf<String>()
        var score = 0
        val nameLower = file.name.lowercase()
        val ext = file.extension.lowercase()

        if (!file.exists() || file.isDirectory) {
            return@withContext ScanReport(file.name, 0, "KLASÖR", "-", listOf("Klasör taraması tamamlandı."))
        }

        // KATMAN 1: Çift Uzantı & Gizli Karakter (Spoofing) Kontrolü
        if (nameLower.contains("\u202E") || nameLower.contains("\u200F")) {
            score += 80
            findings.add("KRİTİK: Unicode RTL karakter hilesi! Dosya uzantısı ters çevrilerek gizlenmiş.")
        }
        val parts = nameLower.split(".")
        if (parts.size >= 3) {
            val decoyExt = parts[parts.size - 2]
            if (decoyExt in listOf("jpg", "jpeg", "png", "pdf", "doc", "mp3", "mp4", "txt") && ext in listOf("apk", "sh", "exe", "dex", "bin")) {
                score += 65
                findings.add("KRİTİK: Çift uzantı kandırmacası (.$decoyExt.$ext)! Masum belge gibi gizlenmiş çalıştırılabilir dosya.")
            }
        }

        // KATMAN 2: Magic Bytes (Dosya Başlığı) Kontrolü
        val header = readHeaderBytes(file, 8)
        if (header.size >= 4) {
            val isElf = header[0] == 0x7F.toByte() && header[1] == 'E'.code.toByte() && header[2] == 'L'.code.toByte() && header[3] == 'F'.code.toByte()
            val isDex = header[0] == 'd'.code.toByte() && header[1] == 'e'.code.toByte() && header[2] == 'x'.code.toByte()
            val isMz = header[0] == 'M'.code.toByte() && header[1] == 'Z'.code.toByte()
            val isZip = header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()

            if ((isElf || isDex || isMz) && ext !in listOf("so", "dex", "bin")) {
                score += 80
                findings.add("KRİTİK: Dosya başlığı sahteciliği! İçeride çalıştırılabilir makine kodu (ELF/DEX) tespit edildi.")
            }
            if (isZip && ext in listOf("jpg", "jpeg", "png", "mp3", "mp4", "pdf")) {
                score += 55
                findings.add("YÜKSEK RİSK: Medya dosyası içine gizlenmiş sıkıştırılmış arşiv (Steganografi/Dropper)!")
            }
        }

        // KATMAN 3: APK Derin İzin, Sertifika ve İçerik Analizi
        if (ext == "apk") {
            try {
                val pm = context.packageManager
                val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    PackageManager.GET_PERMISSIONS or PackageManager.GET_SIGNING_CERTIFICATES
                } else {
                    @Suppress("DEPRECATION")
                    PackageManager.GET_PERMISSIONS or PackageManager.GET_SIGNATURES
                }

                val pkgInfo = pm.getPackageArchiveInfo(file.absolutePath, flags)
                if (pkgInfo == null) {
                    score += 50
                    findings.add("KRİTİK: APK Manifest yapısı okunamıyor (Kasıtlı bozulmuş veya gizlenmiş paket).")
                } else {
                    val reqPerms = pkgInfo.requestedPermissions ?: emptyArray()
                    var dangerousCount = 0
                    for (perm in reqPerms) {
                        highRiskPermissions[perm]?.let { desc ->
                            dangerousCount++
                            findings.add("YÜKSEK RİSK İZNİ: $desc")
                        }
                    }
                    // Tehlikeli izin kombinasyonu (Örn: SMS + Erişilebilirlik veya İnternet + APK Yükleme)
                    if ("android.permission.BIND_ACCESSIBILITY_SERVICE" in reqPerms && "android.permission.SYSTEM_ALERT_WINDOW" in reqPerms) {
                        score += 40
                        findings.add("KRİTİK KOMBİNASYON: Bankacılık Truva Atı (Banker Trojan) davranış profili tespit edildi!")
                    }
                    score += (dangerousCount * 16).coerceAtMost(85)
                }

                // APK içindeki gizli dosyaları ve classes.dex bytecode dizelerini tara
                ZipFile(file).use { zf ->
                    var dexCount = 0
                    var hiddenPayloadFound = false
                    var suspiciousApiHits = 0

                    val entries = zf.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        val entryName = entry.name.lowercase()

                        if (entryName.endsWith(".dex")) dexCount++

                        // assets/ veya res/ içine gizlenmiş çalıştırılabilir dosyalar
                        if ((entryName.startsWith("assets/") || entryName.startsWith("res/")) &&
                            (entryName.endsWith(".dex") || entryName.endsWith(".apk") || entryName.endsWith(".so") || entryName.endsWith(".jar"))
                        ) {
                            if (!hiddenPayloadFound) {
                                hiddenPayloadFound = true
                                score += 60
                                findings.add("KRİTİK: APK kaynakları (${entry.name}) içine gizlenmiş ikincil çalıştırılabilir yük tespit edildi!")
                            }
                        }

                        // İlk 4 MB içindeki classes.dex bytecode imzalarını tara
                        if (entryName == "classes.dex" && entry.size < 6 * 1024 * 1024) {
                            val dexBytes = zf.getInputStream(entry).readBytes()
                            val dexContent = String(dexBytes, Charsets.ISO_8859_1)
                            for ((sig, desc) in suspiciousDexStrings) {
                                if (dexContent.contains(sig)) {
                                    suspiciousApiHits++
                                    if (suspiciousApiHits <= 4) {
                                        findings.add("ŞÜPHELİ BYTECODE: $desc")
                                    }
                                }
                            }
                        }
                    }
                    if (suspiciousApiHits > 0) {
                        score += (suspiciousApiHits * 12).coerceAtMost(45)
                    }
                }
            } catch (e: Exception) {
                score += 35
                findings.add("UYARI: Arşiv derin analizi sırasında şifreli/bozuk yapıya rastlandı.")
            }
        }

        // KATMAN 4: Kod ve Betik Dosyalarında Zararlı Komut Analizi
        if (ext in listOf("sh", "py", "js", "html", "kt", "txt", "xml", "json", "prop")) {
            try {
                // Büyük dosya bypass'ını önlemek için ilk 1 MB'ı oku
                val text = FileInputStream(file).use { fis ->
                    val buf = ByteArray(1024 * 1024)
                    val read = fis.read(buf)
                    if (read > 0) String(buf, 0, read, Charsets.UTF_8) else ""
                }
                val patterns = listOf(
                    Regex("rm\\s+-rf\\s+/") to "Sistem dizinlerini silme komutu (rm -rf) tespit edildi!",
                    Regex("(curl|wget).*\\|\\s*(sh|bash)") to "İnternetten doğrudan kabuk kodu çalıştırma komutu!",
                    Regex("su\\s+-c") to "Root yetkisi yükseltme çağrısı içeriyor.",
                    Regex("eval\\s*\\(") to "Dinamik şifreli kod çalıştırma (eval) tespit edildi.",
                    Regex("base64\\s+-d") to "Base64 ile gizlenmiş yük (payload) çözme komutu.",
                    Regex("chmod\\s+777") to "Dosya sistem izinlerini tamamen açma (chmod 777) komutu."
                )
                for ((regex, msg) in patterns) {
                    if (regex.containsMatchIn(text)) {
                        score += 35
                        findings.add("ŞÜPHELİ KOD: $msg")
                    }
                }
            } catch (_: Exception) {}
        }

        // KATMAN 5: Kriptografik SHA-256 Parmak İzi
        val sha256 = calculateSha256(file)
        val finalScore = score.coerceIn(0, 100)

        if (findings.isEmpty()) {
            findings.add("TEMİZ: Başlık, çift uzantı, bytecode ve izin analizlerinden başarıyla geçti.")
        }

        val status = when {
            finalScore >= 60 -> "TEHLİKELİ // KRİTİK RİSK"
            finalScore >= 25 -> "ŞÜPHELİ // DİKKAT"
            else -> "GÜVENLİ // TEMİZ"
        }

        ScanReport(
            fileName = file.name,
            riskScore = finalScore,
            statusLabel = status,
            sha256 = sha256,
            findings = findings
        )
    }

    private fun readHeaderBytes(file: File, count: Int): ByteArray {
        return try {
            FileInputStream(file).use { fis ->
                val buffer = ByteArray(count)
                val read = fis.read(buffer)
                if (read > 0) buffer.copyOf(read) else ByteArray(0)
            }
        } catch (e: Exception) {
            ByteArray(0)
        }
    }

    private fun calculateSha256(file: File): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(file).use { fis ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                while (fis.read(buffer).also { bytesRead = it } != -1) {
                    digest.update(buffer, 0, bytesRead)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "HESAPLANAMADI"
        }
    }
}

