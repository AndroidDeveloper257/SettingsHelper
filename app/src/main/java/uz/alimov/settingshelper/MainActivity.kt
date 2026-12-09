package uz.alimov.settingshelper

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import uz.alimov.settingshelper.navigation.AppNavigation
import uz.alimov.settingshelper.ui.screens.LockOverlayScreen
import uz.alimov.settingshelper.ui.theme.SettingsHelperTheme
import uz.alimov.settingshelper.viewmodel.MainViewModel

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SettingsHelperTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        onLockRequested = { viewModel.isUnlocked.value = false }
                    )

                    if (!viewModel.isUnlocked.value) {
                        LockOverlayScreen(
                            authErrorText = viewModel.authError.value,
                            onAuthenticateRequested = { promptBiometric() }
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (!viewModel.isUnlocked.value) {
            promptBiometric()
        }
    }

    override fun onStop() {
        super.onStop()
        // Do NOT lock if Activity is being recreated for a configuration change (rotation, theme change, etc.)
        if (!isChangingConfigurations) {
            viewModel.isUnlocked.value = false
        }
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
                            viewModel.isUnlocked.value = true
                            viewModel.authError.value = null
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            super.onAuthenticationError(errorCode, errString)
                            viewModel.authError.value = errString.toString()
                        }

                        override fun onAuthenticationFailed() {
                            super.onAuthenticationFailed()
                            viewModel.authError.value = "Authentication failed. Please try again."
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
                viewModel.authError.value = "No biometric hardware available on this device."
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                viewModel.authError.value = "Biometric hardware is currently unavailable."
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                viewModel.authError.value = "No biometrics or device PIN set up. Please set up security in system settings."
            }
            else -> {
                viewModel.authError.value = "Biometric authentication is unavailable."
            }
        }
    }
}
