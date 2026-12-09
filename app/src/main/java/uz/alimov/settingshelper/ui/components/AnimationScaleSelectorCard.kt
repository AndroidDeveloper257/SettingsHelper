package uz.alimov.settingshelper.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import uz.alimov.settingshelper.model.AnimationScaleValue
import uz.alimov.settingshelper.ui.theme.dimensions

@Composable
fun AnimationScaleSelectorCard(
    title: String,
    description: String,
    selectedValue: AnimationScaleValue,
    onValueSelected: (AnimationScaleValue) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius.large),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.dimensions.padding.large)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius.small),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = selectedValue.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(
                            horizontal = MaterialTheme.dimensions.padding.small,
                            vertical = MaterialTheme.dimensions.padding.extraSmall
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.padding.extraSmall))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.padding.medium))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.padding.small),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.padding.small),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimationScaleValue.entries.forEach { scaleOption ->
                    FilterChip(
                        selected = selectedValue == scaleOption,
                        onClick = {
                            if (selectedValue != scaleOption) {
                                onValueSelected(scaleOption)
                            }
                        },
                        label = { Text(scaleOption.label) }
                    )
                }
            }
        }
    }
}
