package com.lakna.finexa

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

class ResetPasswordScreen : AppCompatActivity() {

    private var newPasswordTouched = false
    private var confirmPasswordTouched = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.forgotpw_screen)

        val newPassword = findViewById<EditText>(R.id.editTextNewPW)
        val confirmPassword = findViewById<EditText>(R.id.confirmNewPW)
        val btnReset = findViewById<Button>(R.id.resetButton)

        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)

        val passwordRegex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,}$")

        newPassword.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) newPasswordTouched = true
        }

        confirmPassword.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) confirmPasswordTouched = true
        }

        newPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (newPasswordTouched && s != null && s.matches(passwordRegex)) {
                    newPassword.error = null
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        confirmPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val newPwText = newPassword.text.toString()
                if (confirmPasswordTouched && s.toString() == newPwText) {
                    confirmPassword.error = null
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnReset.setOnClickListener {
            val newPasswordText = newPassword.text.toString()
            val confirmPasswordText = confirmPassword.text.toString()

            var isValid = true

            if (!newPasswordText.matches(passwordRegex)) {
                newPassword.error = "Password must have 6+ chars, uppercase, lowercase & number"
                isValid = false
            }

            if (confirmPasswordText != newPasswordText) {
                confirmPassword.error = "Passwords do not match"
                isValid = false
            }

            if (isValid) {
                with(sharedPreferences.edit()) {
                    putString("password", newPasswordText)
                    apply()
                }

                Toast.makeText(this, "Password reset successful!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, LoginScreen::class.java)
                startActivity(intent)
                finish()
            }
        }

        val backArrow = findViewById<ImageView>(R.id.resetPWBack)
        backArrow.setOnClickListener {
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