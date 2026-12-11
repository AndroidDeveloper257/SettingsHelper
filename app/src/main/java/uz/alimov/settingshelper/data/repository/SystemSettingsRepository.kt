package uz.alimov.settingshelper.data.repository

import uz.alimov.settingshelper.model.AnimationScaleValue
import uz.alimov.settingshelper.model.LockScreenNotificationOption

interface SystemSettingsRepository {
    fun hasWriteSecureSettingsPermission(): Boolean
    fun getLockScreenNotificationOption(): LockScreenNotificationOption
    fun setLockScreenNotificationOption(option: LockScreenNotificationOption): Result<Unit>
    fun getAnimationScale(key: String): AnimationScaleValue
    fun setAnimationScale(key: String, scaleValue: AnimationScaleValue): Result<Unit>
    fun setAllAnimationScales(scaleValue: AnimationScaleValue): Result<Unit>
    fun openSystemNotificationSettings(): Result<Unit>
}
