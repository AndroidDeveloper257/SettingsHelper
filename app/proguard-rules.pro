# Keep rules for App Startup & Lifecycle ProcessInitializer
-keep class androidx.startup.** { *; }
-keep class androidx.lifecycle.ProcessLifecycleInitializer { *; }

# Keep rules for Koin DI
-keep class io.insertkoin.** { *; }

# Keep rules for uz.alimov.settingshelper model and repository classes
-keep class uz.alimov.settingshelper.model.** { *; }
-keep class uz.alimov.settingshelper.data.repository.** { *; }
