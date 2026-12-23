package com.dynaisle.core

/**
 * First real [ActivitySource] implementation (directive §6.5). Deliberately pure Kotlin — no
 * `CountDownTimer`/`AlarmManager`/coroutine `delay()` — so it is fully unit-testable without an
 * emulator: the host (an Android service, in a later phase) is expected to call [tick]
 * periodically (e.g. once a second, or on process wake) rather than this class scheduling its
 * own wakeups. That matches directive §6.5's "timer accuracy does not depend on a continuously
 * running UI animation": the source of truth is the injected [clock], not a running loop.
 */
class TimerSource(private val clock: () -> Long = System::currentTimeMillis) : ActivitySource {

    private data class State(
        val label: String,
        val endsAtMillis: Long,
        val isPaused: Boolean,
        val remainingMillisWhenPaused: Long?,
    )

    private val timers = linkedMapOf<String, State>()
    private var coordinator: ActivityCoordinator? = null

    override fun start(coordinator: ActivityCoordinator) {
        this.coordinator = coordinator
    }

    override fun stop() {
        timers.keys.toList().forEach { coordinator?.retract(it) }
        timers.clear()
        coordinator = null
    }

    /** Starts a new countdown. Replaces any existing timer with the same [id]. */
    fun addTimer(id: String, label: String, durationMillis: Long) {
        timers[id] = State(label, clock() + durationMillis, isPaused = false, remainingMillisWhenPaused = null)
        publish(id)
    }

    fun pause(id: String) {
        val state = timers[id] ?: return
        if (state.isPaused) return
        val remaining = (state.endsAtMillis - clock()).coerceAtLeast(0)
        timers[id] = state.copy(isPaused = true, remainingMillisWhenPaused = remaining)
        publish(id)
    }

    fun resume(id: String) {
        val state = timers[id] ?: return
        if (!state.isPaused) return
        val remaining = state.remainingMillisWhenPaused ?: 0
        timers[id] = state.copy(isPaused = false, endsAtMillis = clock() + remaining, remainingMillisWhenPaused = null)
        publish(id)
    }

    fun cancel(id: String) {
        timers.remove(id)
        coordinator?.retract(id)
    }

    /** Call periodically; retracts any timer that has completed while running. */
    fun tick() {
        val now = clock()
        val completed = timers.filterValues { !it.isPaused && it.endsAtMillis <= now }.keys.toList()
        completed.forEach { id ->
            timers.remove(id)
            coordinator?.retract(id)
        }
    }

    private fun publish(id: String) {
        val state = timers[id] ?: return
        coordinator?.submit(
            IslandActivity.Timer(
                id = id,
                label = state.label,
                endsAtMillis = state.endsAtMillis,
                isPaused = state.isPaused,
            )
        )
    }
}
