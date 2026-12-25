package com.qwibbler.qibla.ui.components.inputs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun QiblaSearchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholderText: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = Icons.Default.Search
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholderText) },
        leadingIcon = if (leadingIcon != null) {
            { Icon(leadingIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else null,
        singleLine = true
    )
}

@Composable
fun QiblaCoordinateTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = "°",
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val effectiveKeyboardOptions = keyboardOptions.copy(
        keyboardType = if (keyboardOptions.keyboardType == KeyboardType.Text) KeyboardType.Decimal else keyboardOptions.keyboardType
    )

    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            val formatted = newValue.replace(',', '.')
            if (formatted.isEmpty() || formatted.matches(Regex("^-?\\d*\\.?\\d*$"))) {
                onValueChange(formatted)
            }
        },
        label = { Text(label) },
        suffix = unit?.let { unitText ->
            { Text(text = unitText) }
        },
        singleLine = true,
        keyboardOptions = effectiveKeyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier.fillMaxWidth()
    )
}
