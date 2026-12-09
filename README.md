[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.0-blue.svg?style=flat-square&logo=kotlin)](https://kotlinlang.org/)
[![Gradle](https://img.shields.io/badge/Gradle-8.x-green.svg?style=flat-square&logo=gradle)](https://gradle.org/)
[![License](https://img.shields.io/badge/License-0BSD-informational.svg)](https://opensource.org/licenses/0BSD)

<p align="center">
  <img src="ksensor.png" alt="ksensor Poster" width="1000" style="border-radius: 50%;"/>
</p>

# KSensor


KSensor is a pluggable Kotlin Multiplatform library for monitoring device hardware sensors, positioning, health metrics, and system states across Android and iOS. Powered by Kotlin Coroutines & Flow, it provides a unified, type-safe reactive API for seamlessly tracking motion, ambient environment, network connectivity, battery, and application lifecycle events.

> [!TIP]
> **Ultra Small App Footprint & Atomic Micro-Modules**: **KSensor supports granular, single-sensor micro-modules!** Instead of pulling in full domain bundles, you can depend **only** on the exact atomic sensor or state artifact you need (e.g. `ksensor-sensor-stepcounter`, `ksensor-state-system-battery`, `ksensor-sensor-accelerometer`). This **dramatically reduces your consumer app binary size**, **eliminates unused platform permissions**, and **prevents pulling in heavy transitive dependencies** (like Google Play Services or CameraX) when you don't need them!

> [!NOTE]
> **Permissions**: Plugins declare structured permission metadata. You can auto-generate `AndroidManifest.xml` and iOS `Info.plist` permission snippets using `KSensor.permissionManifest()` and `KSensor.iosInfoPlistEntries()`. For complete details and examples, see [Permissions Handling](#permissions-handling).



All data emitted by plugins is wrapped in a `KSensorResponse<T>` which includes:
- `data`: The actual sensor or state data.
- `platform`: The platform type (Android or iOS).
- `timestamp`: The system time when the data was collected.

---

## Core Module

The foundation of the library. It is required for all plugins.

Dependency:

```kotlin
implementation("io.github.shadadman:ksensor-core:version")
```

### Core Module API

The `KSensor` object is organized into focused functional areas:

#### 1. Plugin Registration & Lifecycle
```kotlin
object KSensor {

    /** Registers a plugin and computes its initial health status diagnostics. */
    fun register(plugin: KSensorPlugin, startOnBoot: Boolean = false)

    /** Unregisters a plugin and removes its entry from diagnostics. */
    fun unregister(id: PluginId)

    /** Retrieves a registered plugin by its ID. */
    fun <T : KSensorPlugin> get(id: PluginId): T?

    /** Checks if a plugin is registered. */
    fun hasPlugin(id: PluginId): Boolean

    /** Marks a plugin to start on boot or removes the mark. */
    fun setStartOnBoot(id: PluginId, enable: Boolean)

    /** Returns the list of plugin IDs that are marked to start on boot. */
    fun getStartOnBootPlugins(): Set<PluginId>

    /** Starts all plugins marked as "start on boot". used only for "start on boot" */
    fun start()
}
```

#### 2. Permission & Manifest Generators
```kotlin
object KSensor {
    /** Permission handler for checking and requesting permissions. */
    val permissionHandler: PermissionHandler

    /** Generates AndroidManifest.xml permission snippet for registered or specified plugins. */
    fun permissionManifest(
        plugins: List<KSensorPlugin> = getRegisteredPlugins(),
        includeOptional: Boolean = true,
        includeComments: Boolean = true
    ): String

    /** Generates iOS Info.plist permission entries snippet for registered or specified plugins. */
    fun iosInfoPlistEntries(
        plugins: List<KSensorPlugin> = getRegisteredPlugins(),
        includeOptional: Boolean = true,
        includeComments: Boolean = true
    ): String

    /** Debug utility that prints the exact AndroidManifest.xml and iOS Info.plist entries for registered plugins. */
    fun printPermissionManifests(
        plugins: List<KSensorPlugin> = getRegisteredPlugins()
    )
}
```

#### 3. Diagnostics & Health Monitoring
```kotlin
object KSensor {
    /** Live StateFlow emitting updated health and status diagnostics for all registered plugins. */
    val diagnosticsFlow: StateFlow<Map<PluginId, PluginDiagnostics>>

    /** Retrieves current diagnostics for all registered plugins. */
    fun diagnostics(): Map<PluginId, PluginDiagnostics>

    /** Retrieves current diagnostics for a specific plugin ID. */
    fun diagnostics(id: PluginId): PluginDiagnostics?

    /** Returns a list of plugin diagnostics matching the given [PluginStatus]. */
    fun filterStatus(status: PluginStatus): List<PluginDiagnostics>

    /** Registers a global diagnostics observer/sink for receiving plugin status updates. */
    fun addDiagnosticsObserver(observer: PluginDiagnosticsObserver)

    /** Removes a previously registered global diagnostics observer/sink. */
    fun removeDiagnosticsObserver(observer: PluginDiagnosticsObserver)

    /** Re-evaluates permission state, platform availability, and status for a specific plugin or all registered plugins. */
    fun refreshDiagnostics(id: PluginId? = null)
}
```

> [!IMPORTANT]
> **Android**: To use "Start on Boot", you must register your plugins and call `KSensor.start()` in your `Application` class. While the library handles the system boot broadcast automatically, calling `start()` in your application class ensures that observations are resumed whenever the app process is created.
>
> **iOS**: iOS does not allow arbitrary code execution on boot. To achieve "Start on Boot" behavior, you must call `KSensor.start()` in your `AppDelegate`'s `didFinishLaunchingWithOptions`. If you have background modes enabled (like Location or HealthKit), the system will relaunch your app into the background after a reboot, and calling `KSensor.start()` will resume observations.

---

<h1 align="center" style="color: #3B82F6;">📡 Sensors Plugins</h1>

<p align="center"><i>Plugins that provide direct access to hardware sensors for movement, environment, positioning, interaction, and health metrics.</i></p>

---

## Motion Sensors Plugin

Provides access to hardware sensors for tracking movement.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade (Includes all motion sensors)
implementation("io.github.shadadman:ksensor-sensors-motion:version")

// Option B: Atomic Micro-Modules (Ultra-Small Footprint - Choose only what you need!)
implementation("io.github.shadadman:ksensor-sensor-accelerometer:version")
implementation("io.github.shadadman:ksensor-sensor-gyroscope:version")
implementation("io.github.shadadman:ksensor-sensor-stepcounter:version")
implementation("io.github.shadadman:ksensor-sensor-motiondetector:version")
```

Required Permissions:
- Android: `ACTIVITY_RECOGNITION` (Required for Step Counter & Motion Detector)
- iOS: `ACTIVITY_RECOGNITION` (Motion & Fitness)

### Android Configuration
Add the following to your `AndroidManifest.xml` if using Step Counter or Motion Detector:
- `android.permission.ACTIVITY_RECOGNITION`

### iOS Configuration
Add the following key to your `Info.plist` if using Step Counter or Motion Detector:
- `NSMotionUsageDescription`: Required for Step Counter and movement detection.

Data Models (Wrapped in `KSensorResponse`):

- Accelerometer: `Accelerometer(values: Vector3)`
- Gyroscope: `Gyroscope(values: Vector3)`
- Step Counter: `StepCounter(steps: Int)`
- Motion Detector: `MotionDetector(type: MotionType)` (Detects Walking, Running, Cycling, etc.)

## Environment Sensors Plugin

Provides data from sensors that monitor the ambient environment, such as pressure, light, proximity, and ambient noise.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade
implementation("io.github.shadadman:ksensor-sensors-environment:version")

// Option B: Atomic Micro-Modules (Zero audio recording permission unless noise is imported!)
implementation("io.github.shadadman:ksensor-sensor-barometer:version")
implementation("io.github.shadadman:ksensor-sensor-light:version")
implementation("io.github.shadadman:ksensor-sensor-proximity:version")
implementation("io.github.shadadman:ksensor-sensor-noise:version")
```

Required Permissions:
- Android/iOS: `RECORD_AUDIO` (Only required if using the `Noise` plugin)

### Android Configuration
Add the following to your `AndroidManifest.xml` if you are using `Noise` plugin:
- `android.permission.RECORD_AUDIO`

### iOS Configuration
Add the following key to your `Info.plist` if you are using `Noise` plugin:
- `NSMicrophoneUsageDescription`: Required for ambient noise measurement.

Data Models (Wrapped in `KSensorResponse`):

- Barometer: `Barometer(pressure: Float)`
- Light: `LightIlluminance(illuminance: Float)`
- Proximity: `Proximity(distanceInCM: Float, isNear: Boolean)`
- Noise: `Noise(dB: Float, isLoud: Boolean, timestamp: Long?)`

## Positioning Sensors Plugin

Provides location services and spatial orientation data.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade
implementation("io.github.shadadman:ksensor-sensors-positioning:version")

// Option B: Atomic Micro-Modules (Ultra-Small Footprint - Choose only what you need!)
implementation("io.github.shadadman:ksensor-sensor-location:version")
implementation("io.github.shadadman:ksensor-sensor-magnetometer:version")
implementation("io.github.shadadman:ksensor-sensor-orientation:version")
implementation("io.github.shadadman:ksensor-sensor-heading:version")
implementation("io.github.shadadman:ksensor-sensor-locationstatus:version")
```

Required Permissions:
- Android/iOS: `LOCATION` (Required for Location & Heading plugins)

### Android Configuration
Add the following to your `AndroidManifest.xml` if using Location or Heading:
- `android.permission.ACCESS_FINE_LOCATION`
- `android.permission.ACCESS_COARSE_LOCATION`

Data Models (Wrapped in `KSensorResponse`):

- Location: `Location(latitude: Double?, longitude: Double?, altitude: Double?)`
- Magnetometer: `Magnetometer(values: Vector3)`
- Orientation: `Orientation(orientation: DeviceOrientation, orientationInt: Int)`
- Heading: `Heading(magneticHeading: Double, trueHeading: Double, deviceHeading: Double, courseOverGround: Double)`
- Location Status: `LocationStatus(isLocationOn: Boolean)`

## Interaction Sensors Plugin

Provides high-level data related to user input gestures and scroll positions.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade
implementation("io.github.shadadman:ksensor-sensors-interaction:version")

// Option B: Atomic Micro-Modules (Ultra-Small Footprint - Choose only what you need!)
implementation("io.github.shadadman:ksensor-sensor-touch:version")
implementation("io.github.shadadman:ksensor-sensor-scroll:version")
```

Required Permissions: None

Data Models (Wrapped in `KSensorResponse`):

- Touch Gestures: `TouchGestures(x: Float, y: Float, type: TouchGestureType)`
- Scroll: `ScrollStatus(horizontalPosition: Float, verticalPosition: Float, isScrolling: Boolean)` (via `scroll()`)

> [!NOTE]
> `scroll()` reports the position of the most recently scrolled native container (Android: `ScrollView`, `HorizontalScrollView`, `RecyclerView`, `ListView`, `WebView`, ...; iOS: any `UIScrollView`). Positions are in pixels on Android and points on iOS. `isScrolling` becomes `false` once scrolling has been idle for 300 ms. 
> 
> **Important:** This scroll observation is for native containers (`AndroidView` and `UIKitView`), **not** Jetpack Compose components. For Jetpack Compose, you can observe scroll position directly using `scrollState.value`.

## Health Sensors Plugin

Provides access to health related data.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade
implementation("io.github.shadadman:ksensor-sensors-health:version")

// Option B: Atomic Micro-Modules (Ultra-Small Footprint - Choose only what you need!)
implementation("io.github.shadadman:ksensor-sensor-heart:version")
```

Required Permissions:
- Android/iOS: `BODY_SENSORS`
- Android/iOS: `CAMERA`

### Android Configuration
Add the following to your `AndroidManifest.xml`:
- `android.permission.BODY_SENSORS`
- `android.permission.CAMERA`
- `android.permission.health.READ_HEART_RATE` (Optional: for Health Connect / API 36+)

### iOS Configuration
Add the following keys to your `Info.plist`:
- `NSCameraUsageDescription`: Required for Camera PPG.
- `NSHealthUpdateUsageDescription` & `NSHealthShareUsageDescription`: Required for HealthKit data.

Data Models (Wrapped in `KSensorResponse`):

- Heart Rate: `HeartRate(heartRate: Float, source: HeartRateSource, confidence: Float, quality: Float)`

### Fallback Strategy & PPG
The Health plugin implements a robust fallback strategy for heart rate detection on phones:
1. **Hardware Sensor**: 
   - Android: Uses the dedicated hardware heart rate sensor if available.
   - iOS: Uses **HealthKit** to retrieve the latest heart rate data (often from a paired Apple Watch).
2. **Camera PPG**: If no hardware sensor data is available, it falls back to **Photoplethysmography (PPG)**.

**What is PPG?**
PPG is a non-invasive method that uses a light source (the phone's flash) and a photodetector (the phone's camera) to measure the volumetric variations of blood circulation. By analyzing the "redness" of your finger over the camera lens, KSensor can estimate user heart rate with high precision using an advanced digital signal processing pipeline (Butterworth filters and adaptive peak detection).

---

<h1 align="center" style="color: #10B981;">⚡ States Plugins</h1>

<p align="center"><i>Plugins for monitoring system states, connectivity, hardware interfaces, and application lifecycle events.</i></p>

---

## Network States Plugin

Provides information about network connectivity and telephony call state on the device.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade
implementation("io.github.shadadman:ksensor-states-network:version")

// Option B: Atomic Micro-Modules (Zero phone state permission unless CallState is imported!)
implementation("io.github.shadadman:ksensor-state-network-connectivity:version")
implementation("io.github.shadadman:ksensor-state-network-activenetwork:version")
implementation("io.github.shadadman:ksensor-state-network-callstate:version")
```

Required Permissions:
- Android: `READ_PHONE_STATE` (Only required if using `callState()`)
- iOS: None (Uses CallKit framework)

### Android Configuration
Add the following to your `AndroidManifest.xml` if using `callState()`:
- `android.permission.READ_PHONE_STATE`

Data Models (Wrapped in `KSensorResponse`):

- Connectivity: `ConnectivityStatus(isConnected: Boolean)`
- Active Network: `CurrentActiveNetwork(activeNetwork: ActiveNetwork)` (Values: WIFI, CELLULAR, NONE)
- Call State: `CallStateStatus(state: CallState, isInCall: Boolean)` (CallState values: IDLE, RINGING, OFFHOOK, UNKNOWN)

## System States Plugin

Provides access to general device system states like battery, volume, locale, screen, and resources.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade
implementation("io.github.shadadman:ksensor-states-system:version")

// Option B: Atomic Micro-Modules (Ultra-Small Footprint - Choose only what you need!)
implementation("io.github.shadadman:ksensor-state-system-battery:version")
implementation("io.github.shadadman:ksensor-state-system-volume:version")
implementation("io.github.shadadman:ksensor-state-system-locale:version")
implementation("io.github.shadadman:ksensor-state-system-screen:version")
implementation("io.github.shadadman:ksensor-state-system-brightness:version")
implementation("io.github.shadadman:ksensor-state-system-lock:version")
implementation("io.github.shadadman:ksensor-state-system-powersave:version")
implementation("io.github.shadadman:ksensor-state-system-storage:version")
implementation("io.github.shadadman:ksensor-state-system-resources:version")
```

Required Permissions: None

Data Models (Wrapped in `KSensorResponse`):

- Battery: `BatteryStatus(levelPercent: Int?, chargingState: ChargingState, health: BatteryHealth?, temperatureC: Float?)`
- Volume: `VolumeStatus(volumePercentage: Int)`
- Locale: `LocaleStatus(languageCode: String, countryCode: String, fullLocaleString: String, displayName: String, isRTL: Boolean)`
- Screen: `ScreenStatus(isScreenOn: Boolean)`
- Brightness: `BrightnessStatus(screenBrightness: Int)`
- Lock: `LockStatus(isDeviceLocked: Boolean)`
- Power Save: `PowerSaveStatus(isPowerSaveMode: Boolean)`
- Storage: `StorageStatus(totalBytes: Long, usedBytes: Long, freeBytes: Long)`
- Resources: `ResourcesStatus(cpuUsagePercent: Double, appCpuUsagePercent: Double, systemLoadAverage: List<Double>, memoryPressure: MemoryPressureLevel, memoryUsage: MemoryUsage)`

## Bluetooth States Plugin

Provides monitoring for BLE connection and discovery events.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade
implementation("io.github.shadadman:ksensor-states-bluetooth:version")

// Option B: Atomic Micro-Modules (Ultra-Small Footprint - Choose only what you need!)
implementation("io.github.shadadman:ksensor-state-bluetooth-connections:version")
implementation("io.github.shadadman:ksensor-state-bluetooth-discoveries:version")
implementation("io.github.shadadman:ksensor-state-bluetooth-audiodevices:version")
```

Required Permissions:
- Android/iOS: `BLUETOOTH`

### Android Configuration
Add the following to your `AndroidManifest.xml`:
- `android.permission.BLUETOOTH_SCAN` (API 31+)
- `android.permission.BLUETOOTH_CONNECT` (API 31+)
- `android.permission.ACCESS_FINE_LOCATION` (Required for discovery on older versions)

Data Models (Wrapped in `KSensorResponse`):

- BLE Connections: `BleConnectionStatus(connectedDevices: List<BleDevice>)`
- BLE Discoveries: `BleDiscoversStatus(discoveredDevices: List<BleDevice>)`
- BLE Device: `BleDevice(id: String, name: String)`

## Lifecycle States Plugin

Tracks the visibility and lifecycle state of the application.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade
implementation("io.github.shadadman:ksensor-states-lifecycle:version")

// Option B: Atomic Micro-Modules (Ultra-Small Footprint - Choose only what you need!)
implementation("io.github.shadadman:ksensor-state-lifecycle-appvisibility:version")
```

Required Permissions: None

Data Models (Wrapped in `KSensorResponse`):

- App Visibility: `AppVisibilityStatus(isAppVisible: Boolean)`

---

<h1 align="center" style="color: #8B5CF6;">🔮 Fused Sensors Plugins</h1>

<p align="center"><i>Higher-level composite plugins that combine multiple raw sensor streams into practical, app-level capabilities with dynamic confidence scoring, quality metrics, and source tracking.</i></p>

---

## Fused Sensor Overview & Architecture

KSensor's Fused Sensor layer sits on top of low-level sensor plugins to produce rich, combined app-level telemetry (motion activity classification, physical posture estimation, 3D spatial orientation confidence, and environmental context summaries) without requiring manual stream composition.

Dependencies:
```kotlin
// Option A: Domain Convenience Facade (Includes all fused plugins)
implementation("io.github.shadadman:ksensor-sensors-fused:version")

// Option B: Atomic Micro-Modules (Ultra-Small Footprint - Choose only what you need!)
implementation("io.github.shadadman:ksensor-sensor-fused-activity:version")
implementation("io.github.shadadman:ksensor-sensor-fused-posture:version")
implementation("io.github.shadadman:ksensor-sensor-fused-3dorientation:version")
implementation("io.github.shadadman:ksensor-sensor-fused-surrounding:version")
```

### Common Fused Model & Confidence Engine
Every fused feature emits a wrapper containing quantitative & qualitative confidence scoring and a breakdown of all contributing active/inactive sensor sources:

- **`FusedConfidence`**:
  - `score`: Quantitative confidence value from `0.0` (0%) to `1.0` (100%).
  - `level`: Categorical confidence level (`LOW`, `MEDIUM`, `HIGH`, `UNKNOWN`).
  - `quality`: Metric indicating data freshness and accuracy (`0.0` to `1.0`).
  - `explanation`: Human-readable description of the confidence calculation.
- **`FusedSourceInfo`**:
  - `pluginId`: Unique identifier of the contributing sensor source (`ACCELEROMETER`, `GYROSCOPE`, `LIGHT`, `LOCATION`, etc.).
  - `isAvailable`: Whether the source plugin is active and emitting telemetry on the current hardware/platform.
  - `weight`: Contribution weight factor (`0.0` to `1.0`).
  - `lastUpdated`: Timestamp of the latest sample received from this source.

---

### Activity Classification Plugin

Combines Motion Detector, Accelerometer, Gyroscope, and Step Counter raw streams to classify user motion activity.

- **Data Model**: `FusedActivity(result: FusedActivityType, confidence: FusedConfidence, sources: List<FusedSourceInfo>)`
- **Activities**: `STATIONARY`, `WALKING`, `RUNNING`, `CYCLING`, `AUTOMOTIVE`, `UNKNOWN`
- **Required Permissions**: Android `ACTIVITY_RECOGNITION`, iOS `NSMotionUsageDescription`

```kotlin
val fusedPlugin = createFusedSensorPlugin()
fusedPlugin.activityClassification().collect { response ->
    val activity = response.data.result
    val confidence = response.data.confidence
    println("Current activity: $activity (Confidence: ${(confidence.score * 100).toInt()}%, Level: ${confidence.level})")
    response.data.sources.forEach { source ->
        println("  Source ${source.pluginId}: available=${source.isAvailable}, weight=${source.weight}")
    }
}
```

### Posture Estimation Plugin

Combines Accelerometer, Gyroscope, Proximity, and System Orientation streams to estimate physical device posture.

- **Data Model**: `FusedPosture(result: FusedPostureType, confidence: FusedConfidence, sources: List<FusedSourceInfo>)`
- **Postures**: `IN_HAND`, `AT_EAR`, `IN_POCKET`, `LYING_DOWN`, `SITTING`, `STANDING`, `UNKNOWN`
- **Required Permissions**: None

```kotlin
val fusedPlugin = createFusedSensorPlugin()
fusedPlugin.postureEstimation().collect { response ->
    val posture = response.data.result
    println("Device posture: $posture")
}
```

### Fused 3D Orientation Plugin

Combines Accelerometer, Gyroscope, Magnetometer, and System Orientation streams to calculate 3D spatial rotation angles (pitch, roll, yaw), orientation classification, and spatial stability.

- **Data Model**: `Fused3DOrientation(orientation: DeviceOrientation, pitchDegrees: Float, rollDegrees: Float, yawDegrees: Float, isStable: Boolean, confidence: FusedConfidence, sources: List<FusedSourceInfo>)`
- **Required Permissions**: None

```kotlin
val fusedPlugin = createFusedSensorPlugin()
fusedPlugin.fused3DOrientation().collect { response ->
    val pitch = response.data.pitchDegrees
    val roll = response.data.rollDegrees
    val isStable = response.data.isStable
    println("Spatial Pitch: $pitch°, Roll: $roll° (Stable: $isStable)")
}
```

### Surrounding Plugin

Combines Motion Detector, Location, Light, Barometer, and Ambient Noise sensors into a unified physical surroundings summary.

- **Data Model**: `FusedSurrounding(environmentState: FusedEnvironmentState, motionState: FusedMotionState, isIndoorEstimate: Boolean, noiseLevelSummary: String, confidence: FusedConfidence, sources: List<FusedSourceInfo>)`
- **Environment States**: `INDOOR`, `OUTDOOR`, `IN_VEHICLE`, `ELEVATED`, `UNKNOWN`
- **Motion States**: `STILL`, `IN_MOTION`, `HIGH_SPEED`, `UNKNOWN`
- **Required Permissions**: Android `ACCESS_FINE_LOCATION`, `RECORD_AUDIO`; iOS `NSLocationWhenInUseUsageDescription`, `NSMicrophoneUsageDescription`

```kotlin
val fusedPlugin = createFusedSensorPlugin()
fusedPlugin.fusedSurrounding().collect { response ->
    val env = response.data.environmentState
    val noise = response.data.noiseLevelSummary
    val isIndoor = response.data.isIndoorEstimate
    println("Environment: $env | Noise: $noise | Indoor: $isIndoor")
}
```

---

<h1 align="center" style="color: #3B82F6;">⚡ Fused State Plugins</h1>

<p align="center"><i>Higher-level composite plugins that combine system states (audio devices, call state, volume, connectivity, active network, brightness, lock, power save) into smart application-level state intelligence.</i></p>

Dependencies:
```kotlin
// Option A: Domain Convenience Facade (Includes all fused state plugins)
implementation("io.github.shadadman:ksensor-states-fused:version")

// Option B: Atomic Fused State Modules
implementation("io.github.shadadman:ksensor-state-fused-media:version")
implementation("io.github.shadadman:ksensor-state-fused-network:version")
implementation("io.github.shadadman:ksensor-state-fused-usability:version")
```

### Fused Media & Audio Routing Plugin
Combines Audio Devices, Call State, and Volume status to determine optimal audio routing (`HEADPHONE_MEDIA`, `BLUETOOTH_AUDIO`, `SPEAKER_PHONE_CALL`, `MUTED_OR_DEFAULT`).

### Fused Network Reliability Plugin
Combines Connectivity status and Active Network stream to classify connection reliability (`HIGH_SPEED_UNMETERED`, `SECURE_VPN_ACTIVE`, `METERED_CELLULAR`, `OFFLINE`).

### Fused Reader & Night Usability Plugin
Combines Screen Brightness, Device Lock status, and Power Save state to detect user reading/night modes (`NIGHT_READING_MODE`, `DAYTIME_ACTIVE`, `IDLE_SCREEN_OFF`).

---

## Basic Usage

1. Register your plugin implementation.
2. Use the `KSensor` registry to retrieve the plugin and observe its data using Kotlin Flow.

Example to observe using `State`:
```kotlin
@Composable
fun OrientationSampleUsingState() {
    // Register a plugin
    val plugin = remember {
        KSensor.get<PositioningPlugin>(PluginId.POSITIONING)
            ?: createPositioningPlugin().also { KSensor.register(it) }
    }

    // Use state
    val orientation by plugin.orientation().collectAsState(null)

    println("OrientationData as state: ${orientation?.data}")
}
```
Example to observe using `Effect`:
```kotlin
@Composable
fun OrientationSampleUsingEffect() {
    // Register a plugin
    val plugin = remember {
        KSensor.get<PositioningPlugin>(PluginId.POSITIONING)
            ?: createPositioningPlugin().also { KSensor.register(it) }
    }

    // Use effect
    LaunchedEffect(plugin) {
        plugin.orientation().collect {
            println("OrientationData in effect: ${it.data}")
        }
    }
}
```

Example using Atomic Micro-Module directly:
```kotlin
// Directly observe step counter with minimal binary footprint!
val stepCounterPlugin = remember {
    createStepCounterPlugin().also { KSensor.register(it) }
}
val steps by stepCounterPlugin.observe().collectAsState(null)
```

Example to unregister a plugin:
```kotlin
KSensor.unregister(PluginId.POSITIONING)
```

---

## Plugin Lifecycle & Health Diagnostics API

KSensor exposes a first-class health and lifecycle reporting API for every plugin so developers can inspect whether a sensor is active, idle, failed, unsupported, or blocked by missing permissions without reading native system logs.

### PluginStatus States

| Status | Description |
| :--- | :--- |
| **READY** | Registered, supported, permissions granted, ready to observe. |
| **ACTIVE** | Actively observing or emitting sensor data / state updates. |
| **IDLE** | Registered but currently idle / not actively observing. |
| **UNSUPPORTED** | Not supported on the current platform type or missing device hardware. |
| **BLOCKED_BY_PERMISSION** | Required runtime permissions are missing or denied. |
| **ERROR** | Encountered a runtime exception during setup or observation. |

### Inspecting & Observing Diagnostics

```kotlin
// 1. Observe real-time diagnostics map for all registered plugins
val diagnosticsMap by KSensor.diagnosticsFlow.collectAsState()

// 2. Query snapshot or filter by PluginStatus
val readyPlugins: List<PluginDiagnostics> = KSensor.filterStatus(PluginStatus.READY)
val blockedPlugins: List<PluginDiagnostics> = KSensor.filterStatus(PluginStatus.BLOCKED_BY_PERMISSION)

// 3. Inspect a specific plugin's health
val locationDiagnostics: PluginDiagnostics? = KSensor.diagnostics(PluginId.LOCATION)
if (locationDiagnostics?.status == PluginStatus.UNSUPPORTED) {
    println("Location unsupported reason: ${locationDiagnostics.unsupportedReason}")
}

// 4. Attach a global diagnostics observer or sink
KSensor.addDiagnosticsObserver { diag ->
    println("[${diag.pluginId}] Status changed to ${diag.status}")
    if (diag.lastErrorMessage != null) {
        println("Error message: ${diag.lastErrorMessage}")
    }
}

// 5. Re-check permissions and platform availability at runtime
KSensor.refreshDiagnostics()
```

---

## Permissions Handling

Some plugins require system permissions to function. Each plugin exposes a `requiredPermissions` list indicating what it needs, as well as `permissionMetadata` providing structured platform-level details (such as `minSdkVersion`/`maxSdkVersion` for Android and `Info.plist` usage description keys for iOS).

### Auto-Generated Permission Manifest Templates

Instead of manually writing `AndroidManifest.xml` tags and iOS `Info.plist` usage descriptions, KSensor provides pure helper functions in the Core module to generate template-ready permission entries for all registered plugins (or a specified list of plugins).

```kotlin
// Generate AndroidManifest.xml uses-permission tags
val androidManifestSnippet: String = KSensor.permissionManifest(
    includeOptional = true,
    includeComments = true
)

// Generate iOS Info.plist usage description entries
val iosInfoPlistSnippet: String = KSensor.iosInfoPlistEntries(
    includeOptional = true,
    includeComments = true
)

// Debug utility to print permission entries for all registered plugins to console
KSensor.printPermissionManifests()
```

---

## Live Benchmarking & Performance Telemetry

KSensor comes equipped with a zero-allocation, low-overhead **Live Telemetry & Benchmarking Engine** (`BenchmarkMonitor`). It enables developers and performance engineers to monitor live sensor event frequencies (Hz / EPS), emission-to-collector delays (latencies in ms), and active heap memory footprint across Android and iOS.

<p align="center">
  <img src="ksensor_benchmarks.png" alt="KSensor Live Benchmarking Dashboard" width="1000" style="border-radius: 12px; border: 1px solid #334155;"/>
</p>

### Features:
- **Real-Time Event Rate (Hz / EPS)**: Tracks per-second emission rates across all active sensor and state streams.
- **Sub-Millisecond Latency Tracking**: Computes minimum, maximum, and average latencies (`eventTimestamp` vs. collector time).
- **Process Heap Overhead**: Live tracking of physical memory consumption (< 1.8 MB Heap).
- **Flow Extension**: Simply attach `.benchmark(pluginId)` to any `Flow<KSensorResponse<T>>`.

### Observing Live Telemetry

```kotlin
// 1. Observe real-time global benchmark reports (emitted every 1000ms)
val benchmarkReportState = KSensor.benchmark.observeReport(sampleIntervalMs = 1000L)
    .collectAsState(initial = null)

val report = benchmarkReportState.value
println("Active Streams: ${report?.activePluginsCount}")
println("Total Events Rate: ${report?.totalEventsPerSecond} Hz")
println("Average Latency: ${report?.averageLatencyMs} ms")
println("Heap Memory: ${report?.memoryUsageMb} MB")

// 2. Benchmark an individual sensor flow
val accelerometerPlugin = createAccelerometerPlugin()
accelerometerPlugin.observe()
    .benchmark(PluginId.ACCELEROMETER)
    .collect { response ->
        // Handle accelerometer data
    }

// 3. Synchronous Telemetry Snapshot
val snapshot: BenchmarkReport = KSensor.benchmark.getSnapshot()
```

### Benchmark Results Overview

| Sensor / Plugin | Max Sampling Rate (Hz) | Average Latency (ms) | Heap Memory Overhead (MB) |
| :--- | :---: | :---: | :---: |
| **Accelerometer** | 100.0 Hz | 0.32 ms | 0.08 MB |
| **Gyroscope** | 90.0 Hz | 0.35 ms | 0.08 MB |
| **Touch Gestures** | 60.0 Hz | 0.28 ms | 0.05 MB |
| **Magnetometer** | 50.0 Hz | 0.41 ms | 0.06 MB |
| **Heart Rate PPG** | 30.0 Hz | 0.55 ms | 0.12 MB |
| **Location & Positioning** | 10.0 Hz | 0.62 ms | 0.04 MB |
| **System States / Battery** | 1.0 Hz | 0.15 ms | 0.02 MB |

---

## License

Copyright (c) 2026 KSensor

Permission to use, copy, modify, and/or distribute this software for any purpose
with or without fee is hereby granted.

THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES
WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR
ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN
ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.
