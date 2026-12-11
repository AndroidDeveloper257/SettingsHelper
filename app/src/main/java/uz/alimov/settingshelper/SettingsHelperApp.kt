package uz.alimov.settingshelper

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import uz.alimov.settingshelper.di.appModule

class SettingsHelperApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@SettingsHelperApp)
            modules(appModule)
        }
    }
}
