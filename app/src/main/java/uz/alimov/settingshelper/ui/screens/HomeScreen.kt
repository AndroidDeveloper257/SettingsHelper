package uz.alimov.settingshelper.ui.screens

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import uz.alimov.settingshelper.model.LockScreenNotificationOption
import uz.alimov.settingshelper.service.TestingMenuLauncher
import uz.alimov.settingshelper.ui.components.NotificationOptionItem
import uz.alimov.settingshelper.ui.components.PermissionRequiredCard
import uz.alimov.settingshelper.ui.components.ShortcutCard
import uz.alimov.settingshelper.ui.theme.IconSizes
import uz.alimov.settingshelper.ui.theme.dimensions
import uz.alimov.settingshelper.util.applyLockScreenOption
import uz.alimov.settingshelper.util.readAnimationScale
import uz.alimov.settingshelper.util.readCurrentLockScreenOption

@Composable
fun HomeScreen(
    hasPermission: Boolean,
    refreshTrigger: Long,
    onPermissionChecked: () -> Unit,
    onNavigateToAnimationScales: () -> Unit,
    onShowToast: (String, Boolean, ImageVector?) -> Unit
) {
    val context = LocalContext.current

    var currentNotificationOption by remember(hasPermission, refreshTrigger) {
        mutableStateOf(readCurrentLockScreenOption(context))
    }
    var isNotificationsExpanded by remember {
        mutableStateOf(false)
    }

    val windowScale = remember(hasPermission, refreshTrigger) {
        readAnimationScale(context, Settings.Global.WINDOW_ANIMATION_SCALE)
    }
    val transitionScale = remember(hasPermission, refreshTrigger) {
        readAnimationScale(context, Settings.Global.TRANSITION_ANIMATION_SCALE)
    }
    val animatorScale = remember(hasPermission, refreshTrigger) {
        readAnimationScale(context, Settings.Global.ANIMATOR_DURATION_SCALE)
    }

    val onOptionSelected: (LockScreenNotificationOption) -> Unit = { option ->
        if (applyLockScreenOption(context, option)) {
            currentNotificationOption = option
            onShowToast("Notification settings updated", false, null)
        } else {
            onPermissionChecked()
            currentNotificationOption = readCurrentLockScreenOption(context)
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
                    onPermissionChecked()
                    if (hasPermission) {
                        onShowToast("Permission granted!", false, null)
                    } else {
                        onShowToast("Permission missing", true, null)
                    }
                },
                onShowToast = onShowToast
            )
        }

        Text(
            text = "Shortcuts & Toggles",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Expandable Card 1: Lock Screen Notifications
        Card(
            onClick = { isNotificationsExpanded = !isNotificationsExpanded },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius.large),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.dimensions.padding.large)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius.medium),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(IconSizes.large)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(IconSizes.default)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(MaterialTheme.dimensions.padding.large))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lock Screen Notifications",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(MaterialTheme.dimensions.padding.extraSmall))
                        Text(
                            text = "Quickly switch between showing full content, hiding content, or hiding notifications.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(MaterialTheme.dimensions.padding.small))
                        Surface(
                            shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius.small),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = when (currentNotificationOption) {
                                    LockScreenNotificationOption.SHOW_ALL -> "Show all content"
                                    LockScreenNotificationOption.HIDE_CONTENT -> "Hide content"
                                    LockScreenNotificationOption.HIDE_ALL -> "Notifications hidden"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(
                                    horizontal = MaterialTheme.dimensions.padding.small,
                                    vertical = MaterialTheme.dimensions.padding.extraSmall
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(MaterialTheme.dimensions.padding.small))

                    IconButton(onClick = { isNotificationsExpanded = !isNotificationsExpanded }) {
                        Icon(
                            imageVector = if (isNotificationsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isNotificationsExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isNotificationsExpanded,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier.padding(top = MaterialTheme.dimensions.padding.medium),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.padding.small)
                    ) {
                        NotificationOptionItem(
                            title = "Show notifications and content",
                            description = "All notification details and content are visible on the lock screen.",
                            selected = currentNotificationOption == LockScreenNotificationOption.SHOW_ALL,
                            onSelect = { onOptionSelected(LockScreenNotificationOption.SHOW_ALL) }
                        )

                        NotificationOptionItem(
                            title = "Show notifications, but hide content",
                            description = "Notifications appear on the lock screen, but sensitive contents remain hidden until unlocked.",
                            selected = currentNotificationOption == LockScreenNotificationOption.HIDE_CONTENT,
                            onSelect = { onOptionSelected(LockScreenNotificationOption.HIDE_CONTENT) }
                        )

                        NotificationOptionItem(
                            title = "Hide notifications",
                            description = "No notifications are shown on the lock screen at all.",
                            selected = currentNotificationOption == LockScreenNotificationOption.HIDE_ALL,
                            onSelect = { onOptionSelected(LockScreenNotificationOption.HIDE_ALL) }
                        )
                    }
                }
            }
        }

        // Card 2: Animation Scales
        ShortcutCard(
            title = "Animation Scales",
            subtitle = "Control Window, Transition, and Animator duration scale speeds from Developer Options.",
            statusBadge = "W: ${windowScale.label} | T: ${transitionScale.label} | A: ${animatorScale.label}",
            icon = Icons.Default.Speed,
            onClick = onNavigateToAnimationScales
        )

        // Card 3: Testing Menu (Xiaomi)
        ShortcutCard(
            title = "Testing Menu (Xiaomi)",
            subtitle = "Direct shortcut to open hidden Testing page (Phone & Wi-Fi info).",
            statusBadge = "Shortcut",
            icon = Icons.Default.Build,
            onClick = {
                val launched = TestingMenuLauncher.launch(context)
                if (!launched) {
                    onShowToast(
                        "Unable to open Testing menu. Open Settings → About phone → Detailed info → tap Internal storage 5 times.",
                        true,
                        null
                    )
                }
            }
        )
    }
}
