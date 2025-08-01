package com.lakna.finexa

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignOutScreen : AppCompatActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.signout_screen)

        val sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE)

        val btnSignOut = findViewById<Button>(R.id.buttonSignOut)

        btnSignOut.setOnClickListener {
            sharedPreferences.edit().clear().apply()

            Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, LoginScreen::class.java)
            startActivity(intent)
            finish()
        }

        val btnCancel = findViewById<Button>(R.id.buttonCancel)

        btnCancel.setOnClickListener {
            val intent = Intent(this, ProfileScreen::class.java)
            startActivity(intent)
            finish()
        }
    }
}