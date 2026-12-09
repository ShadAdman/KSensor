package com.ksensor.plugins.states.fused.media

import com.ksensor.core.Permission
import com.ksensor.core.StatePlugin
import com.ksensor.core.currentTimestamp
import com.ksensor.core.model.ConfidenceLevel
import com.ksensor.core.model.FusedConfidence
import com.ksensor.core.model.FusedSourceInfo
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId
import com.ksensor.core.model.StateData
import com.ksensor.plugins.states.bluetooth.audiodevices.BleAudioDevicesStatusPlugin
import com.ksensor.plugins.states.bluetooth.audiodevices.createBleAudioDevicesStatusPlugin
import com.ksensor.plugins.states.network.callstate.CallStateStatusPlugin
import com.ksensor.plugins.states.network.callstate.createCallStateStatusPlugin
import com.ksensor.plugins.states.system.volume.VolumeStatusPlugin
import com.ksensor.plugins.states.system.volume.createVolumeStatusPlugin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

interface MediaAudioStatePlugin : StatePlugin<StateData.FusedMediaAudio> {
    override val id: PluginId get() = PluginId.FUSED_MEDIA_AUDIO
    override val requiredPermissions: List<Permission> get() = listOf(Permission.READ_PHONE_STATE, Permission.BLUETOOTH)
}

class DefaultMediaAudioStatePlugin(
    private val audioDevicesPlugin: BleAudioDevicesStatusPlugin = createBleAudioDevicesStatusPlugin(),
    private val callStatePlugin: CallStateStatusPlugin = createCallStateStatusPlugin(),
    private val volumePlugin: VolumeStatusPlugin = createVolumeStatusPlugin()
) : MediaAudioStatePlugin {

    override val currentState: KSensorResponse<StateData.FusedMediaAudio>
        get() = KSensorResponse(
            StateData.FusedMediaAudio(
                result = StateData.FusedAudioRouting.MUTED_OR_DEFAULT,
                confidence = FusedConfidence(0.5f, ConfidenceLevel.MEDIUM, 0.5f, "Default state fallback"),
                sources = emptyList(),
                requiredSources = listOf(PluginId.BLE_AUDIO_DEVICES, PluginId.CALL_STATE, PluginId.VOLUME)
            )
        )

    override fun observe(): Flow<KSensorResponse<StateData.FusedMediaAudio>> {
        val audioFlow = audioDevicesPlugin.observe()
            .map<KSensorResponse<StateData.BleConnectionStatus>, StateData.BleConnectionStatus?> { it.data }
            .catch { emit(StateData.BleConnectionStatus(emptyList())) }
            .onStart { emit(null) }

        val callFlow = callStatePlugin.observe()
            .map<KSensorResponse<StateData.CallStateStatus>, StateData.CallStateStatus?> { it.data }
            .catch { emit(StateData.CallStateStatus(StateData.CallStateStatus.CallState.IDLE, false)) }
            .onStart { emit(null) }

        val volumeFlow = volumePlugin.observe()
            .map<KSensorResponse<StateData.VolumeStatus>, StateData.VolumeStatus?> { it.data }
            .catch { emit(StateData.VolumeStatus(50)) }
            .onStart { emit(null) }

        return combine(audioFlow, callFlow, volumeFlow) { audio, call, volume ->
            val now = currentTimestamp()
            val sources = mutableListOf<FusedSourceInfo>()
            val required = listOf(PluginId.BLE_AUDIO_DEVICES, PluginId.CALL_STATE, PluginId.VOLUME)

            val isCallActive = call?.isInCall == true
            sources.add(FusedSourceInfo(PluginId.CALL_STATE, call != null, 0.4f, now))

            val hasBtAudio = audio?.connectedDevices?.any { it.isAudio } == true
            sources.add(FusedSourceInfo(PluginId.BLE_AUDIO_DEVICES, audio != null, 0.35f, now))

            val vol = volume?.volumePercentage ?: 50
            sources.add(FusedSourceInfo(PluginId.VOLUME, volume != null, 0.25f, now))

            val routing = when {
                isCallActive -> StateData.FusedAudioRouting.SPEAKER_PHONE_CALL
                hasBtAudio -> StateData.FusedAudioRouting.BLUETOOTH_AUDIO
                vol > 0 -> StateData.FusedAudioRouting.HEADPHONE_MEDIA
                else -> StateData.FusedAudioRouting.MUTED_OR_DEFAULT
            }

            val activeCount = sources.count { it.isAvailable }
            val score = activeCount.toFloat() / sources.size.toFloat()

            StateData.FusedMediaAudio(
                result = routing,
                confidence = FusedConfidence(score, explanation = "Fused from $activeCount/${sources.size} active audio sources"),
                sources = sources,
                requiredSources = required
            ).let { KSensorResponse(it) }
        }
    }
}

fun createMediaAudioStatePlugin(): MediaAudioStatePlugin = DefaultMediaAudioStatePlugin()
