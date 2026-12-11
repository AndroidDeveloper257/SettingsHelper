package uz.alimov.settingshelper.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainLockState(
    val isUnlocked: Boolean = false,
    val authError: String? = null
)

sealed interface MainLockIntent {
    data object UnlockSucceeded : MainLockIntent
    data class UnlockFailed(val errorMessage: String) : MainLockIntent
    data object LockRequested : MainLockIntent
    data class ActivityStopped(val isChangingConfigurations: Boolean) : MainLockIntent
}

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MainLockState())
    val uiState: StateFlow<MainLockState> = _uiState.asStateFlow()

    fun processIntent(intent: MainLockIntent) {
        when (intent) {
            MainLockIntent.UnlockSucceeded -> {
                _uiState.update { it.copy(isUnlocked = true, authError = null) }
            }
            is MainLockIntent.UnlockFailed -> {
                _uiState.update { it.copy(authError = intent.errorMessage) }
            }
            MainLockIntent.LockRequested -> {
                _uiState.update { it.copy(isUnlocked = false) }
            }
            is MainLockIntent.ActivityStopped -> {
                if (!intent.isChangingConfigurations) {
                    _uiState.update { it.copy(isUnlocked = false) }
                }
            }
        }
    }
}
