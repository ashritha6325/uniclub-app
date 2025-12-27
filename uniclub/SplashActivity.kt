package com.saveetha.clubeventmanagement

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set your splash screen layout
        setContentView(R.layout.activity_splash)

        // Handler to delay 3 seconds (3000 ms)
        Handler(Looper.getMainLooper()).postDelayed({
            // Start MainActivity after 3 seconds
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Prevent going back to Splash
        }, 3000)
    }
}
