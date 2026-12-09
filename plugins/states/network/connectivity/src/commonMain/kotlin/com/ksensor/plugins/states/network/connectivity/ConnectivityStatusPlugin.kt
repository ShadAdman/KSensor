package com.ksensor.plugins.states.network.connectivity

import com.ksensor.core.Permission
import com.ksensor.core.StatePlugin
import com.ksensor.core.model.PluginId
import com.ksensor.core.model.StateData

interface ConnectivityStatusPlugin : StatePlugin<StateData.ConnectivityStatus> {
    override val id: PluginId get() = PluginId.CONNECTIVITY
    override val requiredPermissions: List<Permission> get() = listOf(Permission.ACCESS_NETWORK_STATE)
}

expect fun createConnectivityStatusPlugin(): ConnectivityStatusPlugin
