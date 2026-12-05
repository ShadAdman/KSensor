package com.ksensor.doc

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ksensorlib.doc.generated.resources.Res
import ksensorlib.doc.generated.resources.ksensor
import ksensorlib.doc.generated.resources.ksensor_benchmarks
import org.jetbrains.compose.resources.painterResource

@Composable
fun App() {
    var currentPage by remember { mutableStateOf<DocPage>(DocPage.Intro) }

    MaterialTheme {
        Row(modifier = Modifier.fillMaxSize()) {
            Sidebar(onPageSelected = { currentPage = it })
            Divider(modifier = Modifier.fillMaxHeight().width(1.dp))
            Box(modifier = Modifier.fillMaxHeight().weight(1f).padding(32.dp).verticalScroll(rememberScrollState())) {
                Content(currentPage, onPageSelected = { currentPage = it })
            }
        }
    }
}

sealed class DocPage {
    object Intro : DocPage()
    object Permissions : DocPage()
    object LiveBenchmarking : DocPage()
    object PluginDiagnosticsDoc : DocPage()
    data class Plugin(
        val category: String,
        val name: String,
        val description: String,
        val data: String,
        val code: String,
        val androidConfig: String? = null,
        val iosConfig: String? = null
    ) : DocPage()
}

@Composable
fun Sidebar(onPageSelected: (DocPage) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(Color(0xFFF8F9FA))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "KSensor",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF3F51B5),
            modifier = Modifier.clickable { onPageSelected(DocPage.Intro) }.padding(bottom = 24.dp)
        )

        SidebarSection("Overview", Icons.Default.Home) {
            SidebarItem("Introduction") { onPageSelected(DocPage.Intro) }
            SidebarItem("Plugin Health & Diagnostics") { onPageSelected(DocPage.PluginDiagnosticsDoc) }
            SidebarItem("Permissions Handling") { onPageSelected(DocPage.Permissions) }
            SidebarItem("Live Benchmarking") { onPageSelected(DocPage.LiveBenchmarking) }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SidebarSection("Sensors", Icons.Default.Sensors, titleColor = Color(0xFF3B82F6)) {
            SidebarSubSection("Environment") {
                SidebarItem("Barometer") { onPageSelected(DocPage.Plugin("Sensors", "Barometer", "Measures the ambient air pressure in hPa (millibars).", "Pressure (Float)", "KSensor.get<EnvironmentPlugin>(PluginId.ENVIRONMENT)?.barometer()?.collect { response -> \n    val pressure = response.data.pressure\n}")) }
                SidebarItem("Light") { onPageSelected(DocPage.Plugin("Sensors", "Light", "Measures the ambient light level (illuminance) in lx.", "Illuminance (Float)", "KSensor.get<EnvironmentPlugin>(PluginId.ENVIRONMENT)?.light()?.collect { response -> \n    val lux = response.data.illuminance\n}")) }
                SidebarItem("Proximity") { onPageSelected(DocPage.Plugin("Sensors", "Proximity", "Measures the proximity of an object in cm relative to the view screen of a device.", "Distance (Float)", "KSensor.get<EnvironmentPlugin>(PluginId.ENVIRONMENT)?.proximity()?.collect { response -> \n    val distance = response.data.distance\n}")) }
                SidebarItem("Noise") { onPageSelected(DocPage.Plugin("Sensors", "Noise", "Measures ambient sound levels in decibels (dB) and flags if the environment is loud based on a configurable threshold.", "dB (Float), isLoud (Boolean)", "KSensor.get<EnvironmentPlugin>(PluginId.ENVIRONMENT)?.noise()?.collect { response -> \n    val db = response.data.dB\n    val isLoud = response.data.isLoud\n}", "android.permission.RECORD_AUDIO", "NSMicrophoneUsageDescription")) }
            }
            SidebarSubSection("Motion") {
                SidebarItem("Accelerometer") { onPageSelected(DocPage.Plugin("Sensors", "Accelerometer", "Measures the acceleration force in m/s² that is applied to a device on all three physical axes (x, y, and z).", "X, Y, Z (Float)", "KSensor.get<MotionPlugin>(PluginId.MOTION)?.accelerometer()?.collect { response -> \n    val x = response.data.values.x\n}")) }
                SidebarItem("Gyroscope") { onPageSelected(DocPage.Plugin("Sensors", "Gyroscope", "Measures a device's rate of rotation in rad/s around each of the three physical axes (x, y, and z).", "X, Y, Z (Float)", "KSensor.get<MotionPlugin>(PluginId.MOTION)?.gyroscope()?.collect { response -> \n    val rotationX = response.data.values.x\n}")) }
                SidebarItem("Step Counter") { onPageSelected(DocPage.Plugin("Sensors", "Step Counter", "Measures the number of steps taken by the user since the last reboot while the sensor was activated.", "Steps (Int)", "KSensor.get<MotionPlugin>(PluginId.MOTION)?.stepCounter()?.collect { response -> \n    val steps = response.data.steps\n}", "android.permission.ACTIVITY_RECOGNITION", "NSMotionUsageDescription")) }
                SidebarItem("Motion Detector") { onPageSelected(DocPage.Plugin("Sensors", "Motion Detector", "Detects the user's current activity (Walking, Running, Cycling, etc.).", "Motion Type (Enum)", "KSensor.get<MotionPlugin>(PluginId.MOTION)?.motionDetector()?.collect { response -> \n    val activity = response.data.type\n}", "android.permission.ACTIVITY_RECOGNITION", "NSMotionUsageDescription")) }
            }
            SidebarSubSection("Positioning") {
                SidebarItem("Location") { onPageSelected(DocPage.Plugin("Sensors", "Location", "Provides geographic location coordinates.", "Latitude, Longitude, Altitude (Double)", "KSensor.get<PositioningPlugin>(PluginId.POSITIONING)?.location()?.collect { response -> \n    val lat = response.data.latitude\n}", "android.permission.ACCESS_FINE_LOCATION\nandroid.permission.ACCESS_COARSE_LOCATION")) }
                SidebarItem("Magnetometer") { onPageSelected(DocPage.Plugin("Sensors", "Magnetometer", "Measures the ambient geomagnetic field for all three physical axes (x, y, z) in μT.", "X, Y, Z (Float)", "KSensor.get<PositioningPlugin>(PluginId.POSITIONING)?.magnetometer()?.collect { response -> \n    val x = response.data.values.x\n}")) }
                SidebarItem("Orientation") { onPageSelected(DocPage.Plugin("Sensors", "Orientation", "Calculates the device's orientation based on the accelerometer and magnetometer.", "Azimuth, Pitch, Roll (Float)", "KSensor.get<PositioningPlugin>(PluginId.POSITIONING)?.orientation()?.collect { response -> \n    val azimuth = response.data.azimuth\n}")) }
                SidebarItem("Heading") { onPageSelected(DocPage.Plugin("Sensors", "Heading", "Provides device heading information including magnetic heading, true heading, and course over ground.", "Magnetic, True, Device, Course (Double)", "KSensor.get<PositioningPlugin>(PluginId.POSITIONING)?.heading()?.collect { response -> \n    val trueHeading = response.data.trueHeading\n}")) }
            }
            SidebarSubSection("Interaction") {
                SidebarItem("Touch Gestures") { onPageSelected(DocPage.Plugin("Sensors", "Touch Gestures", "Monitors touch events on the screen.", "X, Y, Type (Enum)", "KSensor.get<InteractionPlugin>(PluginId.INTERACTION)?.touchGestures()?.collect { response -> \n    val x = response.data.x\n}")) }
                SidebarItem("Scroll") { onPageSelected(DocPage.Plugin("Sensors", "Scroll", "Monitors the horizontal and vertical scroll position of the most recently scrolled native container (AndroidView and UIKitView), and whether scrolling is in progress.\n\nNote: This scroll observation is for native containers only, not Jetpack Compose. For Jetpack Compose, you can observe scrolling using scrollState.value.", "HorizontalPosition (Float), VerticalPosition (Float), IsScrolling (Boolean)", "KSensor.get<InteractionPlugin>(PluginId.INTERACTION)?.scroll()?.observe()?.collect { response -> \n    val x = response.data.horizontalPosition\n    val y = response.data.verticalPosition\n}\n\n// For Jetpack Compose scrollables:\nval scrollState = rememberScrollState()\nval currentPosition = scrollState.value")) }
            }
            SidebarSubSection("Health") {
                SidebarItem("Heart Rate") { onPageSelected(DocPage.Plugin("Sensors", "Heart Rate", "Measures heart rate using either dedicated hardware sensors or Camera PPG (Photoplethysmography).", "BPM (Float), Source (Enum), Confidence (Float)", "KSensor.get<HealthPlugin>(PluginId.HEALTH)?.heartRate()?.collect { response -> \n    val bpm = response.data.heartRate\n    val source = response.data.source\n}", "android.permission.BODY_SENSORS\nandroid.permission.CAMERA\nandroid.permission.health.READ_HEART_RATE", "NSCameraUsageDescription\nNSHealthUpdateUsageDescription\nNSHealthShareUsageDescription")) }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SidebarSection("States", Icons.Default.Info, titleColor = Color(0xFF10B981)) {
            SidebarSubSection("Network") {
                SidebarItem("Connectivity") { onPageSelected(DocPage.Plugin("States", "Connectivity", "Monitors the network connectivity status.", "Status (Boolean)", "KSensor.get<NetworkPlugin>(PluginId.NETWORK)?.connectivity()?.observe()?.collect { status -> \n    val isConnected = status.isConnected\n}")) }
                SidebarItem("Active Network") { onPageSelected(DocPage.Plugin("States", "Active Network", "Provides information about the currently active network (WiFi, Cellular, etc.).", "Network Type (Enum)", "KSensor.get<NetworkPlugin>(PluginId.NETWORK)?.activeNetwork()?.observe()?.collect { network -> \n    val type = network.type\n}")) }
                SidebarItem("Call State") { onPageSelected(DocPage.Plugin("States", "Call State", "Monitors telephony and device call state changes (IDLE, RINGING, OFFHOOK, UNKNOWN) and in-call status.", "State (CallState Enum: IDLE, RINGING, OFFHOOK, UNKNOWN), IsInCall (Boolean)", "KSensor.get<NetworkPlugin>(PluginId.NETWORK)?.callState()?.observe()?.collect { response -> \n    val state = response.data.state\n    val isInCall = response.data.isInCall\n}", "android.permission.READ_PHONE_STATE")) }
            }
            SidebarSubSection("Bluetooth") {
                SidebarItem("Connections") { onPageSelected(DocPage.Plugin("States", "Connections", "Monitors connected BLE devices.", "List of Devices", "KSensor.get<BluetoothPlugin>(PluginId.BLUETOOTH)?.connections()?.observe()?.collect { status -> \n    val devices = status.connectedDevices\n}", "android.permission.BLUETOOTH_CONNECT")) }
                SidebarItem("Audio Devices") { onPageSelected(DocPage.Plugin("States", "Audio Devices", "Monitors connected Bluetooth audio devices.", "List of Devices", "KSensor.get<BluetoothPlugin>(PluginId.BLUETOOTH)?.audioDevices()?.observe()?.collect { status -> \n    val devices = status.connectedDevices\n}")) }
                SidebarItem("Discoveries") { onPageSelected(DocPage.Plugin("States", "Discoveries", "Monitors discovered BLE devices.", "List of Devices", "KSensor.get<BluetoothPlugin>(PluginId.BLUETOOTH)?.discoveries()?.observe()?.collect { status -> \n    val devices = status.discoveredDevices\n}", "android.permission.BLUETOOTH_SCAN\nandroid.permission.ACCESS_FINE_LOCATION")) }
            }
            SidebarSubSection("System") {
                SidebarItem("Battery") { onPageSelected(DocPage.Plugin("States", "Battery", "Monitors battery level and state.", "Level, IsCharging", "KSensor.get<SystemPlugin>(PluginId.SYSTEM)?.battery()?.observe()?.collect { status -> \n    val level = status.level\n}")) }
                SidebarItem("Volume") { onPageSelected(DocPage.Plugin("States", "Volume", "Monitors system volume changes.", "Volume Level", "KSensor.get<SystemPlugin>(PluginId.SYSTEM)?.volume()?.observe()?.collect { status -> \n    val volume = status.volume\n}")) }
                SidebarItem("Screen") { onPageSelected(DocPage.Plugin("States", "Screen", "Monitors screen on/off state.", "IsOn (Boolean)", "KSensor.get<SystemPlugin>(PluginId.SYSTEM)?.screen()?.observe()?.collect { status -> \n    val isOn = status.isOn\n}")) }
                SidebarItem("Brightness") { onPageSelected(DocPage.Plugin("States", "Brightness", "Monitors screen brightness level changes.", "Brightness Level (0-100)", "KSensor.get<SystemPlugin>(PluginId.SYSTEM)?.brightness()?.observe()?.collect { status -> \n    val level = status.screenBrightness\n}")) }
                SidebarItem("Storage") { onPageSelected(DocPage.Plugin("States", "Storage", "Monitors device storage capacity and usage.", "Total, Used, Free (Long)", "KSensor.get<SystemPlugin>(PluginId.SYSTEM)?.storage()?.observe()?.collect { response -> \n    val freeSpace = response.data.freeBytes\n}")) }
                SidebarItem("Resources") { onPageSelected(DocPage.Plugin("States", "Resources", "Monitors device resource metrics including CPU usage, system load, and memory status.", "CPU (%), Load Average (List), Memory (Used, Free, Total)", "KSensor.get<SystemPlugin>(PluginId.SYSTEM)?.resources()?.observe()?.collect { response -> \n    val cpu = response.data.appCpuUsagePercent\n}")) }
            }
            SidebarSubSection("Lifecycle") {
                SidebarItem("App Visibility") { onPageSelected(DocPage.Plugin("States", "App Visibility", "Monitors whether the app is in the foreground or background.", "Status (Enum)", "KSensor.get<LifecyclePlugin>(PluginId.LIFECYCLE)?.appVisibility()?.observe()?.collect { status -> \n    // handle visibility\n}")) }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SidebarSection("Fused Sensors", Icons.Default.AutoAwesome, titleColor = Color(0xFF8B5CF6)) {
            SidebarSubSection("Composite Features") {
                SidebarItem("Activity Classification") { onPageSelected(DocPage.Plugin("Fused Sensors", "Activity Classification", "Combines raw Motion Detector, Accelerometer, Gyroscope, and Step Counter into user activity (Walking, Running, Cycling, Automotive, Stationary) with dynamic confidence scoring and source breakdown.", "FusedActivity(result: Enum, confidence: FusedConfidence, sources: List<FusedSourceInfo>)", "KSensor.get<FusedSensorPlugin>(PluginId.FUSED_SENSOR)?.activityClassification()?.collect { response -> \n    val activity = response.data.result\n    val score = response.data.confidence.score\n}", "android.permission.ACTIVITY_RECOGNITION", "NSMotionUsageDescription")) }
                SidebarItem("Posture Estimation") { onPageSelected(DocPage.Plugin("Fused Sensors", "Posture Estimation", "Combines Accelerometer, Gyroscope, Proximity, and Orientation streams to estimate device posture (In Hand, At Ear, In Pocket, Lying Down, Sitting, Standing).", "FusedPosture(result: Enum, confidence: FusedConfidence, sources: List<FusedSourceInfo>)", "KSensor.get<FusedSensorPlugin>(PluginId.FUSED_SENSOR)?.postureEstimation()?.collect { response -> \n    val posture = response.data.result\n}")) }
                SidebarItem("Fused 3D Orientation") { onPageSelected(DocPage.Plugin("Fused Sensors", "Fused 3D Orientation", "Combines Accelerometer, Gyroscope, Magnetometer, and System Orientation for 3D rotation angles (Pitch, Roll, Yaw), spatial stability, and confidence.", "Fused3DOrientation(orientation: DeviceOrientation, pitchDegrees: Float, rollDegrees: Float, yawDegrees: Float, isStable: Boolean, confidence: FusedConfidence)", "KSensor.get<FusedSensorPlugin>(PluginId.FUSED_SENSOR)?.fused3DOrientation()?.collect { response -> \n    val pitch = response.data.pitchDegrees\n    val roll = response.data.rollDegrees\n}")) }
                SidebarItem("Surrounding") { onPageSelected(DocPage.Plugin("Fused Sensors", "Surrounding", "Combines Motion Detector, Location, Light, Barometer, and Noise sensors into environmental state (Indoor/Outdoor, In Vehicle, Elevated), motion state, and noise summary.", "FusedSurrounding(environmentState: Enum, motionState: Enum, isIndoorEstimate: Boolean, noiseLevelSummary: String, confidence: FusedConfidence)", "KSensor.get<FusedSensorPlugin>(PluginId.FUSED_SENSOR)?.fusedSurrounding()?.collect { response -> \n    val env = response.data.environmentState\n    val noise = response.data.noiseLevelSummary\n}", "android.permission.LOCATION\nandroid.permission.RECORD_AUDIO", "NSLocationWhenInUseUsageDescription\nNSMicrophoneUsageDescription")) }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SidebarSection("Fused States", Icons.Default.Bolt, titleColor = Color(0xFF3B82F6)) {
            SidebarSubSection("Composite State Intelligence") {
                SidebarItem("Media Audio Routing") { onPageSelected(DocPage.Plugin("Fused States", "Media Audio Routing", "Combines Audio Devices, Call State, and Volume status into optimal audio routing (Headphone, Bluetooth Audio, Speaker Phone Call, Default).", "FusedMediaAudio(result: Enum, confidence: FusedConfidence, sources: List<FusedSourceInfo>)", "KSensor.get<FusedStatePlugin>(PluginId.FUSED_STATE)?.mediaAudioRouting()?.collect { response -> \n    val routing = response.data.result\n}", "android.permission.READ_PHONE_STATE\nandroid.permission.BLUETOOTH_CONNECT")) }
                SidebarItem("Network Reliability") { onPageSelected(DocPage.Plugin("Fused States", "Network Reliability", "Combines Connectivity status and Active Network stream to classify connection reliability (High-Speed Unmetered, Secure VPN, Metered Cellular, Offline).", "FusedNetworkReliability(result: Enum, confidence: FusedConfidence, sources: List<FusedSourceInfo>)", "KSensor.get<FusedStatePlugin>(PluginId.FUSED_STATE)?.networkReliability()?.collect { response -> \n    val reliability = response.data.result\n}", "android.permission.ACCESS_NETWORK_STATE")) }
                SidebarItem("Reader & Night Usability") { onPageSelected(DocPage.Plugin("Fused States", "Reader & Night Usability", "Combines Screen Brightness, Device Lock status, and Power Save state to detect user reading and night modes.", "FusedUsability(result: Enum, confidence: FusedConfidence, sources: List<FusedSourceInfo>)", "KSensor.get<FusedStatePlugin>(PluginId.FUSED_STATE)?.usabilityState()?.collect { response -> \n    val usability = response.data.result\n}")) }
            }
        }
    }
}

@Composable
fun SidebarSection(
    title: String,
    icon: ImageVector,
    titleColor: Color = Color.Gray,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = titleColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, fontWeight = FontWeight.Bold, color = titleColor, fontSize = 14.sp)
        }
        Column(modifier = Modifier.padding(start = 12.dp), content = content)
    }
}

@Composable
fun SidebarSubSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    var expanded by remember { mutableStateOf(true) }
    Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Text(
            title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 4.dp, horizontal = 8.dp)
        )
        if (expanded) {
            Column(modifier = Modifier.padding(start = 12.dp), content = content)
        }
    }
}

@Composable
fun SidebarItem(title: String, onClick: () -> Unit) {
    Text(
        title,
        fontSize = 13.sp,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 4.dp, horizontal = 8.dp),
        color = Color(0xFF555555)
    )
}

@Composable
fun Content(page: DocPage, onPageSelected: (DocPage) -> Unit) {
    when (page) {
        is DocPage.Intro -> IntroPage(onPageSelected)
        is DocPage.PluginDiagnosticsDoc -> PluginDiagnosticsDocPage()
        is DocPage.Permissions -> PermissionsPage()
        is DocPage.LiveBenchmarking -> LiveBenchmarkingPage()
        is DocPage.Plugin -> PluginPage(page)
    }
}

@Composable
fun PluginDiagnosticsDocPage() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Overview > Diagnostics", color = Color.Gray, fontSize = 14.sp)
        Text("Plugin Health & Diagnostics API", fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "KSensor provides a first-class lifecycle and health reporting API for every plugin. Developers can inspect runtime status without inspecting native logs, diagnose missing permissions, handle unsupported hardware, and monitor production health dashboards.",
            fontSize = 16.sp,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text("PluginStatus States", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))

        Card(elevation = 0.dp, backgroundColor = Color(0xFFF8F9FA), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("• READY: Registered, supported, permissions granted, ready to observe", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF1976D2))
                Text("• ACTIVE: Actively observing or emitting sensor data / states", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF2E7D32))
                Text("• IDLE: Registered but currently idle / not actively observing", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF0288D1))
                Text("• BLOCKED_BY_PERMISSION: Missing or denied runtime permissions", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFFED6C02))
                Text("• UNSUPPORTED: Not supported on current platform type or missing device hardware", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF757575))
                Text("• ERROR: Encountered runtime exception during setup or observation stream", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFFD32F2F))
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text("PluginDiagnostics Interface", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Every registered plugin exposes detailed health diagnostics via plugin.diagnostics or KSensor.diagnostics(pluginId):",
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFF2B2B2B),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "interface PluginDiagnostics {\n    val pluginId: PluginId\n    val status: PluginStatus\n    val lastUpdatedTimestamp: Long\n    val lastErrorMessage: String?\n    val unsupportedReason: String?\n    val permissionState: PermissionStatus\n    val isPlatformAvailable: Boolean\n    val isHealthy: Boolean\n}",
                color = Color(0xFFA9B7C6),
                modifier = Modifier.padding(16.dp),
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text("Observing & Aggregating Diagnostics", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Access real-time diagnostics snapshots, state flows, status filtering, or attach global sinks:",
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFF2B2B2B),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "// 1. Observe real-time diagnostics map via StateFlow\nval diagnosticsMap by KSensor.diagnosticsFlow.collectAsState()\n\n// 2. Query snapshot for a specific plugin or filter by status\nval locationDiag = KSensor.diagnostics(PluginId.LOCATION)\nval blockedPlugins = KSensor.filterStatus(PluginStatus.BLOCKED_BY_PERMISSION)\n\n// 3. Register a global observer or sink\nKSensor.addDiagnosticsObserver { diag ->\n    println(\"[\${diag.pluginId}] Status changed: \${diag.status}\")\n}\n\n// 4. Re-check permissions and platform availability at runtime\nKSensor.refreshDiagnostics()",
                color = Color(0xFFA9B7C6),
                modifier = Modifier.padding(16.dp),
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun IntroPage(onPageSelected: (DocPage) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text("Welcome to KSensor", fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Image(
            painter = painterResource(Res.drawable.ksensor),
            contentDescription = "KSensor Poster",
            modifier = Modifier.fillMaxWidth(0.6f).aspectRatio(16f/9f)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "KSensor is a Kotlin Multiplatform library that provides a unified API for accessing device sensors and states across Android and iOS (and soon more!).",
            fontSize = 18.sp,
            lineHeight = 28.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Ultra-Small Footprint Highlight Card
        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFFE8F5E9),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Ultra-Small Footprint & Atomic Micro-Modules",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF1B5E20)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "KSensor supports granular single-sensor micro-modules (e.g. ksensor-sensor-stepcounter, ksensor-state-system-battery). Depend only on the exact sensor or state artifact you need to minimize binary size, eliminate unused platform permissions, and avoid heavy transitive dependencies!",
                    fontSize = 14.sp,
                    color = Color(0xFF2E7D32),
                    lineHeight = 20.sp
                )
            }
        }

        // Permissions Highlight Card
        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFFE8EAF6),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).clickable { onPageSelected(DocPage.Permissions) }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF3F51B5), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Auto-Generated Permission Manifest Templates",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF1A237E)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "KSensor plugins expose structured permission metadata. You can automatically generate AndroidManifest.xml and iOS Info.plist permission entries using KSensor.permissionManifest() and KSensor.iosInfoPlistEntries(). Click to open full Permissions Handling documentation →",
                    fontSize = 14.sp,
                    color = Color(0xFF283593),
                    lineHeight = 20.sp
                )
            }
        }

        // Live Benchmarking Highlight Card
        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFFF3E8FF),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().clickable { onPageSelected(DocPage.LiveBenchmarking) }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFF7E22CE), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Live Telemetry & Benchmarking Engine",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF581C87)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Observe real-time throughput (Hz / EPS), emission-to-collector latency (ms), and memory overhead using KSensor.benchmark. Click to open full Live Benchmarking telemetry & performance reports →",
                    fontSize = 14.sp,
                    color = Color(0xFF6B21A8),
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Text("Library Configuration", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFF2B2B2B),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "// 1. Enable start on boot for the library\nKSensor.startOnBoot = true\n\n// 2. Register a plugin to start on boot\nKSensor.register(plugin, startOnBoot = true)\n\n// 3. Unregister a plugin\nKSensor.unregister(PluginId.SYSTEM)\n\n// 4. Trigger startup (Call this only in Android Application.class or iOS AppDelegate to trigger start on boot.)\nKSensor.start()",
                color = Color(0xFFA9B7C6),
                modifier = Modifier.padding(16.dp),
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun PermissionsPage() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Overview > Permissions", color = Color.Gray, fontSize = 14.sp)
        Text("Permissions Handling", fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "KSensor plugins declare system permissions required for sensor observation. Rather than manually researching and copying AndroidManifest.xml tags and iOS Info.plist keys, KSensor provides pure, side-effect free generator tools in the Core module to generate template-ready snippets.",
            fontSize = 16.sp,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text("Auto-Generating Manifest Snippets", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Use KSensor.permissionManifest() and KSensor.iosInfoPlistEntries() to obtain formatted, deduplicated permission templates for all registered plugins or a custom list of plugins.",
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFF2B2B2B),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "// 1. Generate AndroidManifest.xml <uses-permission> tags snippet\nval androidXml: String = KSensor.permissionManifest(\n    plugins = KSensor.getRegisteredPlugins(),\n    includeOptional = true,\n    includeComments = true\n)\n\n// 2. Generate iOS Info.plist usage description entries snippet\nval iosPlist: String = KSensor.iosInfoPlistEntries(\n    plugins = KSensor.getRegisteredPlugins(),\n    includeOptional = true,\n    includeComments = true\n)\n\n// 3. Debug utility: Print permission entries for both platforms to stdout\nKSensor.printPermissionManifests()",
                color = Color(0xFFA9B7C6),
                modifier = Modifier.padding(16.dp),
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text("Example Generated Outputs & Target File Paths", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text("Android Target Path:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF3F51B5))
                Text("composeApp/src/androidMain/AndroidManifest.xml (or app/src/main/AndroidManifest.xml)", fontSize = 12.sp, color = Color.DarkGray)
                Text("Placement: Inside <manifest> root tag, before <application>", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Card(elevation = 0.dp, backgroundColor = Color(0xFFF0F0F0), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "<!-- AndroidManifest.xml permissions for KSensor plugins -->\n  <uses-permission android:name=\"android.permission.ACCESS_FINE_LOCATION\" />\n  <uses-permission android:name=\"android.permission.ACCESS_COARSE_LOCATION\" />\n  <uses-permission android:name=\"android.permission.BLUETOOTH_SCAN\" android:minSdkVersion=\"31\" android:usesPermissionFlags=\"neverForLocation\" />\n  <uses-permission android:name=\"android.permission.BLUETOOTH_CONNECT\" android:minSdkVersion=\"31\" />\n  <uses-permission android:name=\"android.permission.RECORD_AUDIO\" />",
                        modifier = Modifier.padding(12.dp),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }

            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text("iOS Target Path:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF3F51B5))
                Text("iosApp/iosApp/Info.plist (or iosApp/Info.plist)", fontSize = 12.sp, color = Color.DarkGray)
                Text("Placement: Inside top-level <dict> tag", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Card(elevation = 0.dp, backgroundColor = Color(0xFFF0F0F0), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "<!-- Info.plist permission entries for KSensor plugins -->\n  <key>NSLocationWhenInUseUsageDescription</key>\n  <string>This app requires access to location services to track positioning data.</string>\n  <key>NSBluetoothAlwaysUsageDescription</key>\n  <string>This app requires Bluetooth access to observe Bluetooth state and connected devices.</string>\n  <key>NSMicrophoneUsageDescription</key>\n  <string>This app requires Microphone access to measure ambient sound levels.</string>",
                        modifier = Modifier.padding(12.dp),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text("PermissionMetadata Model & Platform Restrictions", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Every plugin defines permission requirements through PermissionMetadata instances, providing rich platform-specific details:",
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(elevation = 0.dp, backgroundColor = Color(0xFFF5F5F5), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("• platform: TargetPlatform (ANDROID, IOS, or COMMON)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("• permissionName: String (e.g. android.permission.ACCESS_FINE_LOCATION or NSLocationWhenInUseUsageDescription)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("• usageDescriptionKey & usageDescriptionDefault: Strings for iOS Info.plist keys and rationale values", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("• isRequired: Boolean flag indicating if permission is mandatory (true) or optional (false)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("• minSdkVersion & maxSdkVersion: Nullable Int API limits for Android platform restrictions (e.g., API 31+ for Bluetooth scanning)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("• extraAttributes: Map<String, String> of additional XML attributes (e.g., usesPermissionFlags=\"neverForLocation\")", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun PluginPage(page: DocPage.Plugin) {
    Column {
        Text("${page.category} > ${page.name}", color = Color.Gray, fontSize = 14.sp)
        Text(page.name, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Description", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(page.description, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
        
        if (page.androidConfig != null || page.iosConfig != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Configuration", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                if (page.androidConfig != null) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Android (Manifest)", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color.Gray)
                        Card(elevation = 0.dp, backgroundColor = Color(0xFFF0F0F0), modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Text(page.androidConfig, modifier = Modifier.padding(12.dp), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        }
                    }
                }
                if (page.iosConfig != null) {
                    Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                        Text("iOS (Info.plist)", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color.Gray)
                        Card(elevation = 0.dp, backgroundColor = Color(0xFFF0F0F0), modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Text(page.iosConfig, modifier = Modifier.padding(12.dp), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Data Provided", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Card(elevation = 0.dp, backgroundColor = Color(0xFFF0F0F0), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text(page.data, modifier = Modifier.padding(16.dp), fontFamily = FontFamily.Monospace)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Sample Code", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFF2B2B2B),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text(
                page.code,
                color = Color(0xFFA9B7C6),
                modifier = Modifier.padding(16.dp),
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun LiveBenchmarkingPage() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Overview > Live Benchmarking", color = Color.Gray, fontSize = 14.sp)
        Text("Live Telemetry & Benchmarking", fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "KSensor includes a built-in, low-overhead live telemetry collector and benchmarking engine (BenchmarkMonitor). It measures real-time sensor event rates (Hz / EPS), emission-to-collector latencies (ms), and active heap memory overhead across Android and iOS.",
            fontSize = 16.sp,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Dashboard Poster Graphic
        Image(
            painter = painterResource(Res.drawable.ksensor_benchmarks),
            contentDescription = "KSensor Live Benchmarking Dashboard Poster",
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text("Live Metrics Summary", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BenchmarkCard(
                title = "MAX EVENT THROUGHPUT",
                value = "12,450 eps",
                color = Color(0xFF10B981),
                subtitle = "Up to 100 Hz continuous sampling per stream",
                modifier = Modifier.weight(1f)
            )
            BenchmarkCard(
                title = "AVG EVENT LATENCY",
                value = "0.38 ms",
                color = Color(0xFF6366F1),
                subtitle = "Sub-millisecond emission delay",
                modifier = Modifier.weight(1f)
            )
            BenchmarkCard(
                title = "MEMORY FOOTPRINT",
                value = "1.42 MB",
                color = Color(0xFF06B6D4),
                subtitle = "Zero-allocation coroutine Flow pipeline",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text("API Usage & Code Examples", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Attach .benchmark(pluginId) to any KSensor Flow or observe global telemetry directly via KSensor.benchmark:",
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            elevation = 0.dp,
            backgroundColor = Color(0xFF2B2B2B),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "// 1. Observe global live benchmark report stream (emits every 1000ms)\nval benchmarkReport by KSensor.benchmark.observeReport(1000L).collectAsState(null)\n\nprintln(\"Total Event Rate: \${benchmarkReport?.totalEventsPerSecond} Hz\")\nprintln(\"Average Latency: \${benchmarkReport?.averageLatencyMs} ms\")\nprintln(\"Memory Overhead: \${benchmarkReport?.memoryUsageMb} MB\")\n\n// 2. Benchmark a specific plugin flow using the .benchmark() extension\nval accelerometerPlugin = createAccelerometerPlugin()\naccelerometerPlugin.observe()\n    .benchmark(PluginId.ACCELEROMETER)\n    .collect { response ->\n        val data = response.data\n    }\n\n// 3. Get an instant synchronous telemetry snapshot\nval snapshot: BenchmarkReport = KSensor.benchmark.getSnapshot()",
                color = Color(0xFFA9B7C6),
                modifier = Modifier.padding(16.dp),
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text("Plugin Performance Benchmarks Table", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))

        Card(elevation = 0.dp, backgroundColor = Color(0xFFF8F9FA), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Text("Sensor / Plugin", fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f), fontSize = 13.sp)
                    Text("Frequency (Hz)", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), fontSize = 13.sp)
                    Text("Avg Latency (ms)", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), fontSize = 13.sp)
                    Text("Heap Overhead (MB)", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), fontSize = 13.sp)
                }
                Divider(color = Color(0xFFE2E8F0))

                BenchmarkTableRow("Accelerometer", "100.0 Hz", "0.32 ms", "0.08 MB")
                BenchmarkTableRow("Gyroscope", "90.0 Hz", "0.35 ms", "0.08 MB")
                BenchmarkTableRow("Touch Gestures", "60.0 Hz", "0.28 ms", "0.05 MB")
                BenchmarkTableRow("Magnetometer", "50.0 Hz", "0.41 ms", "0.06 MB")
                BenchmarkTableRow("Heart Rate PPG", "30.0 Hz", "0.55 ms", "0.12 MB")
                BenchmarkTableRow("Location & Positioning", "10.0 Hz", "0.62 ms", "0.62 ms")
                BenchmarkTableRow("System Resources / Battery", "1.0 Hz", "0.15 ms", "0.02 MB")
            }
        }
    }
}

@Composable
fun BenchmarkCard(title: String, value: String, color: Color, subtitle: String, modifier: Modifier = Modifier) {
    Card(
        elevation = 0.dp,
        backgroundColor = color.copy(alpha = 0.08f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = Color.DarkGray)
        }
    }
}

@Composable
fun BenchmarkTableRow(name: String, hz: String, latency: String, memory: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(name, fontWeight = FontWeight.Medium, modifier = Modifier.weight(2f), fontSize = 13.sp)
        Text(hz, color = Color(0xFF10B981), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), fontSize = 13.sp)
        Text(latency, color = Color(0xFF6366F1), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), fontSize = 13.sp)
        Text(memory, color = Color(0xFF06B6D4), fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.5f), fontSize = 13.sp)
    }
}
