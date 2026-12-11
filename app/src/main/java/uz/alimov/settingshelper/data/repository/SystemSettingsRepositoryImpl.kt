package uz.alimov.settingshelper.data.repository

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import uz.alimov.settingshelper.model.AnimationScaleValue
import uz.alimov.settingshelper.model.LockScreenNotificationOption

class SystemSettingsRepositoryImpl(
    private val context: Context
) : SystemSettingsRepository {

    override fun hasWriteSecureSettingsPermission(): Boolean {
        return context.checkCallingOrSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
    }

    override fun getLockScreenNotificationOption(): LockScreenNotificationOption {
        val showNotifications = Settings.Secure.getInt(
            context.contentResolver,
            "lock_screen_show_notifications",
            1
        )
        val allowPrivateNotifications = Settings.Secure.getInt(
            context.contentResolver,
            "lock_screen_allow_private_notifications",
            1
        )

        return when {
            showNotifications == 0 -> LockScreenNotificationOption.HIDE_ALL
            allowPrivateNotifications == 1 -> LockScreenNotificationOption.SHOW_ALL
            else -> LockScreenNotificationOption.HIDE_CONTENT
        }
    }

    override fun setLockScreenNotificationOption(option: LockScreenNotificationOption): Result<Unit> {
        val (showNotifs, allowPrivate) = when (option) {
            LockScreenNotificationOption.SHOW_ALL -> Pair(1, 1)
            LockScreenNotificationOption.HIDE_CONTENT -> Pair(1, 0)
            LockScreenNotificationOption.HIDE_ALL -> Pair(0, 0)
        }

        return try {
            Settings.Secure.putInt(
                context.contentResolver,
                "lock_screen_show_notifications",
                showNotifs
            )
            Settings.Secure.putInt(
                context.contentResolver,
                "lock_screen_allow_private_notifications",
                allowPrivate
            )
            Result.success(Unit)
        } catch (e: SecurityException) {
            Result.failure(e)
        }
    }

    override fun getAnimationScale(key: String): AnimationScaleValue {
        val floatVal = try {
            Settings.Global.getFloat(context.contentResolver, key, 1.0f)
        } catch (_: Exception) {
            1.0f
        }
        return AnimationScaleValue.fromFloat(floatVal)
    }

    override fun setAnimationScale(key: String, scaleValue: AnimationScaleValue): Result<Unit> {
        return try {
            Settings.Global.putFloat(
                context.contentResolver,
                key,
                scaleValue.floatValue
            )
            Result.success(Unit)
        } catch (e: SecurityException) {
            Result.failure(e)
        }
    }

    override fun setAllAnimationScales(scaleValue: AnimationScaleValue): Result<Unit> {
        val wOk = setAnimationScale(Settings.Global.WINDOW_ANIMATION_SCALE, scaleValue)
        val tOk = setAnimationScale(Settings.Global.TRANSITION_ANIMATION_SCALE, scaleValue)
        val aOk = setAnimationScale(Settings.Global.ANIMATOR_DURATION_SCALE, scaleValue)

        return if (wOk.isSuccess && tOk.isSuccess && aOk.isSuccess) {
            Result.success(Unit)
        } else {
            Result.failure(SecurityException("Permission denied for setting animation scales"))
        }
    }

    override fun openSystemNotificationSettings(): Result<Unit> {
        return try {
            val intent = Intent("android.settings.ALL_APPS_NOTIFICATION_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (_: Exception) {
            try {
                val intent = Intent("android.settings.APP_NOTIFICATION_SETTINGS").apply {
                    putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                Result.success(Unit)
            } catch (_: Exception) {
                try {
                    val intent = Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    Result.success(Unit)
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
    }
}
