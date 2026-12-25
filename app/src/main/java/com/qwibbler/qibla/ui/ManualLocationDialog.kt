package com.qwibbler.qibla.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.qwibbler.qibla.R
import com.qwibbler.qibla.ui.components.buttons.QiblaOutlinedButton
import com.qwibbler.qibla.ui.components.buttons.QiblaPrimaryButton
import com.qwibbler.qibla.ui.components.inputs.QiblaCoordinateTextField
import com.qwibbler.qibla.ui.theme.QiblaSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualLocationDialog(
    initialLatitude: Double? = null,
    initialLongitude: Double? = null,
    onDismissRequest: () -> Unit,
    onSave: (latitude: Double, longitude: Double) -> Unit
) {
    var latText by remember(initialLatitude) { mutableStateOf(initialLatitude?.toString() ?: "") }
    var lonText by remember(initialLongitude) { mutableStateOf(initialLongitude?.toString() ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(QiblaSpacing.normal)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(QiblaSpacing.normal)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.manual_coordinates),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismissRequest) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(QiblaSpacing.medium))

                QiblaCoordinateTextField(
                    value = latText,
                    onValueChange = { latText = it },
                    label = stringResource(R.string.latitude_label)
                )
                Spacer(modifier = Modifier.height(QiblaSpacing.small))
                QiblaCoordinateTextField(
                    value = lonText,
                    onValueChange = { lonText = it },
                    label = stringResource(R.string.longitude_label)
                )
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(QiblaSpacing.small))
                    errorText?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(QiblaSpacing.large))

                QiblaPrimaryButton(
                    text = stringResource(R.string.save),
                    onClick = {
                        val lat = latText.toDoubleOrNull()
                        val lon = lonText.toDoubleOrNull()
                        if (lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0) {
                            onSave(lat, lon)
                        } else {
                            errorText = "Please enter valid coordinates (-90 to 90, -180 to 180)"
                        }
                    },
                    icon = Icons.Default.Check
                )
                Spacer(modifier = Modifier.height(QiblaSpacing.small))
                QiblaOutlinedButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismissRequest
                )
            }
        }
    }
}
