package uz.alimov.settingshelper.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri

class TestingMenuRepositoryImpl(
    private val context: Context
) : TestingMenuRepository {

    override fun launchTestingMenu(): Result<Unit> {
        // Strategy 1: Explicit component launch with ACTION_MAIN
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(TESTING_PACKAGE, TESTING_CLASS)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return Result.success(Unit)
        } catch (_: Exception) {}

        // Strategy 2: SubSettings with fragment extra
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(TESTING_PACKAGE, SUB_SETTINGS_CLASS)
                putExtra(":settings:show_fragment", TESTING_FRAGMENT)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return Result.success(Unit)
        } catch (_: Exception) {}

        // Strategy 3: Secret code broadcast
        try {
            val intent = Intent(SECRET_CODE_ACTION, Uri.parse(SECRET_CODE_URI)).apply {
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            }
            context.sendBroadcast(intent)
            return Result.success(Unit)
        } catch (_: Exception) {}

        return Result.failure(IllegalStateException("Unable to open Testing menu."))
    }

    companion object {
        private const val TESTING_PACKAGE = "com.android.settings"
        private const val TESTING_CLASS = "com.android.settings.Settings\$TestingSettingsActivity"
        private const val SUB_SETTINGS_CLASS = "com.android.settings.SubSettings"
        private const val TESTING_FRAGMENT = "com.android.settings.TestingSettings"
        private const val SECRET_CODE_ACTION = "android.provider.Telephony.SECRET_CODE"
        private const val SECRET_CODE_URI = "android_secret_code://4636"
    }
}
