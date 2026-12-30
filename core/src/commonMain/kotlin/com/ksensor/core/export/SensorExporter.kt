package com.ksensor.core.export

import com.ksensor.core.KSensor
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId

/**
 * Generic abstraction for exporting recorded sensor and state [ObservationEvent]s.
 *
 * Implementations operate strictly on [ObservationEvent] so they stay decoupled
 * from plugin internals and require no custom per-plugin code.
 */
interface SensorExporter {
    /** The output format produced by this exporter. */
    val format: ExportFormat

    /**
     * Exports a list of [ObservationEvent]s using the provided [options].
     */
    fun export(
        events: List<ObservationEvent>,
        options: ExportOptions = ExportOptions(format = format)
    ): ExportResult

    /**
     * Convenience overload for exporting a single [KSensorResponse] without a recorder.
     */
    fun <T> export(
        pluginId: PluginId,
        response: KSensorResponse<T>,
        metadata: Map<String, String> = emptyMap(),
        options: ExportOptions = ExportOptions(format = format)
    ): ExportResult = export(
        events = listOf(ObservationEvent.fromResponse(pluginId, response, metadata)),
        options = options
    )
}

/**
 * Entry point and factory for built-in [SensorExporter] implementations and delivery helpers.
 */
object SensorExporters {
    val json: SensorExporter = JsonSensorExporter()
    val csv: SensorExporter = CsvSensorExporter()
    val structuredEvents: SensorExporter = StructuredEventExporter()

    /**
     * Returns the built-in [SensorExporter] for the given [format].
     */
    fun forFormat(format: ExportFormat): SensorExporter = when (format) {
        ExportFormat.JSON -> json
        ExportFormat.CSV -> csv
        ExportFormat.STRUCTURED_EVENTS -> structuredEvents
    }

    /**
     * Exports [events] using the exporter matching [options.format].
     */
    fun export(
        events: List<ObservationEvent>,
        options: ExportOptions = ExportOptions()
    ): ExportResult = forFormat(options.format).export(events, options)

    /**
     * Exports the last [limit] observations for a single [pluginId] from [recorder].
     */
    fun exportPlugin(
        pluginId: PluginId,
        recorder: ObservationRecorder = KSensor.recorder,
        limit: Int? = null,
        options: ExportOptions = ExportOptions()
    ): ExportResult {
        val events = recorder.getEvents(pluginId = pluginId, limit = limit)
        return export(events, options)
    }

    /**
     * Exports a combined session across all plugins recorded in [recorder].
     * When [limitPerPlugin] is provided, takes at most the last [limitPerPlugin] events per plugin.
     */
    fun exportSession(
        recorder: ObservationRecorder = KSensor.recorder,
        limitPerPlugin: Int? = null,
        options: ExportOptions = ExportOptions()
    ): ExportResult {
        val events = if (limitPerPlugin == null) {
            recorder.getEvents()
        } else {
            recorder.getRecordedPlugins()
                .flatMap { pluginId -> recorder.getEvents(pluginId = pluginId, limit = limitPerPlugin) }
                .sortedBy { it.timestamp }
        }
        return export(events, options)
    }

    /**
     * Exports [events] and delivers the payload to [destination] (memory, file, or clipboard).
     */
    fun exportTo(
        events: List<ObservationEvent>,
        destination: ExportDestination,
        options: ExportOptions = ExportOptions()
    ): Result<ExportOutput> {
        val result = export(events, options)
        return deliver(result, destination)
    }

    /**
     * Delivers an already-rendered [ExportResult] to [destination].
     */
    fun deliver(
        result: ExportResult,
        destination: ExportDestination
    ): Result<ExportOutput> = when (destination) {
        is ExportDestination.Memory -> Result.success(ExportOutput.Memory(result))
        is ExportDestination.File -> writeExportToFile(destination.path, result.content)
            .map { writtenPath -> ExportOutput.File(result, writtenPath) }
        is ExportDestination.Clipboard -> copyExportToClipboard(result.content)
            .map { ExportOutput.Clipboard(result) }
    }
}
