package uz.alimov.settingshelper.ui.screens.animations

import android.provider.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.alimov.settingshelper.data.repository.SystemSettingsRepository
import uz.alimov.settingshelper.model.AnimationScaleValue

class AnimationScalesViewModel(
    private val systemSettingsRepo: SystemSettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimationScalesState())
    val uiState: StateFlow<AnimationScalesState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<AnimationScalesEffect>()
    val effect: SharedFlow<AnimationScalesEffect> = _effect.asSharedFlow()

    init {
        processIntent(AnimationScalesIntent.RefreshData)
    }

    fun processIntent(intent: AnimationScalesIntent) {
        when (intent) {
            AnimationScalesIntent.RefreshData -> refreshData()
            is AnimationScalesIntent.UpdateWindowScale -> updateWindowScale(intent.scale)
            is AnimationScalesIntent.UpdateTransitionScale -> updateTransitionScale(intent.scale)
            is AnimationScalesIntent.UpdateAnimatorScale -> updateAnimatorScale(intent.scale)
            is AnimationScalesIntent.ApplyPreset -> applyPreset(intent.preset, intent.label)
        }
    }

    private fun refreshData() {
        val permissionGranted = systemSettingsRepo.hasWriteSecureSettingsPermission()
        val wScale = systemSettingsRepo.getAnimationScale(Settings.Global.WINDOW_ANIMATION_SCALE)
        val tScale = systemSettingsRepo.getAnimationScale(Settings.Global.TRANSITION_ANIMATION_SCALE)
        val aScale = systemSettingsRepo.getAnimationScale(Settings.Global.ANIMATOR_DURATION_SCALE)

        _uiState.update {
            it.copy(
                hasPermission = permissionGranted,
                windowScale = wScale,
                transitionScale = tScale,
                animatorScale = aScale
            )
        }
    }

    private fun updateWindowScale(scale: AnimationScaleValue) {
        if (_uiState.value.windowScale == scale) return
        val result = systemSettingsRepo.setAnimationScale(Settings.Global.WINDOW_ANIMATION_SCALE, scale)
        if (result.isSuccess) {
            _uiState.update { it.copy(windowScale = scale) }
            emitEffect(AnimationScalesEffect.ShowToast("Animation scale updated to ${scale.label}", isError = false))
        } else {
            refreshData()
            emitEffect(AnimationScalesEffect.ShowToast("Permission denied. Grant WRITE_SECURE_SETTINGS via ADB.", isError = true))
        }
    }

    private fun updateTransitionScale(scale: AnimationScaleValue) {
        if (_uiState.value.transitionScale == scale) return
        val result = systemSettingsRepo.setAnimationScale(Settings.Global.TRANSITION_ANIMATION_SCALE, scale)
        if (result.isSuccess) {
            _uiState.update { it.copy(transitionScale = scale) }
            emitEffect(AnimationScalesEffect.ShowToast("Animation scale updated to ${scale.label}", isError = false))
        } else {
            refreshData()
            emitEffect(AnimationScalesEffect.ShowToast("Permission denied. Grant WRITE_SECURE_SETTINGS via ADB.", isError = true))
        }
    }

    private fun updateAnimatorScale(scale: AnimationScaleValue) {
        if (_uiState.value.animatorScale == scale) return
        val result = systemSettingsRepo.setAnimationScale(Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        if (result.isSuccess) {
            _uiState.update { it.copy(animatorScale = scale) }
            emitEffect(AnimationScalesEffect.ShowToast("Animation scale updated to ${scale.label}", isError = false))
        } else {
            refreshData()
            emitEffect(AnimationScalesEffect.ShowToast("Permission denied. Grant WRITE_SECURE_SETTINGS via ADB.", isError = true))
        }
    }

    private fun applyPreset(presetVal: AnimationScaleValue, label: String) {
        val current = _uiState.value
        if (current.windowScale == presetVal && current.transitionScale == presetVal && current.animatorScale == presetVal) return

        val result = systemSettingsRepo.setAllAnimationScales(presetVal)
        if (result.isSuccess) {
            refreshData()
            emitEffect(AnimationScalesEffect.ShowToast("Preset applied: $label", isError = false, icon = Icons.Default.Bolt))
        } else {
            refreshData()
            emitEffect(AnimationScalesEffect.ShowToast("Permission denied. Grant WRITE_SECURE_SETTINGS via ADB.", isError = true))
        }
    }

    private fun emitEffect(effect: AnimationScalesEffect) {
        viewModelScope.launch {
            _effect.emit(effect)
        }
    }
}
