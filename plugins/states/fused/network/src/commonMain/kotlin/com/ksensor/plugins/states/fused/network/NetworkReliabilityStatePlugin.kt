package com.ksensor.plugins.states.fused.network

import com.ksensor.core.Permission
import com.ksensor.core.StatePlugin
import com.ksensor.core.currentTimestamp
import com.ksensor.core.model.ConfidenceLevel
import com.ksensor.core.model.FusedConfidence
import com.ksensor.core.model.FusedSourceInfo
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId
import com.ksensor.core.model.StateData
import com.ksensor.plugins.states.network.activenetwork.ActiveNetworkStatusPlugin
import com.ksensor.plugins.states.network.activenetwork.createActiveNetworkStatusPlugin
import com.ksensor.plugins.states.network.connectivity.ConnectivityStatusPlugin
import com.ksensor.plugins.states.network.connectivity.createConnectivityStatusPlugin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

interface NetworkReliabilityStatePlugin : StatePlugin<StateData.FusedNetworkReliability> {
    override val id: PluginId get() = PluginId.FUSED_NETWORK_RELIABILITY
    override val requiredPermissions: List<Permission> get() = listOf(Permission.ACCESS_NETWORK_STATE)
}

class DefaultNetworkReliabilityStatePlugin(
    private val connectivityPlugin: ConnectivityStatusPlugin = createConnectivityStatusPlugin(),
    private val activeNetworkPlugin: ActiveNetworkStatusPlugin = createActiveNetworkStatusPlugin()
) : NetworkReliabilityStatePlugin {

    override val currentState: KSensorResponse<StateData.FusedNetworkReliability>
        get() = KSensorResponse(
            StateData.FusedNetworkReliability(
                result = StateData.FusedNetworkReliabilityType.OFFLINE,
                confidence = FusedConfidence(0.5f, ConfidenceLevel.MEDIUM, 0.5f, "Default state fallback"),
                sources = emptyList(),
                requiredSources = listOf(PluginId.CONNECTIVITY, PluginId.ACTIVE_NETWORK)
            )
        )

    override fun observe(): Flow<KSensorResponse<StateData.FusedNetworkReliability>> {
        val connFlow = connectivityPlugin.observe()
            .map<KSensorResponse<StateData.ConnectivityStatus>, StateData.ConnectivityStatus?> { it.data }
            .catch { emit(StateData.ConnectivityStatus(false)) }
            .onStart { emit(null) }

        val activeFlow = activeNetworkPlugin.observe()
            .map<KSensorResponse<StateData.CurrentActiveNetwork>, StateData.CurrentActiveNetwork?> { it.data }
            .catch { emit(StateData.CurrentActiveNetwork(StateData.CurrentActiveNetwork.ActiveNetwork.NONE)) }
            .onStart { emit(null) }

        return combine(connFlow, activeFlow) { conn, active ->
            val now = currentTimestamp()
            val sources = mutableListOf<FusedSourceInfo>()
            val required = listOf(PluginId.CONNECTIVITY, PluginId.ACTIVE_NETWORK)

            val isConnected = conn?.isConnected == true
            sources.add(FusedSourceInfo(PluginId.CONNECTIVITY, conn != null, 0.5f, now))

            val networkType = active?.activeNetwork ?: StateData.CurrentActiveNetwork.ActiveNetwork.NONE
            sources.add(FusedSourceInfo(PluginId.ACTIVE_NETWORK, active != null, 0.5f, now))

            val reliability = when {
                !isConnected -> StateData.FusedNetworkReliabilityType.OFFLINE
                networkType == StateData.CurrentActiveNetwork.ActiveNetwork.WIFI -> StateData.FusedNetworkReliabilityType.HIGH_SPEED_UNMETERED
                networkType == StateData.CurrentActiveNetwork.ActiveNetwork.CELLULAR -> StateData.FusedNetworkReliabilityType.METERED_CELLULAR
                else -> StateData.FusedNetworkReliabilityType.OFFLINE
            }

            val activeCount = sources.count { it.isAvailable }
            val score = activeCount.toFloat() / sources.size.toFloat()

            StateData.FusedNetworkReliability(
                result = reliability,
                confidence = FusedConfidence(score, explanation = "Fused from $activeCount/${sources.size} active network sources"),
                sources = sources,
                requiredSources = required
            ).let { KSensorResponse(it) }
        }
    }
}

fun createNetworkReliabilityStatePlugin(): NetworkReliabilityStatePlugin = DefaultNetworkReliabilityStatePlugin()
