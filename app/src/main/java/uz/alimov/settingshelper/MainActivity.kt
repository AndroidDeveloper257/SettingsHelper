package uz.alimov.settingshelper

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import org.koin.androidx.viewmodel.ext.android.viewModel
import uz.alimov.settingshelper.navigation.AppNavigation
import uz.alimov.settingshelper.ui.screens.LockOverlayScreen
import uz.alimov.settingshelper.ui.theme.SettingsHelperTheme
import uz.alimov.settingshelper.viewmodel.MainLockIntent
import uz.alimov.settingshelper.viewmodel.MainViewModel

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SettingsHelperTheme {
                val lockState by viewModel.uiState.collectAsState()

                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        onLockRequested = { viewModel.processIntent(MainLockIntent.LockRequested) }
                    )

                    if (!lockState.isUnlocked) {
                        LockOverlayScreen(
                            authErrorText = lockState.authError,
                            onAuthenticateRequested = { promptBiometric() }
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (!viewModel.uiState.value.isUnlocked) {
            promptBiometric()
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.processIntent(MainLockIntent.ActivityStopped(isChangingConfigurations))
    }

    private fun promptBiometric() {
        val biometricManager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

        when (biometricManager.canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                val executor = ContextCompat.getMainExecutor(this)
                val biometricPrompt = BiometricPrompt(
                    this,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            super.onAuthenticationSucceeded(result)
                            viewModel.processIntent(MainLockIntent.UnlockSucceeded)
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            super.onAuthenticationError(errorCode, errString)
                            viewModel.processIntent(MainLockIntent.UnlockFailed(errString.toString()))
                        }

                        override fun onAuthenticationFailed() {
                            super.onAuthenticationFailed()
                            viewModel.processIntent(MainLockIntent.UnlockFailed("Authentication failed. Please try again."))
                        }
                    }
                )

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Unlock Settings Helper")
                    .setSubtitle("Authenticate using face, fingerprint, or device PIN")
                    .setAllowedAuthenticators(authenticators)
                    .build()

                biometricPrompt.authenticate(promptInfo)
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                viewModel.processIntent(MainLockIntent.UnlockFailed("No biometric hardware available on this device."))
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                viewModel.processIntent(MainLockIntent.UnlockFailed("Biometric hardware is currently unavailable."))
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                viewModel.processIntent(MainLockIntent.UnlockFailed("No biometrics or device PIN set up. Please set up security in system settings."))
            }
            else -> {
                viewModel.processIntent(MainLockIntent.UnlockFailed("Biometric authentication is unavailable."))
            }
        }
    }
}
