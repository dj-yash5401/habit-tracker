package com.example.habittracker1.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.habittracker1.MainActivity
import com.example.habittracker1.R

class SplashActivity : AppCompatActivity() {
    
    private val splashTimeOut: Long = 2000 // 2 seconds
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            setContentView(R.layout.splash_screen)
            
            // Hide action bar
            supportActionBar?.hide()
            
            // Navigate to MainActivity after splash timeout
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } catch (e: Exception) {
                    e.printStackTrace()
                    // If MainActivity fails, just finish this activity
                    finish()
                }
            }, splashTimeOut)
        } catch (e: Exception) {
            e.printStackTrace()
            // If splash screen fails, go directly to MainActivity
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
