package com.ksensor.core.export

import com.ksensor.core.PlatformType
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId
import com.ksensor.core.model.SensorData
import com.ksensor.core.model.StateData
import com.ksensor.core.model.Vector3
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SensorExporterTest {

    private fun sampleEvents(): List<ObservationEvent> {
        val accelResponse = KSensorResponse(
            data = SensorData.Accelerometer(Vector3(1.5f, 9.8f, -0.25f)),
            platform = PlatformType.Android,
            timestamp = 1700000001000L
        )
        val batteryResponse = KSensorResponse(
            data = StateData.BatteryStatus(
                levelPercent = 82,
                chargingState = StateData.BatteryStatus.ChargingState.CHARGING,
                health = StateData.BatteryStatus.BatteryHealth.GOOD,
                temperatureC = 31.5f
            ),
            platform = PlatformType.iOS,
            timestamp = 1700000002000L
        )
        return listOf(
            ObservationEvent.fromResponse(
                pluginId = PluginId.ACCELEROMETER,
                response = accelResponse,
                metadata = mapOf("source" to "unit-test")
            ),
            ObservationEvent.fromResponse(
                pluginId = PluginId.BATTERY,
                response = batteryResponse,
                metadata = mapOf("note" to "comma, \"quoted\"\nline")
            )
        )
    }

    @Test
    fun recorderRespectsMaxCapacityAndLimit() {
        val recorder = ObservationRecorder(maxEventsPerPlugin = 3)
        repeat(5) { idx ->
            recorder.record(
                pluginId = PluginId.STEP_COUNTER,
                response = KSensorResponse(
                    data = SensorData.StepCounter(idx + 1),
                    platform = PlatformType.Android,
                    timestamp = 1000L + idx
                )
            )
        }

        assertEquals(3, recorder.count(PluginId.STEP_COUNTER))
        val all = recorder.getEvents(PluginId.STEP_COUNTER)
        assertEquals(listOf("3", "4", "5"), all.map { it.normalizedData["steps"] })

        val lastTwo = recorder.getEvents(PluginId.STEP_COUNTER, limit = 2)
        assertEquals(listOf("4", "5"), lastTwo.map { it.normalizedData["steps"] })
        assertTrue(recorder.getEvents(PluginId.STEP_COUNTER, limit = 0).isEmpty())
    }

    @Test
    fun recorderCombinesSessionEventsChronologically() {
        val recorder = ObservationRecorder()
        recorder.record(
            pluginId = PluginId.LIGHT,
            response = KSensorResponse(SensorData.LightIlluminance(100f), PlatformType.Android, 200L)
        )
        recorder.record(
            pluginId = PluginId.PROXIMITY,
            response = KSensorResponse(SensorData.Proximity(5f, true), PlatformType.Android, 100L)
        )

        val session = recorder.getEvents()
        assertEquals(listOf(PluginId.PROXIMITY, PluginId.LIGHT), session.map { it.pluginId })
        assertEquals(setOf(PluginId.LIGHT, PluginId.PROXIMITY), recorder.getRecordedPlugins())
    }

    @Test
    fun recordObservationsFlowExtensionCapturesEmissions() = runTest {
        val recorder = ObservationRecorder()
        val emissions = listOf(
            KSensorResponse(SensorData.Barometer(1012.5f), PlatformType.Android, 10L),
            KSensorResponse(SensorData.Barometer(1013.0f), PlatformType.Android, 20L)
        )

        val collected = flowOf(*emissions.toTypedArray())
            .recordObservations(
                pluginId = PluginId.BAROMETER,
                recorder = recorder,
                metadata = mapOf("env" to "test")
            )
            .toList()

        assertEquals(2, collected.size)
        assertEquals(2, recorder.count(PluginId.BAROMETER))
        assertEquals("1013.0", recorder.getEvents(PluginId.BAROMETER, limit = 1).first().normalizedData["pressure"])
        assertEquals("test", recorder.getEvents(PluginId.BAROMETER).first().metadata["env"])
    }

    @Test
    fun jsonExporterIncludesMetadataNormalizedAndRawData() {
        val events = sampleEvents()
        val result = SensorExporters.json.export(
            events = events,
            options = ExportOptions(
                format = ExportFormat.JSON,
                includeRawData = true,
                includeNormalizedData = true,
                includeMetadata = true,
                sessionId = "session-123",
                sessionMetadata = mapOf("app" to "KSensorTest")
            )
        )

        assertEquals(ExportFormat.JSON, result.format)
        assertEquals(2, result.eventCount)
        assertEquals(listOf(PluginId.ACCELEROMETER, PluginId.BATTERY), result.plugins)
        assertTrue(result.content.contains("\"sessionId\": \"session-123\""))
        assertTrue(result.content.contains("\"app\": \"KSensorTest\""))
        assertTrue(result.content.contains("\"pluginId\": \"ACCELEROMETER\""))
        assertTrue(result.content.contains("\"dataType\": \"BatteryStatus\""))
        assertTrue(result.content.contains("\"x\": \"1.5\""))
        assertTrue(result.content.contains("\"raw\": \"Accelerometer("))
        // Properly escaped quote and newline in JSON string
        assertTrue(result.content.contains("comma, \\\"quoted\\\"\\nline"))
    }

    @Test
    fun jsonExporterRespectsIncludeFlags() {
        val events = sampleEvents().take(1)
        val result = SensorExporters.json.export(
            events = events,
            options = ExportOptions(
                format = ExportFormat.JSON,
                includeRawData = false,
                includeNormalizedData = false,
                includeMetadata = false,
                prettyPrint = false
            )
        )

        assertFalse(result.content.contains("\"raw\":"))
        assertFalse(result.content.contains("\"normalized\":"))
        assertFalse(result.content.contains("\"metadata\":"))
        assertFalse(result.content.contains("\n"))
    }

    @Test
    fun csvExporterProducesValidHeadersAndEscapesValues() {
        val events = sampleEvents()
        val result = SensorExporters.csv.export(
            events = events,
            options = ExportOptions(
                format = ExportFormat.CSV,
                includeRawData = true,
                includeNormalizedData = true,
                includeMetadata = true,
                sessionId = "csv-session"
            )
        )

        assertEquals(ExportFormat.CSV, result.format)
        assertEquals("csv", result.fileExtension)
        val lines = result.content.lines()
        val header = lines.first()
        assertTrue(header.startsWith("timestamp,pluginId,platform,dataType,raw,"))
        assertTrue(header.contains("normalized.x"))
        assertTrue(header.contains("normalized.levelPercent"))
        assertTrue(header.contains("sessionId"))
        assertTrue(header.contains("metadata.note"))
        // Escaped CSV field should be wrapped in quotes with doubled inner quotes
        assertTrue(result.content.contains("\"comma, \"\"quoted\"\"\nline\""))
    }

    @Test
    fun structuredEventExporterProducesReadableStream() {
        val events = sampleEvents()
        val result = SensorExporters.structuredEvents.export(
            events = events,
            options = ExportOptions(
                format = ExportFormat.STRUCTURED_EVENTS,
                includeRawData = true,
                includeNormalizedData = true,
                includeMetadata = true,
                sessionId = "dbg-1"
            )
        )

        assertEquals(ExportFormat.STRUCTURED_EVENTS, result.format)
        val lines = result.content.lines()
        assertTrue(lines[0].startsWith("# format=STRUCTURED_EVENTS"))
        assertTrue(lines[0].contains("sessionId=dbg-1"))
        assertTrue(lines[1].contains("[1700000001000] ACCELEROMETER (Android) Accelerometer"))
        assertTrue(lines[1].contains("x=1.5, y=9.8, z=-0.25"))
        assertTrue(lines[1].contains("meta={source=unit-test}"))
    }

    @Test
    fun exportToMemoryReturnsExportOutput() {
        val events = sampleEvents()
        val output = SensorExporters.exportTo(
            events = events,
            destination = ExportDestination.Memory,
            options = ExportOptions(format = ExportFormat.JSON)
        )

        assertTrue(output.isSuccess)
        val mem = output.getOrThrow() as ExportOutput.Memory
        assertEquals(2, mem.result.eventCount)
    }

    @Test
    fun exportPluginAndSessionWorkWithRecorder() {
        val recorder = ObservationRecorder()
        recorder.record(
            PluginId.ACCELEROMETER,
            KSensorResponse(SensorData.Accelerometer(Vector3(0f, 1f, 2f)), PlatformType.Android, 100L)
        )
        recorder.record(
            PluginId.ACCELEROMETER,
            KSensorResponse(SensorData.Accelerometer(Vector3(3f, 4f, 5f)), PlatformType.Android, 300L)
        )
        recorder.record(
            PluginId.LIGHT,
            KSensorResponse(SensorData.LightIlluminance(250f), PlatformType.Android, 200L)
        )

        val singleLastOne = SensorExporters.exportPlugin(
            pluginId = PluginId.ACCELEROMETER,
            recorder = recorder,
            limit = 1,
            options = ExportOptions(format = ExportFormat.JSON)
        )
        assertEquals(1, singleLastOne.eventCount)
        assertEquals(listOf(PluginId.ACCELEROMETER), singleLastOne.plugins)

        val session = SensorExporters.exportSession(
            recorder = recorder,
            options = ExportOptions(format = ExportFormat.STRUCTURED_EVENTS)
        )
        assertEquals(3, session.eventCount)
        assertEquals(listOf(PluginId.ACCELEROMETER, PluginId.LIGHT), session.plugins)
    }

    @Test
    fun customNormalizerOverridesBuiltIn() {
        data class CustomReading(val code: String)
        try {
            ObservationNormalizer.registerNormalizer { value ->
                if (value is CustomReading) mapOf("customCode" to value.code) else null
            }
            val event = ObservationEvent.fromResponse(
                pluginId = PluginId.SYSTEM,
                response = KSensorResponse(CustomReading("OK"), PlatformType.Android, 50L)
            )
            assertEquals(mapOf("customCode" to "OK"), event.normalizedData)
            assertEquals("CustomReading", event.dataType)
        } finally {
            ObservationNormalizer.clearCustomNormalizers()
        }
    }
}
