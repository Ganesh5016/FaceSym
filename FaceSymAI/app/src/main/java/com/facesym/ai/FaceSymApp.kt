package com.facesym.ai

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class FaceSymApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
