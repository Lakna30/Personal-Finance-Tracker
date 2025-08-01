package com.lakna.finexa

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

class SignupScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.signup_screen)

        val name = findViewById<EditText>(R.id.editTextName)
        val email = findViewById<EditText>(R.id.editTextEmail)
        val mobile = findViewById<EditText>(R.id.editTextPhone)
        val password = findViewById<EditText>(R.id.editTextPW)
        val confirmPassword = findViewById<EditText>(R.id.confirmPassword)
        val termsCheckBox = findViewById<CheckBox>(R.id.agreeTerms)
        val btnSignUp = findViewById<Button>(R.id.buttonSignup)
        val logIn = findViewById<TextView>(R.id.textViewLogin)

        val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)

        setupFieldValidation(name) {
            if (it.isEmpty()) "Full name required" else null
        }

        setupFieldValidation(email) {
            if (it.isEmpty() || !it.contains("@")) "Valid email required" else null
        }

        setupFieldValidation(mobile) {
            if (it.length != 10 || !it.all { ch -> ch.isDigit() }) "Enter 10 digit mobile number" else null
        }

        setupFieldValidation(password) {
            val regex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,}$")
            if (!it.matches(regex)) "Password must have 6+ chars, uppercase, lowercase & number" else null
        }

        setupFieldValidation(confirmPassword) {
            if (it != password.text.toString()) "Passwords do not match" else null
        }

        btnSignUp.setOnClickListener {
            val nameText = name.text.toString()
            val emailText = email.text.toString()
            val mobileText = mobile.text.toString()
            val passwordText = password.text.toString()
            val confirmPasswordText = confirmPassword.text.toString()

            var isValid = true

            if (nameText.isEmpty()) {
                name.error = "Full name required"
                isValid = false
            }

            if (emailText.isEmpty() || !emailText.contains("@")) {
                email.error = "Valid email required"
                isValid = false
            }

            if (mobileText.length != 10 || !mobileText.all { it.isDigit() }) {
                mobile.error = "Enter 10 digit mobile number"
                isValid = false
            }

            val passwordRegex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,}$")
            if (!passwordText.matches(passwordRegex)) {
                password.error = "Password must have 6+ chars, uppercase, lowercase & number"
                isValid = false
            }

            if (confirmPasswordText != passwordText) {
                confirmPassword.error = "Passwords do not match"
                isValid = false
            }

            if (!termsCheckBox.isChecked) {
                Toast.makeText(this, "You must agree to the terms & conditions", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (isValid) {
                val sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)
                with(sharedPreferences.edit()) {
                    putString("name", nameText)
                    putString("email", emailText)
                    putString("mobile", mobileText)
                    putString("password", passwordText)
                    apply()
                }

                Toast.makeText(this, "Sign Up successful!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, LoginScreen::class.java)
                startActivity(intent)
                finish()
            }
        }

        logIn.setOnClickListener {
            val intent = Intent(this, LoginScreen::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setupFieldValidation(
        editText: EditText,
        validate: (String) -> String?
    ) {
        var touched = false

        editText.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                touched = true
                val errorMsg = validate(editText.text.toString())
                if (errorMsg != null) {
                    editText.setError(errorMsg, getDrawable(R.drawable.round_error_24))
                } else {
                    editText.error = null
                }
            }
        }

        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (touched) {
                    val errorMsg = validate(s.toString())
                    if (errorMsg != null) {
                        editText.setError(errorMsg, getDrawable(R.drawable.round_error_24))
                    } else {
                        editText.error = null
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }
}
