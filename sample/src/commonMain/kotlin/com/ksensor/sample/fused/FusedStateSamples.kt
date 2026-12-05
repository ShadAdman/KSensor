package com.ksensor.sample.fused

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ksensor.core.KSensor
import com.ksensor.core.model.FusedConfidence
import com.ksensor.core.model.FusedSourceInfo
import com.ksensor.core.model.PluginId
import com.ksensor.plugins.states.fused.FusedStatePlugin
import com.ksensor.plugins.states.fused.createFusedStatePlugin

@Composable
fun FusedStateShowcase() {
    val plugin = remember {
        KSensor.get<FusedStatePlugin>(PluginId.FUSED_STATE)
            ?: createFusedStatePlugin().also { KSensor.register(it) }
    }

    val mediaAudioState by plugin.mediaAudioRouting().collectAsState(null)
    val networkReliabilityState by plugin.networkReliability().collectAsState(null)
    val usabilityState by plugin.usabilityState().collectAsState(null)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Fused States Showcase", style = MaterialTheme.typography.h4)
            Text(
                "High-level composite state intelligence combining system audio, connectivity, and usability streams.",
                style = MaterialTheme.typography.caption
            )
        }

        // 1. Media Audio Routing State
        item {
            Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Media Audio Routing", style = MaterialTheme.typography.h6)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (mediaAudioState != null) {
                        val data = mediaAudioState!!.data
                        Text("Audio Routing: ${data.result}", style = MaterialTheme.typography.subtitle1)
                        FusedStateConfidenceCard(data.confidence)
                        Spacer(modifier = Modifier.height(8.dp))
                        FusedStateSourcesList(data.sources)
                    } else {
                        Text("Initializing media audio router...")
                    }
                }
            }
        }

        // 2. Network Reliability State
        item {
            Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Network Reliability", style = MaterialTheme.typography.h6)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (networkReliabilityState != null) {
                        val data = networkReliabilityState!!.data
                        Text("Reliability State: ${data.result}", style = MaterialTheme.typography.subtitle1)
                        FusedStateConfidenceCard(data.confidence)
                        Spacer(modifier = Modifier.height(8.dp))
                        FusedStateSourcesList(data.sources)
                    } else {
                        Text("Initializing network reliability evaluator...")
                    }
                }
            }
        }

        // 3. Reader & Night Usability State
        item {
            Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Reader & Night Usability", style = MaterialTheme.typography.h6)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (usabilityState != null) {
                        val data = usabilityState!!.data
                        Text("Usability Mode: ${data.result}", style = MaterialTheme.typography.subtitle1)
                        FusedStateConfidenceCard(data.confidence)
                        Spacer(modifier = Modifier.height(8.dp))
                        FusedStateSourcesList(data.sources)
                    } else {
                        Text("Initializing usability classifier...")
                    }
                }
            }
        }
    }
}

@Composable
private fun FusedStateConfidenceCard(confidence: FusedConfidence) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Confidence: ${(confidence.score * 100).toInt()}% (${confidence.level})", style = MaterialTheme.typography.body2)
            Text("Quality: ${(confidence.quality * 100).toInt()}%", style = MaterialTheme.typography.body2)
        }
        LinearProgressIndicator(
            progress = confidence.score,
            modifier = Modifier.fillMaxWidth().height(6.dp).padding(vertical = 2.dp)
        )
        confidence.explanation?.let { exp ->
            Text(exp, style = MaterialTheme.typography.caption)
        }
    }
}

@Composable
private fun FusedStateSourcesList(sources: List<FusedSourceInfo>) {
    Text("Active State Sources:", style = MaterialTheme.typography.subtitle2)
    sources.forEach { source ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("- ${source.pluginId.name}", style = MaterialTheme.typography.caption)
            Text(
                if (source.isAvailable) "Active (weight ${(source.weight * 100).toInt()}%)" else "Unavailable",
                style = MaterialTheme.typography.caption
            )
        }
    }
}
