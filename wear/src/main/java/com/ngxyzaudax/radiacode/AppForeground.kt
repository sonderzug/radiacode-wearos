package com.ngxyzaudax.radiacode

import android.app.Activity
import android.app.Application
import android.os.Bundle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicInteger

object AppForeground {
    private val resumedActivities = AtomicInteger(0)
    private val _isForeground = MutableStateFlow(false)

    val isForeground: Boolean get() = resumedActivities.get() > 0
    val state = _isForeground.asStateFlow()

    fun track(application: Application): Unit =
        application.registerActivityLifecycleCallbacks(callbacks)

    private val callbacks = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityResumed(activity: Activity): Unit {
            if (resumedActivities.incrementAndGet() == 1) {
                _isForeground.value = true
            }
        }

        override fun onActivityPaused(activity: Activity): Unit {
            if (resumedActivities.decrementAndGet() <= 0) {
                resumedActivities.set(0)
                _isForeground.value = false
            }
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?): Unit = Unit

        override fun onActivityStarted(activity: Activity): Unit = Unit

        override fun onActivityStopped(activity: Activity): Unit = Unit

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle): Unit = Unit

        override fun onActivityDestroyed(activity: Activity): Unit = Unit
    }
}
