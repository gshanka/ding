package com.gshanka.ding.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gshanka.ding.data.Message
import com.gshanka.ding.sms.SmsAccess
import java.text.DateFormat
import java.util.Date

@Composable
fun InboxScreen(
    viewModel: InboxViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var permissionGranted by remember { mutableStateOf(SmsAccess.hasReadPermission(context)) }
    var defaultSmsApp by remember { mutableStateOf(SmsAccess.isDefaultSmsApp(context)) }
    val roleIntent = remember { SmsAccess.requestDefaultSmsAppIntent(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
    }

    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        defaultSmsApp = SmsAccess.isDefaultSmsApp(context)
    }

    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            viewModel.refresh()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ding",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Unified inbox",
            style = MaterialTheme.typography.titleMedium
        )

        if (!permissionGranted) {
            Text(
                text = "Connect your phone's SMS messages. Ding only reads messages on this device.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = { permissionLauncher.launch(Manifest.permission.READ_SMS) }
            ) {
                Text("Grant SMS access")
            }
        }

        if (!defaultSmsApp && roleIntent != null) {
            OutlinedButton(
                onClick = { roleLauncher.launch(roleIntent) }
            ) {
                Text("Set as default SMS app")
            }
        }

        if (permissionGranted) {
            when {
                uiState.loading && uiState.messages.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.error != null -> {
                    Text(
                        text = uiState.error.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = { viewModel.refresh() }) {
                        Text("Retry")
                    }
                }

                uiState.messages.isEmpty() -> {
                    Text("No messages yet")
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.messages, key = { message -> message.id }) { message ->
                            MessageRow(message)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageRow(message: Message) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = message.sender,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = message.body,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = remember(message.timestamp) {
                    DateFormat.getDateTimeInstance().format(Date(message.timestamp))
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
