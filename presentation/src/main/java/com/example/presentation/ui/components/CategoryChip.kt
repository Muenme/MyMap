package com.example.presentation.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.presentation.ui.theme.ComponentSize
import com.example.presentation.ui.theme.MyMapTheme

/**
 * Чип фильтра: Surface Variant по умолчанию, Primary Container при выборе.
 * При enabled = false чип выглядит неактивным и не реагирует на нажатие.
 */
@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier.height(ComponentSize.chipHeight),
        shape = CircleShape,
        colors =
            FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            ),
    )
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryChipPreview() {
    MyMapTheme {
        CategoryChip(label = "Бесплатно", selected = true, onClick = {})
    }
}

@Preview(name = "Disabled")
@Composable
private fun CategoryChipDisabledPreview() {
    MyMapTheme {
        CategoryChip(label = "С бумагой", selected = false, onClick = {}, enabled = false)
    }
}
