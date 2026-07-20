package com.example.myevents

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point that bootstraps the Hilt dependency graph.
 */
@HiltAndroidApp
class MyEventsApplication : Application()
