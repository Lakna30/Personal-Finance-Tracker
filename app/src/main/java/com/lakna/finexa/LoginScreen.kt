package com.lakna.finexa

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class LoginScreen : AppCompatActivity() {

    private var emailTouched = false
    private var passwordTouched = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_screen)

        val email = findViewById<EditText>(R.id.editTextEmailAddress)
        val password = findViewById<EditText>(R.id.editTextPassword)
        val btnLogIn = findViewById<Button>(R.id.loginButton)
        val forgotPW = findViewById<TextView>(R.id.textViewForgot)
        val signUp = findViewById<TextView>(R.id.textViewSignup)

        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        val savedEmail = sharedPreferences.getString("email", "")
        val savedPassword = sharedPreferences.getString("password", "")

        email.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) emailTouched = true
        }
        password.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) passwordTouched = true
        }

        email.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (emailTouched && !s.isNullOrEmpty()) {
                    email.error = null
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        password.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (passwordTouched && !s.isNullOrEmpty()) {
                    password.error = null
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnLogIn.setOnClickListener {
            val inputEmail = email.text.toString()
            val inputPassword = password.text.toString()

            val storedEmail = sharedPreferences.getString("email", null)
            val storedPassword = sharedPreferences.getString("password", null)

            if (inputEmail == storedEmail && inputPassword == storedPassword) {
                val intent = Intent(this, HomeScreen::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "User not found.", Toast.LENGTH_SHORT).show()
            }

            var isValid = true

            if (inputEmail.isEmpty()) {
                email.error = "Enter email"
                isValid = false
            }

            if (inputPassword.isEmpty()) {
                password.error = "Enter password"
                isValid = false
            }

            if (isValid) {
                if (inputEmail == savedEmail && inputPassword == savedPassword) {
                    Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                } else {
                    password.error = "Invalid credentials"
                }
            }
        }

        forgotPW.setOnClickListener {
            val intent = Intent(this, ResetPasswordScreen::class.java)
            startActivity(intent)
            finish()
        }

        signUp.setOnClickListener {
            val intent = Intent(this, SignupScreen::class.java)
            startActivity(intent)
            finish()
        }
    }
}