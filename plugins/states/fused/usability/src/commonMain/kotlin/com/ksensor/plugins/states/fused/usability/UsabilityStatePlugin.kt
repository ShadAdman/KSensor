package com.ksensor.plugins.states.fused.usability

import com.ksensor.core.Permission
import com.ksensor.core.StatePlugin
import com.ksensor.core.currentTimestamp
import com.ksensor.core.model.ConfidenceLevel
import com.ksensor.core.model.FusedConfidence
import com.ksensor.core.model.FusedSourceInfo
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId
import com.ksensor.core.model.StateData
import com.ksensor.plugins.states.system.brightness.BrightnessStatusPlugin
import com.ksensor.plugins.states.system.brightness.createBrightnessStatusPlugin
import com.ksensor.plugins.states.system.lock.LockStatusPlugin
import com.ksensor.plugins.states.system.lock.createLockStatusPlugin
import com.ksensor.plugins.states.system.powersave.PowerSaveStatusPlugin
import com.ksensor.plugins.states.system.powersave.createPowerSaveStatusPlugin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

interface UsabilityStatePlugin : StatePlugin<StateData.FusedUsability> {
    override val id: PluginId get() = PluginId.FUSED_USABILITY
    override val requiredPermissions: List<Permission> get() = emptyList()
}

class DefaultUsabilityStatePlugin(
    private val brightnessPlugin: BrightnessStatusPlugin = createBrightnessStatusPlugin(),
    private val lockPlugin: LockStatusPlugin = createLockStatusPlugin(),
    private val powerSavePlugin: PowerSaveStatusPlugin = createPowerSaveStatusPlugin()
) : UsabilityStatePlugin {

    override val currentState: KSensorResponse<StateData.FusedUsability>
        get() = KSensorResponse(
            StateData.FusedUsability(
                result = StateData.FusedUsabilityType.DAYTIME_ACTIVE,
                confidence = FusedConfidence(0.5f, ConfidenceLevel.MEDIUM, 0.5f, "Default state fallback"),
                sources = emptyList(),
                requiredSources = listOf(PluginId.BRIGHTNESS, PluginId.LOCK, PluginId.POWER_SAVE)
            )
        )

    override fun observe(): Flow<KSensorResponse<StateData.FusedUsability>> {
        val brightnessFlow = brightnessPlugin.observe()
            .map<KSensorResponse<StateData.BrightnessStatus>, StateData.BrightnessStatus?> { it.data }
            .catch { emit(StateData.BrightnessStatus(50)) }
            .onStart { emit(null) }

        val lockFlow = lockPlugin.observe()
            .map<KSensorResponse<StateData.LockStatus>, StateData.LockStatus?> { it.data }
            .catch { emit(StateData.LockStatus(false)) }
            .onStart { emit(null) }

        val powerSaveFlow = powerSavePlugin.observe()
            .map<KSensorResponse<StateData.PowerSaveStatus>, StateData.PowerSaveStatus?> { it.data }
            .catch { emit(StateData.PowerSaveStatus(false)) }
            .onStart { emit(null) }

        return combine(brightnessFlow, lockFlow, powerSaveFlow) { brightness, lock, powerSave ->
            val now = currentTimestamp()
            val sources = mutableListOf<FusedSourceInfo>()
            val required = listOf(PluginId.BRIGHTNESS, PluginId.LOCK, PluginId.POWER_SAVE)

            val brightnessVal = brightness?.screenBrightness ?: 50
            sources.add(FusedSourceInfo(PluginId.BRIGHTNESS, brightness != null, 0.4f, now))

            val isLocked = lock?.isDeviceLocked == true
            sources.add(FusedSourceInfo(PluginId.LOCK, lock != null, 0.4f, now))

            val isPowerSave = powerSave?.isPowerSaveMode == true
            sources.add(FusedSourceInfo(PluginId.POWER_SAVE, powerSave != null, 0.2f, now))

            val usability = when {
                isLocked -> StateData.FusedUsabilityType.IDLE_SCREEN_OFF
                brightnessVal < 30 || isPowerSave -> StateData.FusedUsabilityType.NIGHT_READING_MODE
                else -> StateData.FusedUsabilityType.DAYTIME_ACTIVE
            }

            val activeCount = sources.count { it.isAvailable }
            val score = activeCount.toFloat() / sources.size.toFloat()

            StateData.FusedUsability(
                result = usability,
                confidence = FusedConfidence(score, explanation = "Fused from $activeCount/${sources.size} active usability sources"),
                sources = sources,
                requiredSources = required
            ).let { KSensorResponse(it) }
        }
    }
}

fun createUsabilityStatePlugin(): UsabilityStatePlugin = DefaultUsabilityStatePlugin()
