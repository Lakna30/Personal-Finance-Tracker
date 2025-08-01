package com.lakna.finexa

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import android.app.DatePickerDialog
import android.widget.ImageView
import java.util.*
import androidx.appcompat.app.AppCompatActivity

class EditProfileScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.editprofile_screen)

        val nameText = findViewById<TextView>(R.id.editProfileName)
        val emailText = findViewById<EditText>(R.id.editProfileEmail)
        val phoneText = findViewById<EditText>(R.id.editProfilePhone)
        val genderGroup = findViewById<RadioGroup>(R.id.genderRadioGroup)
        val maleRadio = findViewById<RadioButton>(R.id.radioButton1)
        val femaleRadio = findViewById<RadioButton>(R.id.radioButton2)
        val dob = findViewById<EditText>(R.id.expenseDate)

        val sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE)
        val fullName = sharedPreferences.getString("name", "User")
        val email = sharedPreferences.getString("email", "")
        val phone = sharedPreferences.getString("mobile", "")
        val savedGender = sharedPreferences.getString("gender", "")
        val savedDob = sharedPreferences.getString("dob", "")

        nameText.text = fullName
        emailText.setText(email)
        phoneText.setText(phone)
        dob.setText(savedDob)

        emailText.isEnabled = false
        emailText.isFocusable = false

        when (savedGender) {
            "Male" -> maleRadio.isChecked = true
            "Female" -> femaleRadio.isChecked = true
        }

        dob.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            val dpd = DatePickerDialog(this, { _, y, m, d ->
                val date = "${y}-${m + 1}-${d}"
                dob.setText(date)
            }, year, month, day)

            dpd.show()
        }

        val editButton = findViewById<Button>(R.id.updateButton)
        editButton.setOnClickListener {

            val updatedPhone = phoneText.text.toString()
            val updatedDob = dob.text.toString()

            val selectedGenderId = genderGroup.checkedRadioButtonId

            val selectedGender = if (selectedGenderId != -1) {
                findViewById<RadioButton>(selectedGenderId).text.toString()
            } else {
                ""
            }

            sharedPreferences.edit().apply {
                putString("mobile", updatedPhone)
                putString("dob", updatedDob)
                putString("gender", selectedGender)
                apply()
            }

            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
        }

        val backArrow = findViewById<ImageView>(R.id.profileEditBack)
        backArrow.setOnClickListener {
            val intent = Intent(this, ProfileScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnHome = findViewById<ImageView>(R.id.home)
        bottnHome.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnCategory = findViewById<ImageView>(R.id.category)
        bottnCategory.setOnClickListener {
            val intent = Intent(this, CategoryScreen::class.java)
            startActivity(intent)
            finish()
        }

        findViewById<ImageView>(R.id.analysis).setOnClickListener {
            val intent = Intent(this, AnalysisScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnTransactions = findViewById<ImageView>(R.id.transactions)
        bottnTransactions.setOnClickListener {
            val intent = Intent(this, TransactionsScreen::class.java)
            startActivity(intent)
            finish()
        }

    }
}