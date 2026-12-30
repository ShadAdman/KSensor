package com.ksensor.core.export

import com.ksensor.core.benchmark.KSensorLock
import com.ksensor.core.model.FusedSensorOutput
import com.ksensor.core.model.SensorData
import com.ksensor.core.model.StateData

/**
 * Converts sensor and state payloads into flat, human-readable key-value maps
 * without relying on reflection, keeping export 100% Kotlin Multiplatform compatible.
 */
object ObservationNormalizer {
    private val lock = KSensorLock()
    private val customNormalizers = mutableListOf<(Any) -> Map<String, String>?>()

    /**
     * Registers a custom normalizer function for app-defined payload types.
     * Returning `null` falls through to the next normalizer or built-in handling.
     */
    fun registerNormalizer(normalizer: (Any) -> Map<String, String>?) {
        lock.withLock {
            customNormalizers.add(0, normalizer)
        }
    }

    /**
     * Clears any custom registered normalizers.
     */
    fun clearCustomNormalizers() {
        lock.withLock {
            customNormalizers.clear()
        }
    }

    /**
     * Returns a concise, stable type name for [data].
     */
    fun dataTypeName(data: Any?): String {
        if (data == null) return "null"
        return data::class.simpleName ?: "Unknown"
    }

    /**
     * Flattens [data] into a normalized map of string key-value pairs.
     */
    fun normalize(data: Any?): Map<String, String> {
        if (data == null) return emptyMap()

        val customResult = lock.withLock {
            customNormalizers.firstNotNullOfOrNull { it(data) }
        }
        if (customResult != null) return customResult

        return when (data) {
            is SensorData -> normalizeSensorData(data)
            is StateData -> normalizeStateData(data)
            is Map<*, *> -> data.entries.associate { (k, v) -> k.toString() to (v?.toString() ?: "") }
            is Collection<*> -> buildMap {
                put("size", data.size.toString())
                data.forEachIndexed { index, item ->
                    put("item[$index]", item?.toString() ?: "")
                }
            }
            is Number, is Boolean, is String, is Enum<*> -> mapOf("value" to data.toString())
            else -> mapOf("value" to data.toString())
        }
    }

    private fun normalizeSensorData(data: SensorData): Map<String, String> = when (data) {
        is SensorData.Accelerometer -> mapOf(
            "x" to data.values.x.toString(),
            "y" to data.values.y.toString(),
            "z" to data.values.z.toString()
        )
        is SensorData.Gyroscope -> mapOf(
            "x" to data.values.x.toString(),
            "y" to data.values.y.toString(),
            "z" to data.values.z.toString()
        )
        is SensorData.Magnetometer -> mapOf(
            "x" to data.values.x.toString(),
            "y" to data.values.y.toString(),
            "z" to data.values.z.toString()
        )
        is SensorData.Barometer -> mapOf(
            "pressure" to data.pressure.toString()
        )
        is SensorData.StepCounter -> mapOf(
            "steps" to data.steps.toString()
        )
        is SensorData.MotionDetector -> mapOf(
            "type" to data.type.name
        )
        is SensorData.Location -> buildMap {
            data.latitude?.let { put("latitude", it.toString()) }
            data.longitude?.let { put("longitude", it.toString()) }
            data.altitude?.let { put("altitude", it.toString()) }
        }
        is SensorData.Orientation -> mapOf(
            "orientation" to data.orientation.name,
            "orientationInt" to data.orientationInt.toString()
        )
        is SensorData.Proximity -> mapOf(
            "distanceInCM" to data.distanceInCM.toString(),
            "isNear" to data.isNear.toString()
        )
        is SensorData.LightIlluminance -> mapOf(
            "illuminance" to data.illuminance.toString()
        )
        is SensorData.TouchGestures -> mapOf(
            "x" to data.x.toString(),
            "y" to data.y.toString(),
            "type" to data.type.name
        )
        is SensorData.Heading -> mapOf(
            "magneticHeading" to data.magneticHeading.toString(),
            "trueHeading" to data.trueHeading.toString(),
            "deviceHeading" to data.deviceHeading.toString(),
            "courseOverGround" to data.courseOverGround.toString()
        )
        is SensorData.Noise -> buildMap {
            put("dB", data.dB.toString())
            data.isLoud?.let { put("isLoud", it.toString()) }
            data.timestamp?.let { put("sensorTimestamp", it.toString()) }
        }
        is SensorData.HeartRate -> mapOf(
            "heartRate" to data.heartRate.toString(),
            "source" to data.source.name,
            "confidence" to data.confidence.toString(),
            "quality" to data.quality.toString(),
            "sensorTimestamp" to data.timestamp.toString()
        )
        is SensorData.FusedActivity -> normalizeFused(data)
        is SensorData.FusedPosture -> normalizeFused(data)
        is SensorData.Fused3DOrientation -> buildMap {
            putAll(normalizeFused(data))
            put("orientation", data.orientation.name)
            put("pitchDegrees", data.pitchDegrees.toString())
            put("rollDegrees", data.rollDegrees.toString())
            put("yawDegrees", data.yawDegrees.toString())
            put("isStable", data.isStable.toString())
        }
        is SensorData.FusedSurrounding -> buildMap {
            putAll(normalizeFused(data))
            put("environmentState", data.environmentState.name)
            put("motionState", data.motionState.name)
            put("isIndoorEstimate", data.isIndoorEstimate.toString())
            put("noiseLevelSummary", data.noiseLevelSummary)
        }
    }

    private fun normalizeStateData(data: StateData): Map<String, String> = when (data) {
        is StateData.BrightnessStatus -> mapOf(
            "screenBrightness" to data.screenBrightness.toString()
        )
        is StateData.AppVisibilityStatus -> mapOf(
            "isAppVisible" to data.isAppVisible.toString()
        )
        is StateData.LocationStatus -> mapOf(
            "isLocationOn" to data.isLocationOn.toString()
        )
        is StateData.ScreenStatus -> mapOf(
            "isScreenOn" to data.isScreenOn.toString()
        )
        is StateData.LockStatus -> mapOf(
            "isDeviceLocked" to data.isDeviceLocked.toString()
        )
        is StateData.PowerSaveStatus -> mapOf(
            "isPowerSaveMode" to data.isPowerSaveMode.toString()
        )
        is StateData.CurrentActiveNetwork -> mapOf(
            "activeNetwork" to data.activeNetwork.name
        )
        is StateData.VolumeStatus -> mapOf(
            "volumePercentage" to data.volumePercentage.toString()
        )
        is StateData.ConnectivityStatus -> mapOf(
            "isConnected" to data.isConnected.toString()
        )
        is StateData.LocaleStatus -> mapOf(
            "languageCode" to data.languageCode,
            "countryCode" to data.countryCode,
            "fullLocaleString" to data.fullLocaleString,
            "displayName" to data.displayName,
            "isRTL" to data.isRTL.toString()
        )
        is StateData.BatteryStatus -> buildMap {
            data.levelPercent?.let { put("levelPercent", it.toString()) }
            put("chargingState", data.chargingState.name)
            data.health?.let { put("health", it.name) }
            data.temperatureC?.let { put("temperatureC", it.toString()) }
        }
        is StateData.BleConnectionStatus -> mapOf(
            "connectedCount" to data.connectedDevices.size.toString(),
            "connectedDevices" to data.connectedDevices.joinToString(";") { "${it.name}(${it.id})" }
        )
        is StateData.BleDiscoversStatus -> mapOf(
            "discoveredCount" to data.discoveredDevices.size.toString(),
            "discoveredDevices" to data.discoveredDevices.joinToString(";") { "${it.name}(${it.id})" }
        )
        is StateData.StorageStatus -> mapOf(
            "totalBytes" to data.totalBytes.toString(),
            "usedBytes" to data.usedBytes.toString(),
            "freeBytes" to data.freeBytes.toString()
        )
        is StateData.ResourcesStatus -> mapOf(
            "cpuUsagePercent" to data.cpuUsagePercent.toString(),
            "appCpuUsagePercent" to data.appCpuUsagePercent.toString(),
            "systemLoadAverage" to data.systemLoadAverage.joinToString(","),
            "memoryPressure" to data.memoryPressure.name,
            "memoryTotalBytes" to data.memoryUsage.totalBytes.toString(),
            "memoryUsedBytes" to data.memoryUsage.usedBytes.toString(),
            "memoryFreeBytes" to data.memoryUsage.freeBytes.toString()
        )
        is StateData.CallStateStatus -> mapOf(
            "state" to data.state.name,
            "isInCall" to data.isInCall.toString()
        )
        is StateData.ScrollStatus -> mapOf(
            "horizontalPosition" to data.horizontalPosition.toString(),
            "verticalPosition" to data.verticalPosition.toString(),
            "isScrolling" to data.isScrolling.toString()
        )
        is StateData.FusedMediaAudio -> normalizeFused(data)
        is StateData.FusedNetworkReliability -> normalizeFused(data)
        is StateData.FusedUsability -> normalizeFused(data)
    }

    private fun normalizeFused(data: FusedSensorOutput<*>): Map<String, String> = mapOf(
        "result" to data.result.toString(),
        "confidenceScore" to data.confidence.score.toString(),
        "sourceCount" to data.sources.size.toString(),
        "requiredSources" to data.requiredSources.joinToString(",") { it.name }
    )
}
