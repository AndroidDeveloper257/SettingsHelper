package uz.alimov.settingshelper.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {
    val isUnlocked = mutableStateOf(false)
    val authError = mutableStateOf<String?>(null)
}
