package com.dynaisle.app.sources

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.dynaisle.app.DynaIsleApplication

/**
 * Thin system-facing shim. All real logic lives in [NotificationSource] so it stays testable —
 * this class exists only because [NotificationListenerService] must be instantiated by the
 * system (declared in the manifest with `BIND_NOTIFICATION_LISTENER_SERVICE`), not by us, so it
 * can't itself be constructed the way [NotificationSource] is in [DynaIsleApplication].
 */
class DynaIsleNotificationListenerService : NotificationListenerService() {

    private val notificationSource: NotificationSource
        get() = DynaIsleApplication.from(applicationContext).notificationSource

    override fun onListenerConnected() {
        super.onListenerConnected()
        // cancelNotification(key) only exists on this class (the bound NotificationListenerService
        // instance), not on NotificationSource — see NotificationSource.cancelNotification's doc.
        // Wired here rather than in the constructor since the system, not us, decides when this
        // instance exists.
        notificationSource.cancelNotification = { key -> cancelNotification(key) }
    }

    /**
     * Directive §16 Phase 7 "Permission recovery". Fires when the system severs this listener's
     * binding — most commonly the user revoking notification access in Settings while DynaIsle is
     * running, but also possible after certain OEM memory/battery management actions. Before this
     * override existed, nothing in the app reacted to this at all: [NotificationSource] would keep
     * reporting whatever Notification/Call/Navigation activities were visible at the moment of
     * disconnection as still active forever, since no further onNotificationRemoved callback can
     * ever arrive for them once the binding is gone.
     *
     * [NotificationSource.cancelNotification] is also cleared: it closes over this now-unbound
     * instance's `cancelNotification(key)`, which would silently fail (or, worse, throw) if called
     * after disconnection.
     */
    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        notificationSource.cancelNotification = null
        notificationSource.clearAll()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        notificationSource.onPosted(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        notificationSource.onRemoved(sbn)
    }
}
