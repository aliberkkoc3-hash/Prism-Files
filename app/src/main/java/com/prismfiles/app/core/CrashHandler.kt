package com.prismfiles.app.core

import android.content.Context
import android.content.Intent
import android.os.Build
import com.prismfiles.app.CrashActivity
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CrashHandler(private val context: Context) : Thread.UncaughtExceptionHandler {
    private val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        try {
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            val stackTrace = sw.toString()

            val report = buildString {
                appendLine("=== PRISM FILES CRASH REPORT ===")
                appendLine("Tarih: ${SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date())}")
                appendLine("Cihaz: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})")
                appendLine("Thread: ${thread.name}")
                appendLine("--------------------------------")
                appendLine(stackTrace)
            }

            // Raporu MiniRoot/crash_logs içine kaydet
            val logDir = File(context.filesDir, "PrismMiniRoot/crash_logs")
            if (!logDir.exists()) logDir.mkdirs()
            val logFile = File(logDir, "crash_${System.currentTimeMillis()}.log")
            logFile.writeText(report)

            // Özel CrashActivity ekranını başlat
            val intent = Intent(context, CrashActivity::class.java).apply {
                putExtra("CRASH_REPORT", report)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            context.startActivity(intent)

            android.os.Process.killProcess(android.os.Process.myPid())
            System.exit(10)
        } catch (e: Exception) {
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        fun install(context: Context) {
            Thread.setDefaultUncaughtExceptionHandler(CrashHandler(context.applicationContext))
        }
    }
}
