package uz.alimov.settingshelper.ui.screens

import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import uz.alimov.settingshelper.model.AnimationScaleValue
import uz.alimov.settingshelper.ui.components.AnimationScaleSelectorCard
import uz.alimov.settingshelper.ui.components.PermissionRequiredCard
import uz.alimov.settingshelper.ui.theme.dimensions
import uz.alimov.settingshelper.util.applyAnimationScale
import uz.alimov.settingshelper.util.readAnimationScale

@Composable
fun AnimationScalesScreen(
    hasPermission: Boolean,
    refreshTrigger: Long,
    onPermissionChecked: () -> Unit,
    onShowToast: (String, Boolean, ImageVector?) -> Unit
) {
    val context = LocalContext.current
    var windowScale by remember(hasPermission, refreshTrigger) {
        mutableStateOf(readAnimationScale(context, Settings.Global.WINDOW_ANIMATION_SCALE))
    }
    var transitionScale by remember(hasPermission, refreshTrigger) {
        mutableStateOf(readAnimationScale(context, Settings.Global.TRANSITION_ANIMATION_SCALE))
    }
    var animatorScale by remember(hasPermission, refreshTrigger) {
        mutableStateOf(readAnimationScale(context, Settings.Global.ANIMATOR_DURATION_SCALE))
    }

    fun refreshScales() {
        onPermissionChecked()
        windowScale = readAnimationScale(context, Settings.Global.WINDOW_ANIMATION_SCALE)
        transitionScale = readAnimationScale(context, Settings.Global.TRANSITION_ANIMATION_SCALE)
        animatorScale = readAnimationScale(context, Settings.Global.ANIMATOR_DURATION_SCALE)
    }

    fun updateScale(key: String, currentVal: AnimationScaleValue, targetVal: AnimationScaleValue, onSuccess: () -> Unit) {
        if (currentVal == targetVal) return
        if (applyAnimationScale(context, key, targetVal)) {
            onSuccess()
            onShowToast("Animation scale updated to ${targetVal.label}", false, null)
        } else {
            refreshScales()
            onShowToast("Permission denied. Grant WRITE_SECURE_SETTINGS via ADB.", true, null)
        }
    }

    fun applyPreset(presetVal: AnimationScaleValue, label: String) {
        if (windowScale == presetVal && transitionScale == presetVal && animatorScale == presetVal) {
            return
        }

        val wOk = applyAnimationScale(context, Settings.Global.WINDOW_ANIMATION_SCALE, presetVal)
        val tOk = applyAnimationScale(context, Settings.Global.TRANSITION_ANIMATION_SCALE, presetVal)
        val aOk = applyAnimationScale(context, Settings.Global.ANIMATOR_DURATION_SCALE, presetVal)

        if (wOk && tOk && aOk) {
            refreshScales()
            onShowToast("Preset applied: $label", false, Icons.Default.Bolt)
        } else {
            refreshScales()
            onShowToast("Permission denied. Grant WRITE_SECURE_SETTINGS via ADB.", true, null)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.dimensions.padding.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.padding.large)
    ) {
        if (!hasPermission) {
            PermissionRequiredCard(
                onCheckAgain = {
                    refreshScales()
                    if (hasPermission) {
                        onShowToast("Permission granted!", false, null)
                    } else {
                        onShowToast("Permission missing", true, null)
                    }
                },
                onShowToast = onShowToast
            )
        }

        // Quick Presets Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius.large),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(MaterialTheme.dimensions.padding.large)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(MaterialTheme.dimensions.padding.small))
                    Text(
                        text = "Quick Scale Presets",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(MaterialTheme.dimensions.padding.extraSmall))
                Text(
                    text = "Apply a preset scale across all 3 animation options at once.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(MaterialTheme.dimensions.padding.medium))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.padding.small),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { applyPreset(AnimationScaleValue.POINT_FIVE, "Speed Up (0.5x)") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("All 0.5x")
                    }
                    OutlinedButton(
                        onClick = { applyPreset(AnimationScaleValue.ONE, "Default (1.0x)") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("All 1.0x")
                    }
                    OutlinedButton(
                        onClick = { applyPreset(AnimationScaleValue.OFF, "Animations Off") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("All Off")
                    }
                }
            }
        }

        // Window Animation Scale Card
        AnimationScaleSelectorCard(
            title = "Window Animation Scale",
            description = "Controls the speed of opening and closing window animations.",
            selectedValue = windowScale,
            onValueSelected = { newVal ->
                updateScale(Settings.Global.WINDOW_ANIMATION_SCALE, windowScale, newVal) {
                    windowScale = newVal
                }
            }
        )

        // Transition Animation Scale Card
        AnimationScaleSelectorCard(
            title = "Transition Animation Scale",
            description = "Controls the speed of screen transition animations between activities or views.",
            selectedValue = transitionScale,
            onValueSelected = { newVal ->
                updateScale(Settings.Global.TRANSITION_ANIMATION_SCALE, transitionScale, newVal) {
                    transitionScale = newVal
                }
            }
        )

        // Animator Duration Scale Card
        AnimationScaleSelectorCard(
            title = "Animator Duration Scale",
            description = "Controls the duration speed of view and property animators.",
            selectedValue = animatorScale,
            onValueSelected = { newVal ->
                updateScale(Settings.Global.ANIMATOR_DURATION_SCALE, animatorScale, newVal) {
                    animatorScale = newVal
                }
            }
        )
    }
}
