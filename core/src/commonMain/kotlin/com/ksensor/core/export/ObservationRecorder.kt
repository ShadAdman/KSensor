package com.ksensor.core.export

import com.ksensor.core.KSensor
import com.ksensor.core.benchmark.KSensorLock
import com.ksensor.core.model.KSensorResponse
import com.ksensor.core.model.PluginId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach

/**
 * Thread-safe in-memory ring buffer for recording sensor and state [ObservationEvent]s.
 *
 * Can be used standalone (`ObservationRecorder()`) without full [KSensor] integration,
 * or via the shared instance at `KSensor.recorder`.
 */
class ObservationRecorder(
    val maxEventsPerPlugin: Int = DEFAULT_MAX_EVENTS_PER_PLUGIN
) {
    init {
        require(maxEventsPerPlugin > 0) { "maxEventsPerPlugin must be greater than 0" }
    }

    private val lock = KSensorLock()
    private val buffers = mutableMapOf<PluginId, ArrayDeque<ObservationEvent>>()

    /**
     * Records a pre-built [ObservationEvent].
     */
    fun record(event: ObservationEvent) {
        lock.withLock {
            val deque = buffers.getOrPut(event.pluginId) { ArrayDeque() }
            if (deque.size >= maxEventsPerPlugin) {
                deque.removeFirst()
            }
            deque.addLast(event)
        }
    }

    /**
     * Converts [response] into an [ObservationEvent] and records it.
     */
    fun <T> record(
        pluginId: PluginId,
        response: KSensorResponse<T>,
        metadata: Map<String, String> = emptyMap(),
        normalize: Boolean = true
    ): ObservationEvent {
        val event = ObservationEvent.fromResponse(
            pluginId = pluginId,
            response = response,
            metadata = metadata,
            normalize = normalize
        )
        record(event)
        return event
    }

    /**
     * Returns recorded events.
     *
     * When [pluginId] is specified, only events for that plugin are returned in chronological order.
     * When [pluginId] is `null`, events from all plugins are combined and sorted by timestamp.
     * When [limit] is specified, only the last [limit] events are returned.
     */
    fun getEvents(
        pluginId: PluginId? = null,
        limit: Int? = null
    ): List<ObservationEvent> {
        val snapshot = lock.withLock {
            if (pluginId != null) {
                buffers[pluginId]?.toList() ?: emptyList()
            } else {
                buffers.values.flatten().sortedBy { it.timestamp }
            }
        }
        return when {
            limit == null -> snapshot
            limit <= 0 -> emptyList()
            else -> snapshot.takeLast(limit)
        }
    }

    /**
     * Returns all plugin IDs that currently have at least one recorded event.
     */
    fun getRecordedPlugins(): Set<PluginId> = lock.withLock {
        buffers.filterValues { it.isNotEmpty() }.keys.toSet()
    }

    /**
     * Returns the number of buffered events for [pluginId], or across all plugins when `null`.
     */
    fun count(pluginId: PluginId? = null): Int = lock.withLock {
        if (pluginId != null) {
            buffers[pluginId]?.size ?: 0
        } else {
            buffers.values.sumOf { it.size }
        }
    }

    /**
     * Clears recorded events for [pluginId], or all plugins when `null`.
     */
    fun clear(pluginId: PluginId? = null) {
        lock.withLock {
            if (pluginId != null) {
                buffers.remove(pluginId)
            } else {
                buffers.clear()
            }
        }
    }

    companion object {
        const val DEFAULT_MAX_EVENTS_PER_PLUGIN: Int = 500
    }
}

/**
 * Extension on [Flow] to record emitted [KSensorResponse] items into an [ObservationRecorder].
 */
fun <T> Flow<KSensorResponse<T>>.recordObservations(
    pluginId: PluginId,
    recorder: ObservationRecorder = KSensor.recorder,
    metadata: Map<String, String> = emptyMap(),
    normalize: Boolean = true
): Flow<KSensorResponse<T>> {
    return this.onEach { response ->
        recorder.record(
            pluginId = pluginId,
            response = response,
            metadata = metadata,
            normalize = normalize
        )
    }
}
