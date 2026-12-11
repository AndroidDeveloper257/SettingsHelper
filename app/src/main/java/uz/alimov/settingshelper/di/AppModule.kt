package uz.alimov.settingshelper.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import uz.alimov.settingshelper.data.repository.SystemSettingsRepository
import uz.alimov.settingshelper.data.repository.SystemSettingsRepositoryImpl
import uz.alimov.settingshelper.data.repository.TestingMenuRepository
import uz.alimov.settingshelper.data.repository.TestingMenuRepositoryImpl
import uz.alimov.settingshelper.ui.screens.animations.AnimationScalesViewModel
import uz.alimov.settingshelper.ui.screens.home.HomeViewModel
import uz.alimov.settingshelper.viewmodel.MainViewModel

val appModule = module {
    // Repositories
    single<SystemSettingsRepository> { SystemSettingsRepositoryImpl(get()) }
    single<TestingMenuRepository> { TestingMenuRepositoryImpl(get()) }

    // ViewModels
    viewModel { MainViewModel() }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { AnimationScalesViewModel(get()) }
}
