package uz.alimov.settingshelper.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import uz.alimov.settingshelper.model.AppToast
import uz.alimov.settingshelper.ui.theme.ElementSizes
import uz.alimov.settingshelper.ui.theme.IconSizes
import uz.alimov.settingshelper.ui.theme.dimensions

@Composable
fun CustomToastHost(
    toast: AppToast?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        toast?.let { data ->
            Surface(
                shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius.extraLarge),
                color = if (data.isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                shadowElevation = ElementSizes.elevationDefault,
                modifier = Modifier.padding(horizontal = MaterialTheme.dimensions.padding.extraLarge)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.dimensions.padding.large,
                        vertical = MaterialTheme.dimensions.padding.medium
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val defaultIcon = if (data.isError) Icons.Default.Error else Icons.Default.CheckCircle
                    Icon(
                        imageVector = data.icon ?: defaultIcon,
                        contentDescription = null,
                        tint = if (data.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(IconSizes.medium)
                    )
                    Spacer(modifier = Modifier.width(MaterialTheme.dimensions.padding.small))
                    Text(
                        text = data.message,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (data.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
