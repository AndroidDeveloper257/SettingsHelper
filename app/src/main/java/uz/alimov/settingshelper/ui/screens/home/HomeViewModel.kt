package uz.alimov.settingshelper.ui.screens.home

import android.provider.Settings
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
import uz.alimov.settingshelper.data.repository.TestingMenuRepository
import uz.alimov.settingshelper.model.LockScreenNotificationOption

class HomeViewModel(
    private val systemSettingsRepo: SystemSettingsRepository,
    private val testingMenuRepo: TestingMenuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeScreenState())
    val uiState: StateFlow<HomeScreenState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<HomeScreenEffect>()
    val effect: SharedFlow<HomeScreenEffect> = _effect.asSharedFlow()

    init {
        processIntent(HomeScreenIntent.RefreshData)
    }

    fun processIntent(intent: HomeScreenIntent) {
        when (intent) {
            HomeScreenIntent.RefreshData -> refreshData()
            HomeScreenIntent.ToggleNotificationsExpanded -> toggleNotificationsExpanded()
            is HomeScreenIntent.SelectNotificationOption -> selectNotificationOption(intent.option)
            HomeScreenIntent.LaunchTestingMenu -> launchTestingMenu()
        }
    }

    private fun refreshData() {
        val permissionGranted = systemSettingsRepo.hasWriteSecureSettingsPermission()
        val notifOption = systemSettingsRepo.getLockScreenNotificationOption()
        val wScale = systemSettingsRepo.getAnimationScale(Settings.Global.WINDOW_ANIMATION_SCALE)
        val tScale = systemSettingsRepo.getAnimationScale(Settings.Global.TRANSITION_ANIMATION_SCALE)
        val aScale = systemSettingsRepo.getAnimationScale(Settings.Global.ANIMATOR_DURATION_SCALE)

        _uiState.update {
            it.copy(
                hasPermission = permissionGranted,
                notificationOption = notifOption,
                windowScale = wScale,
                transitionScale = tScale,
                animatorScale = aScale
            )
        }
    }

    private fun toggleNotificationsExpanded() {
        _uiState.update {
            it.copy(isNotificationsCardExpanded = !it.isNotificationsCardExpanded)
        }
    }

    private fun selectNotificationOption(option: LockScreenNotificationOption) {
        if (_uiState.value.notificationOption == option) return

        val result = systemSettingsRepo.setLockScreenNotificationOption(option)
        if (result.isSuccess) {
            _uiState.update { it.copy(notificationOption = option) }
            emitEffect(HomeScreenEffect.ShowToast("Notification settings updated", isError = false))
        } else {
            refreshData()
            emitEffect(HomeScreenEffect.ShowToast("Permission denied. Grant WRITE_SECURE_SETTINGS via ADB.", isError = true))
        }
    }

    private fun launchTestingMenu() {
        val result = testingMenuRepo.launchTestingMenu()
        if (result.isFailure) {
            emitEffect(
                HomeScreenEffect.ShowToast(
                    message = "Unable to open Testing menu. Open Settings → About phone → Detailed info → tap Internal storage 5 times.",
                    isError = true
                )
            )
        }
    }

    private fun emitEffect(effect: HomeScreenEffect) {
        viewModelScope.launch {
            _effect.emit(effect)
        }
    }
}
