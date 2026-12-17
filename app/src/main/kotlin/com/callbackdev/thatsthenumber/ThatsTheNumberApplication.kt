package com.callbackdev.thatsthenumber

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * The application: Hilt's graph root. Nothing ever runs on a timer: the game has no service and
 * no background work of its own.
 */
@HiltAndroidApp
class ThatsTheNumberApplication : Application()
