package uz.alimov.settingshelper.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import uz.alimov.settingshelper.model.AnimationScaleValue
import uz.alimov.settingshelper.model.LockScreenNotificationOption

fun checkWriteSecureSettingsPermission(context: Context): Boolean {
    return context.checkCallingOrSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
}

fun readCurrentLockScreenOption(context: Context): LockScreenNotificationOption {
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

fun applyLockScreenOption(context: Context, option: LockScreenNotificationOption): Boolean {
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
        true
    } catch (_: SecurityException) {
        false
    }
}

fun readAnimationScale(context: Context, key: String): AnimationScaleValue {
    val floatVal = try {
        Settings.Global.getFloat(context.contentResolver, key, 1.0f)
    } catch (_: Exception) {
        1.0f
    }
    return AnimationScaleValue.fromFloat(floatVal)
}

fun applyAnimationScale(context: Context, key: String, scaleValue: AnimationScaleValue): Boolean {
    return try {
        Settings.Global.putFloat(
            context.contentResolver,
            key,
            scaleValue.floatValue
        )
        true
    } catch (_: SecurityException) {
        false
    }
}

fun openSystemNotificationSettings(context: Context, onShowToast: (String, Boolean) -> Unit) {
    try {
        val intent = Intent("android.settings.ALL_APPS_NOTIFICATION_SETTINGS")
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            val intent = Intent("android.settings.APP_NOTIFICATION_SETTINGS").apply {
                putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent(Settings.ACTION_SETTINGS)
                context.startActivity(intent)
            } catch (_: Exception) {
                onShowToast("Unable to open system settings", true)
            }
        }
    }
}
