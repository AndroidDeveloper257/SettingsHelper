package uz.alimov.settingshelper.ui.screens.home

import androidx.compose.ui.graphics.vector.ImageVector
import uz.alimov.settingshelper.model.AnimationScaleValue
import uz.alimov.settingshelper.model.LockScreenNotificationOption

data class HomeScreenState(
    val hasPermission: Boolean = false,
    val isNotificationsCardExpanded: Boolean = false,
    val notificationOption: LockScreenNotificationOption = LockScreenNotificationOption.SHOW_ALL,
    val windowScale: AnimationScaleValue = AnimationScaleValue.ONE,
    val transitionScale: AnimationScaleValue = AnimationScaleValue.ONE,
    val animatorScale: AnimationScaleValue = AnimationScaleValue.ONE
)

sealed interface HomeScreenIntent {
    data object RefreshData : HomeScreenIntent
    data object ToggleNotificationsExpanded : HomeScreenIntent
    data class SelectNotificationOption(val option: LockScreenNotificationOption) : HomeScreenIntent
    data object LaunchTestingMenu : HomeScreenIntent
}

sealed interface HomeScreenEffect {
    data class ShowToast(
        val message: String,
        val isError: Boolean = false,
        val icon: ImageVector? = null
    ) : HomeScreenEffect
}
