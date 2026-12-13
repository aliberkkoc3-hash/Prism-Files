package com.prismfiles.app.backend

import android.content.res.AssetManager
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object FontLoader {

    fun getTypography(assetManager: AssetManager): Typography {
        val vcrFont = FontFamily(
            Font("vcr_osd_mono.ttf", assetManager, FontWeight.Normal)
        )

        return Typography(
            displayLarge = TextStyle(fontFamily = vcrFont, fontSize = 32.sp),
            headlineMedium = TextStyle(fontFamily = vcrFont, fontSize = 24.sp),
            titleLarge = TextStyle(fontFamily = vcrFont, fontSize = 20.sp),
            titleMedium = TextStyle(fontFamily = vcrFont, fontSize = 16.sp),
            bodyLarge = TextStyle(fontFamily = vcrFont, fontSize = 15.sp),
            bodyMedium = TextStyle(fontFamily = vcrFont, fontSize = 13.sp),
            labelLarge = TextStyle(fontFamily = vcrFont, fontSize = 14.sp)
        )
    }
}
