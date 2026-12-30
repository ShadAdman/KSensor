package com.ksensor.core.export

import com.ksensor.core.currentTimestamp

/**
 * Exports [ObservationEvent]s as a human-readable structured event stream,
 * useful for live debugging, logs, and quick visual inspection.
 *
 * Example line:
 * `[1700000000000] ACCELEROMETER (Android) Accelerometer | x=0.1, y=9.8, z=0.2 | raw="Accelerometer(...)" | meta={source=sim}`
 */
class StructuredEventExporter : SensorExporter {
    override val format: ExportFormat = ExportFormat.STRUCTURED_EVENTS

    override fun export(
        events: List<ObservationEvent>,
        options: ExportOptions
    ): ExportResult {
        val generatedAt = currentTimestamp()
        val plugins = events.map { it.pluginId }.distinct()

        val sb = StringBuilder()

        if (options.includeMetadata) {
            val headerParts = buildList {
                add("format=STRUCTURED_EVENTS")
                add("generatedAt=$generatedAt")
                add("eventCount=${events.size}")
                add("plugins=[${plugins.joinToString(",") { it.name }}]")
                options.sessionId?.let { add("sessionId=$it") }
                options.sessionMetadata.forEach { (k, v) -> add("session.$k=$v") }
            }
            sb.append("# ").append(headerParts.joinToString(" "))
            if (events.isNotEmpty()) sb.append('\n')
        }

        events.forEachIndexed { index, event ->
            val parts = buildList {
                add("[${event.timestamp}] ${event.pluginId.name} (${event.platform.name}) ${event.dataType}")

                if (options.includeNormalizedData && event.normalizedData.isNotEmpty()) {
                    val normalizedText = event.normalizedData.entries.joinToString(", ") { (k, v) -> "$k=$v" }
                    add(normalizedText)
                }

                if (options.includeRawData) {
                    val rawText = event.rawData?.toString() ?: "null"
                    add("raw=${JsonSensorExporter.jsonString(rawText)}")
                }

                if (options.includeMetadata && event.metadata.isNotEmpty()) {
                    val metaText = event.metadata.entries.joinToString(", ") { (k, v) -> "$k=$v" }
                    add("meta={$metaText}")
                }
            }
            sb.append(parts.joinToString(" | "))
            if (index < events.lastIndex) sb.append('\n')
        }

        return ExportResult(
            format = format,
            content = sb.toString(),
            eventCount = events.size,
            generatedAt = generatedAt,
            plugins = plugins
        )
    }
}
