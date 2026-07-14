package com.example

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Main Application class for HomeFit AI.
 * Annotated with [HiltAndroidApp] to initiate Hilt's dependency injection container.
 */
@HiltAndroidApp
class HomeFitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
