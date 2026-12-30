package com.ksensor.core.export

import com.ksensor.core.currentTimestamp

/**
 * Exports [ObservationEvent]s as RFC 4180 CSV with flattened normalized and metadata columns.
 */
class CsvSensorExporter : SensorExporter {
    override val format: ExportFormat = ExportFormat.CSV

    override fun export(
        events: List<ObservationEvent>,
        options: ExportOptions
    ): ExportResult {
        val generatedAt = currentTimestamp()
        val plugins = events.map { it.pluginId }.distinct()

        val normalizedKeys = if (options.includeNormalizedData) {
            events.flatMap { it.normalizedData.keys }.distinct().sorted()
        } else {
            emptyList()
        }

        val metadataKeys = if (options.includeMetadata) {
            events.flatMap { it.metadata.keys }.distinct().sorted()
        } else {
            emptyList()
        }

        val headers = buildList {
            add("timestamp")
            add("pluginId")
            add("platform")
            add("dataType")
            if (options.includeRawData) add("raw")
            normalizedKeys.forEach { add("normalized.$it") }
            if (options.includeMetadata && options.sessionId != null) add("sessionId")
            metadataKeys.forEach { add("metadata.$it") }
        }

        val sb = StringBuilder()
        sb.append(headers.joinToString(",") { escapeCsv(it) })

        events.forEach { event ->
            sb.append('\n')
            val row = buildList {
                add(event.timestamp.toString())
                add(event.pluginId.name)
                add(event.platform.name)
                add(event.dataType)
                if (options.includeRawData) add(event.rawData?.toString() ?: "")
                normalizedKeys.forEach { key -> add(event.normalizedData[key] ?: "") }
                if (options.includeMetadata && options.sessionId != null) add(options.sessionId)
                metadataKeys.forEach { key -> add(event.metadata[key] ?: "") }
            }
            sb.append(row.joinToString(",") { escapeCsv(it) })
        }

        return ExportResult(
            format = format,
            content = sb.toString(),
            eventCount = events.size,
            generatedAt = generatedAt,
            plugins = plugins
        )
    }

    companion object {
        internal fun escapeCsv(value: String): String {
            val needsQuoting = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
            return if (needsQuoting) {
                "\"${value.replace("\"", "\"\"")}\""
            } else {
                value
            }
        }
    }
}
