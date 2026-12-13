package com.prismfiles.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EmptyFolderView(
    isRestricted: Boolean = false,
    message: String = "[ KLASÖR BOŞ ]",
    subMessage: String = "Kaptan Burada Hiç Bir Şey Bulamadım :("
) {
    val activeColor = if (isRestricted) PrismTheme.NeonPink else PrismTheme.NeonPurple
    val titleColor = if (isRestricted) PrismTheme.NeonPink else PrismTheme.NeonCyan
    val iconVector = if (isRestricted) Icons.Default.Lock else Icons.Default.FolderOff

    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(PrismTheme.CardShape)
                .border(1.5.dp, activeColor.copy(alpha = 0.6f), PrismTheme.CardShape)
                .padding(horizontal = 28.dp, vertical = 32.dp)
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = activeColor,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subMessage,
                fontSize = 13.sp,
                color = PrismTheme.TextDim
            )
        }
    }
}
