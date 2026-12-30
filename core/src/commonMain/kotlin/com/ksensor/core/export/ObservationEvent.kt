package com.ksensor.core.export

import com.ksensor.core.PlatformType
import com.ksensor.core.currentPlatform
import com.ksensor.core.currentTimestamp
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId

/**
 * Common, plugin-agnostic event model representing a single sensor or state observation.
 *
 * Used by [ObservationRecorder] and [SensorExporter] implementations to export observations
 * without custom per-plugin code.
 */
data class ObservationEvent(
    val pluginId: PluginId,
    val timestamp: Long = currentTimestamp(),
    val platform: PlatformType = currentPlatform(),
    val dataType: String,
    val rawData: Any? = null,
    val normalizedData: Map<String, String> = emptyMap(),
    val metadata: Map<String, String> = emptyMap()
) {
    companion object {
        /**
         * Creates an [ObservationEvent] from a [KSensorResponse], automatically inferring
         * the [dataType] and [normalizedData] via [ObservationNormalizer].
         */
        fun <T> fromResponse(
            pluginId: PluginId,
            response: KSensorResponse<T>,
            metadata: Map<String, String> = emptyMap(),
            normalize: Boolean = true
        ): ObservationEvent {
            val data = response.data
            return ObservationEvent(
                pluginId = pluginId,
                timestamp = response.timestamp,
                platform = response.platform,
                dataType = ObservationNormalizer.dataTypeName(data),
                rawData = data,
                normalizedData = if (normalize) ObservationNormalizer.normalize(data) else emptyMap(),
                metadata = metadata
            )
        }
    }
}

/**
 * Supported output formats for exporting observed sensor and state data.
 */
enum class ExportFormat(
    val mimeType: String,
    val fileExtension: String
) {
    JSON(mimeType = "application/json", fileExtension = "json"),
    CSV(mimeType = "text/csv", fileExtension = "csv"),
    STRUCTURED_EVENTS(mimeType = "text/plain", fileExtension = "log")
}

/**
 * Configuration options controlling what an export includes and how it is formatted.
 */
data class ExportOptions(
    val format: ExportFormat = ExportFormat.JSON,
    val includeRawData: Boolean = true,
    val includeNormalizedData: Boolean = true,
    val includeMetadata: Boolean = true,
    val prettyPrint: Boolean = true,
    val sessionId: String? = null,
    val sessionMetadata: Map<String, String> = emptyMap()
)

/**
 * Result of exporting a collection of [ObservationEvent]s.
 */
data class ExportResult(
    val format: ExportFormat,
    val content: String,
    val eventCount: Int,
    val mimeType: String = format.mimeType,
    val fileExtension: String = format.fileExtension,
    val generatedAt: Long = currentTimestamp(),
    val plugins: List<PluginId> = emptyList()
)

/**
 * Target destination for delivering an exported payload.
 */
sealed class ExportDestination {
    /** Keep the export in memory and return it directly. */
    data object Memory : ExportDestination()

    /** Write the export to a file at [path]. */
    data class File(val path: String) : ExportDestination()

    /** Copy the export content to the platform clipboard. */
    data object Clipboard : ExportDestination()
}

/**
 * Outcome of delivering an [ExportResult] to an [ExportDestination].
 */
sealed class ExportOutput {
    abstract val result: ExportResult

    data class Memory(override val result: ExportResult) : ExportOutput()
    data class File(override val result: ExportResult, val path: String) : ExportOutput()
    data class Clipboard(override val result: ExportResult) : ExportOutput()
}
