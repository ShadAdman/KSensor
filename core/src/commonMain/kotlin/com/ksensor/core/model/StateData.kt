package com.ksensor.core.model

enum class StateType {
    SCREEN,
    APP_VISIBILITY,
    CONNECTIVITY,
    ACTIVE_NETWORK,
    LOCATION,
    VOLUME,
    LOCALE,
    BATTERY,
    LOCK,
    POWER_SAVE,
    BLE_CONNECTIONS,
    BLE_DISCOVERS,
    STORAGE,
    BRIGHTNESS,
    RESOURCES,
    CALL_STATE,
    SCROLL,
    FUSED_MEDIA_AUDIO,
    FUSED_NETWORK_RELIABILITY,
    FUSED_USABILITY
}

data class BleDevice(val id: String, val name: String, val isAudio: Boolean = false)

sealed class StateData {
    data class BrightnessStatus(val screenBrightness: Int) : StateData()
    data class AppVisibilityStatus(
        val isAppVisible: Boolean,
    ) : StateData()

    data class LocationStatus(
        val isLocationOn: Boolean
    ) : StateData()

    data class ScreenStatus(
        val isScreenOn: Boolean,
    ) : StateData()

    data class LockStatus(
        val isDeviceLocked: Boolean
    ) : StateData()

    data class PowerSaveStatus(
        val isPowerSaveMode: Boolean,
    ) : StateData()

    data class CurrentActiveNetwork(val activeNetwork: ActiveNetwork) : StateData() {
        enum class ActiveNetwork {
            WIFI,
            CELLULAR,
            NONE
        }
    }

    data class VolumeStatus(val volumePercentage: Int) : StateData()
    data class ConnectivityStatus(
        val isConnected: Boolean,
    ) : StateData()

    data class LocaleStatus(
        val languageCode: String,
        val countryCode: String,
        val fullLocaleString: String,
        val displayName: String,
        val isRTL: Boolean
    ) : StateData()

    data class BatteryStatus(
        val levelPercent: Int?,
        val chargingState: ChargingState,
        val health: BatteryHealth?,
        val temperatureC: Float?
    ) : StateData() {
        enum class ChargingState { UNKNOWN, DISCHARGING, CHARGING, FULL }
        enum class BatteryHealth { UNKNOWN, GOOD, OVERHEAT, DEAD, OVER_VOLTAGE, UNSPECIFIED_FAILURE, COLD }
    }

    data class BleConnectionStatus(val connectedDevices: List<BleDevice>) : StateData()

    data class BleDiscoversStatus(val discoveredDevices: List<BleDevice>) : StateData()

    data class StorageStatus(
        val totalBytes: Long,
        val usedBytes: Long,
        val freeBytes: Long
    ) : StateData()

    data class ResourcesStatus(
        val cpuUsagePercent: Double,
        val appCpuUsagePercent: Double,
        val systemLoadAverage: List<Double>,
        val memoryPressure: MemoryPressureLevel,
        val memoryUsage: MemoryUsage
    ) : StateData() {
        enum class MemoryPressureLevel { UNKNOWN, NORMAL, MODERATE, CRITICAL }
        data class MemoryUsage(
            val totalBytes: Long,
            val usedBytes: Long,
            val freeBytes: Long
        )
    }

    data class CallStateStatus(
        val state: CallState,
        val isInCall: Boolean
    ) : StateData() {
        enum class CallState {
            IDLE,
            RINGING,
            OFFHOOK,
            UNKNOWN
        }
    }

    /**
     * Scroll position of the most recently scrolled container in the app.
     * Positions are in pixels on Android and points on iOS, measured from the content start.
     */
    data class ScrollStatus(
        val horizontalPosition: Float,
        val verticalPosition: Float,
        val isScrolling: Boolean
    ) : StateData()

    enum class FusedAudioRouting {
        HEADPHONE_MEDIA,
        BLUETOOTH_AUDIO,
        SPEAKER_PHONE_CALL,
        MUTED_OR_DEFAULT
    }

    data class FusedMediaAudio(
        override val result: FusedAudioRouting,
        override val confidence: FusedConfidence,
        override val sources: List<FusedSourceInfo>,
        override val requiredSources: List<PluginId>
    ) : StateData(), FusedSensorOutput<FusedAudioRouting>

    enum class FusedNetworkReliabilityType {
        HIGH_SPEED_UNMETERED,
        SECURE_VPN_ACTIVE,
        METERED_CELLULAR,
        OFFLINE
    }

    data class FusedNetworkReliability(
        override val result: FusedNetworkReliabilityType,
        override val confidence: FusedConfidence,
        override val sources: List<FusedSourceInfo>,
        override val requiredSources: List<PluginId>
    ) : StateData(), FusedSensorOutput<FusedNetworkReliabilityType>

    enum class FusedUsabilityType {
        NIGHT_READING_MODE,
        DAYTIME_ACTIVE,
        IDLE_SCREEN_OFF
    }

    data class FusedUsability(
        override val result: FusedUsabilityType,
        override val confidence: FusedConfidence,
        override val sources: List<FusedSourceInfo>,
        override val requiredSources: List<PluginId>
    ) : StateData(), FusedSensorOutput<FusedUsabilityType>
}
