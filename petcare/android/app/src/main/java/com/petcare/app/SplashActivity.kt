package com.petcare.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        Handler(Looper.getMainLooper()).postDelayed({
            val next = if (Net.session.token.isEmpty()) LoginActivity::class.java else MainActivity::class.java
            startActivity(Intent(this, next))
            finish()
        }, 1500)
    }
}
