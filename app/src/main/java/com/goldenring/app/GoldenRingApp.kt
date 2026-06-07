package com.goldenring.app

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.goldenring.app.core.SessionTracker
import com.goldenring.app.di.AppContainer

class GoldenRingApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Отслеживание KPI: время нахождения в приложении.
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) = SessionTracker.onAppForeground()

                override fun onStop(owner: LifecycleOwner) = SessionTracker.onAppBackground()
            },
        )
    }
}
