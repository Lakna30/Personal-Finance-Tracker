package com.lakna.finexa

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.profile_screen)

        val nameText = findViewById<TextView>(R.id.profileName)

        val sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE)
        val fullName = sharedPreferences.getString("name", "User")

        nameText.text = fullName

        val signOutButton = findViewById<ImageView>(R.id.signout)

        signOutButton.setOnClickListener {
            val intent = Intent(this, SignOutScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnHome = findViewById<ImageView>(R.id.home)
        bottnHome.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        val backArrow = findViewById<ImageView>(R.id.profileBack)
        backArrow.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        val editProfileBtn = findViewById<ImageView>(R.id.editProfile)
        editProfileBtn.setOnClickListener {
            val intent = Intent(this, EditProfileScreen::class.java)
            startActivity(intent)
            finish()
        }

        val securityBtn = findViewById<ImageView>(R.id.security)
        securityBtn.setOnClickListener {
            val intent = Intent(this, ResetPasswordScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnCategory = findViewById<ImageView>(R.id.category)
        bottnCategory.setOnClickListener {
            val intent = Intent(this, CategoryScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnTransactions = findViewById<ImageView>(R.id.transactions)
        bottnTransactions.setOnClickListener {
            val intent = Intent(this, TransactionsScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnAnalyis = findViewById<ImageView>(R.id.analysis)
        bottnAnalyis.setOnClickListener {
            val intent = Intent(this, AnalysisScreen::class.java)
            startActivity(intent)
            finish()
        }
    }
}