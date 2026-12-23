package com.dynaisle.app

import android.app.Application

/**
 * Deliberately minimal for now. Dependency injection (Hilt or manual) and any app-wide
 * singletons (e.g. a shared ActivityCoordinator instance for the overlay service and UI to
 * both observe) land here in Phase 2/4 once the overlay engine actually needs to share state
 * across process components — not added speculatively ahead of that need.
 */
class DynaIsleApplication : Application()
