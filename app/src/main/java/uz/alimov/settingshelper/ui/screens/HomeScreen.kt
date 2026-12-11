package uz.alimov.settingshelper.ui.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import uz.alimov.settingshelper.model.LockScreenNotificationOption
import uz.alimov.settingshelper.ui.components.NotificationOptionItem
import uz.alimov.settingshelper.ui.components.PermissionRequiredCard
import uz.alimov.settingshelper.ui.components.ShortcutCard
import uz.alimov.settingshelper.ui.screens.home.HomeScreenIntent
import uz.alimov.settingshelper.ui.screens.home.HomeScreenState
import uz.alimov.settingshelper.ui.theme.IconSizes
import uz.alimov.settingshelper.ui.theme.dimensions

@Composable
fun HomeScreen(
    state: HomeScreenState,
    onIntent: (HomeScreenIntent) -> Unit,
    onNavigateToAnimationScales: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.dimensions.padding.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.padding.large)
    ) {
        if (!state.hasPermission) {
            PermissionRequiredCard(
                onCheckAgain = { onIntent(HomeScreenIntent.RefreshData) },
                onShowToast = { _, _, _ -> }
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
            onClick = { onIntent(HomeScreenIntent.ToggleNotificationsExpanded) },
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
                                text = when (state.notificationOption) {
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

                    IconButton(onClick = { onIntent(HomeScreenIntent.ToggleNotificationsExpanded) }) {
                        Icon(
                            imageVector = if (state.isNotificationsCardExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (state.isNotificationsCardExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(
                    visible = state.isNotificationsCardExpanded,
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
                            selected = state.notificationOption == LockScreenNotificationOption.SHOW_ALL,
                            onSelect = { onIntent(HomeScreenIntent.SelectNotificationOption(LockScreenNotificationOption.SHOW_ALL)) }
                        )

                        NotificationOptionItem(
                            title = "Show notifications, but hide content",
                            description = "Notifications appear on the lock screen, but sensitive contents remain hidden until unlocked.",
                            selected = state.notificationOption == LockScreenNotificationOption.HIDE_CONTENT,
                            onSelect = { onIntent(HomeScreenIntent.SelectNotificationOption(LockScreenNotificationOption.HIDE_CONTENT)) }
                        )

                        NotificationOptionItem(
                            title = "Hide notifications",
                            description = "No notifications are shown on the lock screen at all.",
                            selected = state.notificationOption == LockScreenNotificationOption.HIDE_ALL,
                            onSelect = { onIntent(HomeScreenIntent.SelectNotificationOption(LockScreenNotificationOption.HIDE_ALL)) }
                        )
                    }
                }
            }
        }

        // Card 2: Animation Scales
        ShortcutCard(
            title = "Animation Scales",
            subtitle = "Control Window, Transition, and Animator duration scale speeds from Developer Options.",
            statusBadge = "W: ${state.windowScale.label} | T: ${state.transitionScale.label} | A: ${state.animatorScale.label}",
            icon = Icons.Default.Speed,
            onClick = onNavigateToAnimationScales
        )

        // Card 3: Testing Menu (Xiaomi)
        ShortcutCard(
            title = "Testing Menu (Xiaomi)",
            subtitle = "Direct shortcut to open hidden Testing page (Phone & Wi-Fi info).",
            statusBadge = "Shortcut",
            icon = Icons.Default.Build,
            onClick = { onIntent(HomeScreenIntent.LaunchTestingMenu) }
        )
    }
}
