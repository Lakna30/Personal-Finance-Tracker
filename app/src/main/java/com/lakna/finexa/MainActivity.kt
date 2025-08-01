package com.lakna.finexa

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.lakna.finexa.OnboardingScreen1
import com.lakna.finexa.R

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        startService(Intent(this, ReminderService::class.java))

        // Load combined animation
        val splashAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_animation)

        // Get views
        val logoImage = findViewById<ImageView>(R.id.splashLogo)
        val titleText = findViewById<TextView>(R.id.finexa)

        // Start animations
        logoImage.startAnimation(splashAnimation)
        titleText.startAnimation(splashAnimation)

        // Navigate to OnboardingScreen1 after 5 seconds
        Handler().postDelayed({
            val intent = Intent(this, OnboardingScreen1::class.java)
            startActivity(intent)
            finish()
        }, 5000)
    }
}
