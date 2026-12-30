package com.ksensor.sample.export

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.ksensor.core.KSensor
import com.ksensor.core.currentTimestamp
import com.ksensor.core.export.*
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId
import com.ksensor.core.model.SensorData
import com.ksensor.core.model.StateData
import com.ksensor.core.model.Vector3
import com.ksensor.sample.FilterChip

@Composable
fun ExportDataScreen(
    initialPluginId: PluginId? = null,
    onBack: () -> Unit
) {
    var selectedFormat by remember { mutableStateOf(ExportFormat.JSON) }
    var selectedPluginId by remember(initialPluginId) { mutableStateOf(initialPluginId) }
    var lastN by remember { mutableStateOf<Int?>(10) }
    var includeRawData by remember { mutableStateOf(true) }
    var includeNormalizedData by remember { mutableStateOf(true) }
    var includeMetadata by remember { mutableStateOf(true) }
    var prettyPrint by remember { mutableStateOf(true) }
    var refreshTick by remember { mutableStateOf(0) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val recordedPlugins = remember(refreshTick) {
        KSensor.recorder.getRecordedPlugins().toList().sortedBy { it.name }
    }

    val options = remember(
        selectedFormat,
        includeRawData,
        includeNormalizedData,
        includeMetadata,
        prettyPrint
    ) {
        ExportOptions(
            format = selectedFormat,
            includeRawData = includeRawData,
            includeNormalizedData = includeNormalizedData,
            includeMetadata = includeMetadata,
            prettyPrint = prettyPrint,
            sessionId = "sample-session",
            sessionMetadata = mapOf("origin" to "KSensorSample")
        )
    }

    val exportResult = remember(selectedPluginId, lastN, options, refreshTick) {
        val targetPlugin = selectedPluginId
        if (targetPlugin != null) {
            SensorExporters.exportPlugin(
                pluginId = targetPlugin,
                recorder = KSensor.recorder,
                limit = lastN,
                options = options
            )
        } else {
            SensorExporters.exportSession(
                recorder = KSensor.recorder,
                limitPerPlugin = lastN,
                options = options
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export Observations") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Back", color = MaterialTheme.colors.onPrimary)
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val outcome = SensorExporters.deliver(
                                result = exportResult,
                                destination = ExportDestination.Clipboard
                            )
                            statusMessage = outcome.fold(
                                onSuccess = { "Copied ${exportResult.eventCount} events (${exportResult.format.name}) to clipboard." },
                                onFailure = { "Clipboard export failed: ${it.message}" }
                            )
                        }
                    ) {
                        Text("Copy", color = MaterialTheme.colors.onPrimary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        recordDemoObservations(selectedPluginId)
                        refreshTick++
                        statusMessage = "Recorded demo observations."
                    }
                ) {
                    Text("Record Demo")
                }
                OutlinedButton(
                    onClick = {
                        KSensor.recorder.clear(selectedPluginId)
                        refreshTick++
                        statusMessage = if (selectedPluginId != null) {
                            "Cleared ${selectedPluginId?.name} buffer."
                        } else {
                            "Cleared all recorded observations."
                        }
                    }
                ) {
                    Text("Clear")
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${KSensor.recorder.count(selectedPluginId)} buffered",
                    style = MaterialTheme.typography.caption
                )
            }

            if (statusMessage != null) {
                Surface(
                    color = MaterialTheme.colors.primary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusMessage.orEmpty(),
                        style = MaterialTheme.typography.caption,
                        color = MaterialTheme.colors.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Format Selector
            Text("Format", style = MaterialTheme.typography.subtitle2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExportFormat.entries.forEach { format ->
                    FilterChip(
                        selected = selectedFormat == format,
                        onClick = { selectedFormat = format },
                        label = {
                            Text(
                                when (format) {
                                    ExportFormat.JSON -> "JSON"
                                    ExportFormat.CSV -> "CSV"
                                    ExportFormat.STRUCTURED_EVENTS -> "Events"
                                }
                            )
                        }
                    )
                }
            }

            // Last N Selector
            Text("Last N Observations", style = MaterialTheme.typography.subtitle2)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val limits = listOf(5, 10, 25, 50, null)
                items(limits) { limit ->
                    FilterChip(
                        selected = lastN == limit,
                        onClick = { lastN = limit },
                        label = { Text(limit?.toString() ?: "All") }
                    )
                }
            }

            // Plugin Filter
            Text("Plugin Scope", style = MaterialTheme.typography.subtitle2)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedPluginId == null,
                        onClick = { selectedPluginId = null },
                        label = { Text("All (${recordedPlugins.size})") }
                    )
                }
                val pluginOptions = (recordedPlugins + listOfNotNull(selectedPluginId)).distinct()
                items(pluginOptions) { pluginId ->
                    FilterChip(
                        selected = selectedPluginId == pluginId,
                        onClick = {
                            selectedPluginId = if (selectedPluginId == pluginId) null else pluginId
                        },
                        label = { Text(pluginId.name) }
                    )
                }
            }

            // Data Inclusion Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = includeRawData, onCheckedChange = { includeRawData = it })
                Text("Raw", style = MaterialTheme.typography.caption)
                Checkbox(checked = includeNormalizedData, onCheckedChange = { includeNormalizedData = it })
                Text("Norm", style = MaterialTheme.typography.caption)
                Checkbox(checked = includeMetadata, onCheckedChange = { includeMetadata = it })
                Text("Meta", style = MaterialTheme.typography.caption)
                if (selectedFormat == ExportFormat.JSON) {
                    Checkbox(checked = prettyPrint, onCheckedChange = { prettyPrint = it })
                    Text("Pretty", style = MaterialTheme.typography.caption)
                }
            }

            // Preview Card
            Card(
                elevation = 3.dp,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Preview (${exportResult.eventCount} events)",
                            style = MaterialTheme.typography.subtitle2,
                            color = MaterialTheme.colors.primary
                        )
                        Text(
                            text = "${exportResult.mimeType} • .${exportResult.fileExtension}",
                            style = MaterialTheme.typography.caption
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.05f),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(modifier = Modifier.padding(10.dp)) {
                            item {
                                Text(
                                    text = exportResult.content,
                                    style = MaterialTheme.typography.caption.copy(
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun recordDemoObservations(targetPluginId: PluginId?) {
    val now = currentTimestamp()
    if (targetPluginId == null || targetPluginId == PluginId.ACCELEROMETER || targetPluginId == PluginId.MOTION) {
        KSensor.recorder.record(
            pluginId = targetPluginId ?: PluginId.ACCELEROMETER,
            response = KSensorResponse(
                data = SensorData.Accelerometer(Vector3(0.12f, 9.78f, 0.34f)),
                timestamp = now - 300
            ),
            metadata = mapOf("source" to "demo")
        )
    }
    if (targetPluginId == null || targetPluginId == PluginId.LIGHT || targetPluginId == PluginId.ENVIRONMENT) {
        KSensor.recorder.record(
            pluginId = targetPluginId ?: PluginId.LIGHT,
            response = KSensorResponse(
                data = SensorData.LightIlluminance(320.5f),
                timestamp = now - 200
            ),
            metadata = mapOf("source" to "demo")
        )
    }
    if (targetPluginId == null || targetPluginId == PluginId.BATTERY || targetPluginId == PluginId.SYSTEM) {
        KSensor.recorder.record(
            pluginId = targetPluginId ?: PluginId.BATTERY,
            response = KSensorResponse(
                data = StateData.BatteryStatus(
                    levelPercent = 87,
                    chargingState = StateData.BatteryStatus.ChargingState.CHARGING,
                    health = StateData.BatteryStatus.BatteryHealth.GOOD,
                    temperatureC = 30.2f
                ),
                timestamp = now - 100
            ),
            metadata = mapOf("source" to "demo")
        )
    }
    if (targetPluginId != null &&
        targetPluginId !in setOf(
            PluginId.ACCELEROMETER,
            PluginId.MOTION,
            PluginId.LIGHT,
            PluginId.ENVIRONMENT,
            PluginId.BATTERY,
            PluginId.SYSTEM
        )
    ) {
        KSensor.recorder.record(
            pluginId = targetPluginId,
            response = KSensorResponse(
                data = mapOf("sample" to "value", "seq" to (now % 1000).toString()),
                timestamp = now
            ),
            metadata = mapOf("source" to "demo")
        )
    }
}
