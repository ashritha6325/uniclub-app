package com.saveetha.clubeventmanagement

import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AccountSettingsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var inputName: TextInputEditText
    private lateinit var inputEmail: TextInputEditText
    private lateinit var inputDepartment: TextInputEditText
    private lateinit var inputYear: TextInputEditText
    private lateinit var inputRole: TextInputEditText
    private lateinit var buttonSave: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_settings)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        inputName = findViewById(R.id.input_full_name)
        inputEmail = findViewById(R.id.input_email)
        inputDepartment = findViewById(R.id.input_department)
        inputYear = findViewById(R.id.input_year)
        inputRole = findViewById(R.id.input_role)
        buttonSave = findViewById(R.id.button_save_profile)

        loadUserProfile()

        buttonSave.setOnClickListener {
            saveUserProfile()
        }
    }

    private fun loadUserProfile() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val docRef = db.collection("users").document(user.uid)
        docRef.get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    inputName.setText(document.getString("fullName") ?: "")
                    inputEmail.setText(document.getString("email") ?: "")
                    inputRole.setText(document.getString("role") ?: "")

                    val role = document.getString("role") ?: ""
                    if (role.equals("Student", ignoreCase = true)) {
                        inputDepartment.setText(document.getString("department") ?: "")
                        inputYear.setText(document.getString("yearLevel") ?: "")
                        inputDepartment.isEnabled = true
                        inputYear.isEnabled = true
                    } else {
                        inputDepartment.setText("-")
                        inputYear.setText("-")
                        inputDepartment.isEnabled = false
                        inputYear.isEnabled = false
                    }

                    inputEmail.isEnabled = false // Email is read-only
                    inputRole.isEnabled = false  // Role is read-only
                } else {
                    Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load profile: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveUserProfile() {
        val user = auth.currentUser ?: return
        val fullName = inputName.text.toString().trim()
        val department = inputDepartment.text.toString().trim()
        val yearLevel = inputYear.text.toString().trim()
        val role = inputRole.text.toString().trim()

        if (TextUtils.isEmpty(fullName)) {
            inputName.error = "Full Name is required"
            inputName.requestFocus()
            return
        }

        if (role.equals("Student", ignoreCase = true)) {
            if (TextUtils.isEmpty(department)) {
                inputDepartment.error = "Department is required"
                inputDepartment.requestFocus()
                return
            }
            if (TextUtils.isEmpty(yearLevel)) {
                inputYear.error = "Year level is required"
                inputYear.requestFocus()
                return
            }
        }

        val userMap = mutableMapOf<String, Any>(
            "fullName" to fullName
        )

        if (role.equals("Student", ignoreCase = true)) {
            userMap["department"] = department
            userMap["yearLevel"] = yearLevel
        }

        db.collection("users").document(user.uid)
            .update(userMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update profile: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
