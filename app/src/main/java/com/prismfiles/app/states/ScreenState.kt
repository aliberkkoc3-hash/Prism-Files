package com.prismfiles.app.states

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen {
    Loading,
    Info,
    MainMenu,
    Explorer,
    Studio,
    Credits
}

enum class SortOption(val label: String) {
    NAME_ASC("İsim (A - Z)"),
    NAME_DESC("İsim (Z - A)"),
    SIZE_DESC("Boyut (Büyükten Küçüğe)"),
    DATE_DESC("Tarih (En Yeni)")
}

data class CategoryItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val folderName: String
)
