package uz.alimov.settingshelper.ui.screens.animations

import androidx.compose.ui.graphics.vector.ImageVector
import uz.alimov.settingshelper.model.AnimationScaleValue

data class AnimationScalesState(
    val hasPermission: Boolean = false,
    val windowScale: AnimationScaleValue = AnimationScaleValue.ONE,
    val transitionScale: AnimationScaleValue = AnimationScaleValue.ONE,
    val animatorScale: AnimationScaleValue = AnimationScaleValue.ONE
)

sealed interface AnimationScalesIntent {
    data object RefreshData : AnimationScalesIntent
    data class UpdateWindowScale(val scale: AnimationScaleValue) : AnimationScalesIntent
    data class UpdateTransitionScale(val scale: AnimationScaleValue) : AnimationScalesIntent
    data class UpdateAnimatorScale(val scale: AnimationScaleValue) : AnimationScalesIntent
    data class ApplyPreset(val preset: AnimationScaleValue, val label: String) : AnimationScalesIntent
}

sealed interface AnimationScalesEffect {
    data class ShowToast(
        val message: String,
        val isError: Boolean = false,
        val icon: ImageVector? = null
    ) : AnimationScalesEffect
}
