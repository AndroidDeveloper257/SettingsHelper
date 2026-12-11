package uz.alimov.settingshelper.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.alimov.settingshelper.model.AnimationScaleValue
import uz.alimov.settingshelper.ui.components.AnimationScaleSelectorCard
import uz.alimov.settingshelper.ui.components.PermissionRequiredCard
import uz.alimov.settingshelper.ui.screens.animations.AnimationScalesIntent
import uz.alimov.settingshelper.ui.screens.animations.AnimationScalesState
import uz.alimov.settingshelper.ui.theme.dimensions

@Composable
fun AnimationScalesScreen(
    state: AnimationScalesState,
    onIntent: (AnimationScalesIntent) -> Unit
) {
    val isAllPointFive = state.windowScale == AnimationScaleValue.POINT_FIVE &&
            state.transitionScale == AnimationScaleValue.POINT_FIVE &&
            state.animatorScale == AnimationScaleValue.POINT_FIVE

    val isAllOne = state.windowScale == AnimationScaleValue.ONE &&
            state.transitionScale == AnimationScaleValue.ONE &&
            state.animatorScale == AnimationScaleValue.ONE

    val isAllOff = state.windowScale == AnimationScaleValue.OFF &&
            state.transitionScale == AnimationScaleValue.OFF &&
            state.animatorScale == AnimationScaleValue.OFF

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.dimensions.padding.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.padding.large)
    ) {
        if (!state.hasPermission) {
            PermissionRequiredCard(
                onCheckAgain = { onIntent(AnimationScalesIntent.RefreshData) },
                onShowToast = { _, _, _ -> }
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
                    PresetButton(
                        label = "All 0.5x",
                        isSelected = isAllPointFive,
                        onClick = { onIntent(AnimationScalesIntent.ApplyPreset(AnimationScaleValue.POINT_FIVE, "Speed Up (0.5x)")) },
                        modifier = Modifier.weight(1f)
                    )
                    PresetButton(
                        label = "All 1.0x",
                        isSelected = isAllOne,
                        onClick = { onIntent(AnimationScalesIntent.ApplyPreset(AnimationScaleValue.ONE, "Default (1.0x)")) },
                        modifier = Modifier.weight(1f)
                    )
                    PresetButton(
                        label = "All Off",
                        isSelected = isAllOff,
                        onClick = { onIntent(AnimationScalesIntent.ApplyPreset(AnimationScaleValue.OFF, "Animations Off")) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Window Animation Scale Card
        AnimationScaleSelectorCard(
            title = "Window Animation Scale",
            description = "Controls the speed of opening and closing window animations.",
            selectedValue = state.windowScale,
            onValueSelected = { newVal ->
                onIntent(AnimationScalesIntent.UpdateWindowScale(newVal))
            }
        )

        // Transition Animation Scale Card
        AnimationScaleSelectorCard(
            title = "Transition Animation Scale",
            description = "Controls the speed of screen transition animations between activities or views.",
            selectedValue = state.transitionScale,
            onValueSelected = { newVal ->
                onIntent(AnimationScalesIntent.UpdateTransitionScale(newVal))
            }
        )

        // Animator Duration Scale Card
        AnimationScaleSelectorCard(
            title = "Animator Duration Scale",
            description = "Controls the duration speed of view and property animators.",
            selectedValue = state.animatorScale,
            onValueSelected = { newVal ->
                onIntent(AnimationScalesIntent.UpdateAnimatorScale(newVal))
            }
        )
    }
}

@Composable
private fun PresetButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    if (isSelected) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = modifier
        ) {
            Text(label, fontWeight = FontWeight.SemiBold)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            border = BorderStroke(
                width = 1.dp,
                color = primaryColor
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = primaryColor
            ),
            modifier = modifier
        ) {
            Text(label, fontWeight = FontWeight.SemiBold)
        }
    }
}
