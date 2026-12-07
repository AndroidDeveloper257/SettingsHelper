package uz.alimov.settingshelper.model

import androidx.compose.ui.graphics.vector.ImageVector

data class AppToast(
    val message: String,
    val isError: Boolean = false,
    val icon: ImageVector? = null,
    val id: Long = System.currentTimeMillis()
)
