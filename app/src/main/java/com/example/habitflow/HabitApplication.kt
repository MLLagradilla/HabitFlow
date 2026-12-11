package com.example.habitflow

import android.app.Application
import com.example.habitflow.di.AppContainer
import com.example.habitflow.di.DefaultAppContainer

/**
 * Custom Application class for HabitFlow.
 * Initializes the dependency injection AppContainer.
 */
class HabitApplication : Application() {

    /**
     * AppContainer instance used by the rest of the classes to obtain dependencies
     */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
