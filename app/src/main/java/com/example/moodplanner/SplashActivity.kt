package com.example.moodplanner

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Wait 2 seconds, then move to MoodSelectionActivity
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, MoodSelectionActivity::class.java)
            startActivity(intent)
            finish() // Close splash so user can’t go back to it
        }, 2000)
    }
}
