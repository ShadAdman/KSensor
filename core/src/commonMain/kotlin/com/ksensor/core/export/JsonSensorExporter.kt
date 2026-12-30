package com.ksensor.core.export

import com.ksensor.core.currentTimestamp

/**
 * Exports [ObservationEvent]s as a self-contained JSON document with session metadata.
 */
class JsonSensorExporter : SensorExporter {
    override val format: ExportFormat = ExportFormat.JSON

    override fun export(
        events: List<ObservationEvent>,
        options: ExportOptions
    ): ExportResult {
        val generatedAt = currentTimestamp()
        val plugins = events.map { it.pluginId }.distinct()
        val pretty = options.prettyPrint

        val sb = StringBuilder()
        val nl = if (pretty) "\n" else ""
        val sp = if (pretty) " " else ""
        val indent1 = if (pretty) "  " else ""
        val indent2 = if (pretty) "    " else ""
        val indent3 = if (pretty) "      " else ""

        sb.append("{").append(nl)
        sb.append(indent1).append("\"schemaVersion\":").append(sp).append(SCHEMA_VERSION).append(",").append(nl)
        sb.append(indent1).append("\"format\":").append(sp).append(jsonString(format.name)).append(",").append(nl)
        sb.append(indent1).append("\"generatedAt\":").append(sp).append(generatedAt).append(",").append(nl)
        sb.append(indent1).append("\"eventCount\":").append(sp).append(events.size).append(",").append(nl)
        sb.append(indent1).append("\"plugins\":").append(sp)
            .append("[")
            .append(plugins.joinToString(",$sp") { jsonString(it.name) })
            .append("],").append(nl)

        if (options.includeMetadata) {
            if (options.sessionId != null) {
                sb.append(indent1).append("\"sessionId\":").append(sp)
                    .append(jsonString(options.sessionId)).append(",").append(nl)
            }
            if (options.sessionMetadata.isNotEmpty()) {
                sb.append(indent1).append("\"sessionMetadata\":").append(sp)
                appendStringMap(sb, options.sessionMetadata, indent1, indent2, nl, sp)
                sb.append(",").append(nl)
            }
        }

        sb.append(indent1).append("\"events\":").append(sp).append("[")
        if (events.isNotEmpty()) {
            sb.append(nl)
            events.forEachIndexed { index, event ->
                sb.append(indent2).append("{").append(nl)
                sb.append(indent3).append("\"pluginId\":").append(sp).append(jsonString(event.pluginId.name)).append(",").append(nl)
                sb.append(indent3).append("\"timestamp\":").append(sp).append(event.timestamp).append(",").append(nl)
                sb.append(indent3).append("\"platform\":").append(sp).append(jsonString(event.platform.name)).append(",").append(nl)
                sb.append(indent3).append("\"dataType\":").append(sp).append(jsonString(event.dataType))

                if (options.includeRawData) {
                    sb.append(",").append(nl)
                    sb.append(indent3).append("\"raw\":").append(sp)
                        .append(if (event.rawData == null) "null" else jsonString(event.rawData.toString()))
                }

                if (options.includeNormalizedData) {
                    sb.append(",").append(nl)
                    sb.append(indent3).append("\"normalized\":").append(sp)
                    val normalizedIndent = if (pretty) "$indent3  " else ""
                    appendStringMap(sb, event.normalizedData, indent3, normalizedIndent, nl, sp)
                }

                if (options.includeMetadata) {
                    sb.append(",").append(nl)
                    sb.append(indent3).append("\"metadata\":").append(sp)
                    val metaIndent = if (pretty) "$indent3  " else ""
                    appendStringMap(sb, event.metadata, indent3, metaIndent, nl, sp)
                }

                sb.append(nl).append(indent2).append("}")
                if (index < events.lastIndex) sb.append(",")
                sb.append(nl)
            }
            sb.append(indent1)
        }
        sb.append("]").append(nl)
        sb.append("}")

        return ExportResult(
            format = format,
            content = sb.toString(),
            eventCount = events.size,
            generatedAt = generatedAt,
            plugins = plugins
        )
    }

    private fun appendStringMap(
        sb: StringBuilder,
        map: Map<String, String>,
        closingIndent: String,
        entryIndent: String,
        nl: String,
        sp: String
    ) {
        if (map.isEmpty()) {
            sb.append("{}")
            return
        }
        val entries = map.entries.toList()
        sb.append("{").append(nl)
        entries.forEachIndexed { index, (k, v) ->
            sb.append(entryIndent)
                .append(jsonString(k)).append(":").append(sp).append(jsonString(v))
            if (index < entries.lastIndex) sb.append(",")
            sb.append(nl)
        }
        sb.append(closingIndent).append("}")
    }

    companion object {
        const val SCHEMA_VERSION: Int = 1

        internal fun jsonString(value: String): String {
            val sb = StringBuilder(value.length + 2)
            sb.append('"')
            for (ch in value) {
                when (ch) {
                    '\\' -> sb.append("\\\\")
                    '"' -> sb.append("\\\"")
                    '\b' -> sb.append("\\b")
                    '\u000C' -> sb.append("\\f")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    '\t' -> sb.append("\\t")
                    else -> {
                        if (ch.code < 0x20) {
                            val hex = ch.code.toString(16).padStart(4, '0')
                            sb.append("\\u").append(hex)
                        } else {
                            sb.append(ch)
                        }
                    }
                }
            }
            sb.append('"')
            return sb.toString()
        }
    }
}
