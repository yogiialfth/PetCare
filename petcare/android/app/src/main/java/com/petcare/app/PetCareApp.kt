package com.petcare.app

import android.app.Application

class PetCareApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Net.init(this)
    }
}
