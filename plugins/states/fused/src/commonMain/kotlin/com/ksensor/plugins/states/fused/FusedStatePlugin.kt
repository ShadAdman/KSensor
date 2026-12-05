package com.ksensor.plugins.states.fused

import com.ksensor.core.KSensorPlugin
import com.ksensor.core.Permission
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId
import com.ksensor.core.model.StateData
import com.ksensor.plugins.states.fused.media.MediaAudioStatePlugin
import com.ksensor.plugins.states.fused.media.createMediaAudioStatePlugin
import com.ksensor.plugins.states.fused.network.NetworkReliabilityStatePlugin
import com.ksensor.plugins.states.fused.network.createNetworkReliabilityStatePlugin
import com.ksensor.plugins.states.fused.usability.UsabilityStatePlugin
import com.ksensor.plugins.states.fused.usability.createUsabilityStatePlugin
import kotlinx.coroutines.flow.Flow

/**
 * Parent group plugin for Fused State capabilities.
 * Combines Media Audio Routing, Network Reliability, and Reader/Night Usability states.
 */
interface FusedStatePlugin : KSensorPlugin {
    override val id: PluginId get() = PluginId.FUSED_STATE
    override val requiredPermissions: List<Permission>
        get() = listOf(
            Permission.READ_PHONE_STATE,
            Permission.BLUETOOTH_CONNECT,
            Permission.ACCESS_NETWORK_STATE
        )

    fun mediaAudioRouting(): Flow<KSensorResponse<StateData.FusedMediaAudio>>
    fun networkReliability(): Flow<KSensorResponse<StateData.FusedNetworkReliability>>
    fun usabilityState(): Flow<KSensorResponse<StateData.FusedUsability>>
}

class DefaultFusedStatePlugin(
    private val mediaAudioPlugin: MediaAudioStatePlugin = createMediaAudioStatePlugin(),
    private val networkReliabilityPlugin: NetworkReliabilityStatePlugin = createNetworkReliabilityStatePlugin(),
    private val usabilityPlugin: UsabilityStatePlugin = createUsabilityStatePlugin()
) : FusedStatePlugin {

    override fun mediaAudioRouting(): Flow<KSensorResponse<StateData.FusedMediaAudio>> =
        mediaAudioPlugin.observe()

    override fun networkReliability(): Flow<KSensorResponse<StateData.FusedNetworkReliability>> =
        networkReliabilityPlugin.observe()

    override fun usabilityState(): Flow<KSensorResponse<StateData.FusedUsability>> =
        usabilityPlugin.observe()
}

fun createFusedStatePlugin(): FusedStatePlugin = DefaultFusedStatePlugin()
