package com.dynaisle.app.overlay

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner

/**
 * A ComposeView added directly via WindowManager (rather than hosted in an Activity/Fragment)
 * has no LifecycleOwner/ViewModelStoreOwner/SavedStateRegistryOwner by default — Compose
 * requires all three to be attached before `setContent()` or it throws immediately. This is a
 * manual implementation of that trio, scoped to the overlay service's own lifetime.
 *
 * This is exactly the "known-tricky area worth its own short research pass" flagged as
 * deferred in docs/engineering/overlay-engine.md — implemented now, but its correctness is
 * UNVERIFIED without a real device (Compose's ComposeView attach/detach behavior in a raw
 * overlay window, outside any Activity, is not something CI's compile-only check can confirm).
 */
class OverlayLifecycleOwner :
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry

    override val viewModelStore = ViewModelStore()

    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    /** Must be called once, before the first [handleLifecycleEvent], or SavedStateRegistry throws. */
    fun performRestore() {
        savedStateRegistryController.performRestore(null)
    }

    fun handleLifecycleEvent(event: Lifecycle.Event) {
        lifecycleRegistry.handleLifecycleEvent(event)
    }
}
