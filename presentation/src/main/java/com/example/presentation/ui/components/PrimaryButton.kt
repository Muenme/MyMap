package com.example.presentation.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.presentation.ui.theme.ComponentSize
import com.example.presentation.ui.theme.MyMapTheme
import com.example.presentation.ui.theme.Radius
import com.example.presentation.ui.theme.Spacing

/** Основная кнопка приложения. Высота 48 dp, текст Label. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(ComponentSize.buttonHeight),
        shape = RoundedCornerShape(Radius.md),
        contentPadding = PaddingValues(horizontal = Spacing.lg),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PrimaryButtonPreview() {
    MyMapTheme {
        PrimaryButton(text = "Построить маршрут", onClick = {})
    }
}
