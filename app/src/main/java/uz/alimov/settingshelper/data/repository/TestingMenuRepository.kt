package uz.alimov.settingshelper.data.repository

interface TestingMenuRepository {
    fun launchTestingMenu(): Result<Unit>
}
