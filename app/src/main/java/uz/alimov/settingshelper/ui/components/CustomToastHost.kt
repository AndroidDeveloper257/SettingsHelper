package uz.alimov.settingshelper.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import uz.alimov.settingshelper.model.AppToast
import uz.alimov.settingshelper.ui.theme.ElementSizes
import uz.alimov.settingshelper.ui.theme.IconSizes
import uz.alimov.settingshelper.ui.theme.dimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomToastHost(
    toasts: List<AppToast>,
    onDismiss: (AppToast) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.dimensions.padding.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.padding.small)
    ) {
        toasts.forEach { toast ->
            key(toast.id) {
                var isVisible by remember { mutableStateOf(false) }
                val dismissState = rememberSwipeToDismissBoxState()

                LaunchedEffect(dismissState.currentValue) {
                    if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                        onDismiss(toast)
                    }
                }

                LaunchedEffect(toast.id) {
                    isVisible = true
                    delay(2600)
                    isVisible = false
                    delay(300)
                    onDismiss(toast)
                }

                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {},
                        content = {
                            Surface(
                                shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius.extraLarge),
                                color = if (toast.isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                shadowElevation = ElementSizes.elevationDefault,
                                modifier = Modifier.padding(vertical = MaterialTheme.dimensions.padding.extraSmall)
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = MaterialTheme.dimensions.padding.large,
                                        vertical = MaterialTheme.dimensions.padding.medium
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val defaultIcon = if (toast.isError) Icons.Default.Error else Icons.Default.CheckCircle
                                    Icon(
                                        imageVector = toast.icon ?: defaultIcon,
                                        contentDescription = null,
                                        tint = if (toast.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(IconSizes.medium)
                                    )
                                    Spacer(modifier = Modifier.width(MaterialTheme.dimensions.padding.small))
                                    Text(
                                        text = toast.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = if (toast.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
