package com.dynaisle.app.sources

import android.content.ComponentName
import android.content.Context
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.ActivitySource
import com.dynaisle.core.IslandActivity

/**
 * Directive §6.2. `MediaSessionManager.getActiveSessions` requires a notification-listener
 * component as its "trusted" caller — it deliberately reuses
 * [DynaIsleNotificationListenerService]'s component rather than asking for a second permission,
 * since one is already needed for §6.1 and the user has already been asked for it once.
 *
 * Per product-requirements.md PR-11 ("if multiple sessions exist, the coordinator picks one by
 * a defined, documented rule"): this implementation's rule is **last session to report
 * `STATE_PLAYING`, falling back to the most recently active session reported by the system if
 * none are currently playing**. This is a first engineering pass, not validated against real
 * multi-app usage — flagged the same way `IslandActivity` priority ordering already is.
 */
class MediaSource(private val context: Context) : ActivitySource {

    private var coordinator: ActivityCoordinator? = null
    private var manager: MediaSessionManager? = null
    private var sessionListener: MediaSessionManager.OnActiveSessionsChangedListener? = null
    private val controllerCallbacks = mutableMapOf<MediaController, MediaController.Callback>()
    private var lastPlayingToken: Any? = null

    // The controller currently represented by the single "media" activity id — kept in sync with
    // whichever controller last successfully published (see publish()) so togglePlayPause() acts
    // on the same session the overlay is actually showing, not an arbitrary one.
    @Volatile
    private var currentController: MediaController? = null

    /** Real transport-control wiring for the Expanded view's play/pause button (directive §7.2
     *  Phase 4 "real controls in Expanded"). No-op if no session is currently represented. */
    fun togglePlayPause() {
        val controller = currentController ?: return
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (isPlaying) controller.transportControls.pause() else controller.transportControls.play()
    }

    override fun start(coordinator: ActivityCoordinator) {
        if (manager != null) return // idempotent
        this.coordinator = coordinator

        val mgr = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
        manager = mgr

        val componentName = ComponentName(context, DynaIsleNotificationListenerService::class.java)
        val listener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            rebind(controllers.orEmpty())
        }
        sessionListener = listener

        // Requires notification-listener access to already be granted; if it isn't, this throws
        // SecurityException — callers (DynaIsleApplication.onCreate) currently don't catch that,
        // which is a known gap tracked alongside the rest of the permission-flow work.
        mgr.addOnActiveSessionsChangedListener(listener, componentName, Handler(Looper.getMainLooper()))
        rebind(mgr.getActiveSessions(componentName) ?: emptyList())
    }

    override fun stop() {
        manager?.let { mgr -> sessionListener?.let { mgr.removeOnActiveSessionsChangedListener(it) } }
        controllerCallbacks.forEach { (controller, callback) -> controller.unregisterCallback(callback) }
        controllerCallbacks.clear()
        coordinator?.retract(ID)
        manager = null
        sessionListener = null
        coordinator = null
        currentController = null
    }

    private fun rebind(controllers: List<MediaController>) {
        // Drop callbacks for sessions that are no longer active.
        val stillActive = controllers.toSet()
        controllerCallbacks.keys.filterNot { it in stillActive }.forEach { stale ->
            controllerCallbacks.remove(stale)?.let { stale.unregisterCallback(it) }
        }

        controllers.forEach { controller ->
            if (controller in controllerCallbacks) return@forEach
            val callback = object : MediaController.Callback() {
                override fun onPlaybackStateChanged(state: PlaybackState?) = publish(controller, state)
                override fun onMetadataChanged(metadata: android.media.MediaMetadata?) =
                    publish(controller, controller.playbackState)
                override fun onSessionDestroyed() {
                    if (lastPlayingToken == controller.sessionToken) coordinator?.retract(ID)
                }
            }
            controllerCallbacks[controller] = callback
            controller.registerCallback(callback, Handler(Looper.getMainLooper()))
            publish(controller, controller.playbackState)
        }

        if (controllers.isEmpty()) coordinator?.retract(ID)
    }

    private fun publish(controller: MediaController, state: PlaybackState?) {
        val isPlaying = state?.state == PlaybackState.STATE_PLAYING
        // Rule (see class doc): a playing session always wins and becomes "the" session; if
        // nothing is playing, keep showing whichever session last published state rather than
        // flipping to silence immediately (e.g. a brief pause).
        if (!isPlaying && lastPlayingToken != null && lastPlayingToken != controller.sessionToken) return
        if (isPlaying) lastPlayingToken = controller.sessionToken
        currentController = controller

        val metadata = controller.metadata
        coordinator?.submit(
            IslandActivity.Media(
                id = ID,
                packageName = controller.packageName,
                trackTitle = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE).orEmpty(),
                artist = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST).orEmpty(),
                isPlaying = isPlaying,
                positionMillis = state?.position ?: 0L,
                durationMillis = metadata?.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION)
                    ?.takeIf { it > 0 },
            )
        )
    }

    companion object {
        // One fixed id: directive §6.2 asks the coordinator to present "the" current media
        // session, not one activity per app — PR-11's documented rule above is what decides
        // which underlying MediaController that id currently represents.
        private const val ID = "media"
    }
}
