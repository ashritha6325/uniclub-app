package com.saveetha.clubeventmanagement

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.saveetha.clubeventmanagement.backend.BackendRepository

class CreateAccountActivity : AppCompatActivity() {

    private lateinit var radioGroupRole: RadioGroup
    private lateinit var radioStudent: RadioButton
    private lateinit var radioAdmin: RadioButton
    private lateinit var inputDepartmentWrap: View
    private lateinit var inputYearWrap: View
    private lateinit var spinnerDepartment: AutoCompleteTextView
    private lateinit var spinnerYear: AutoCompleteTextView
    private lateinit var editTextName: TextInputEditText
    private lateinit var editTextEmail: TextInputEditText
    private lateinit var editTextPassword: TextInputEditText
    private lateinit var editTextConfirm: TextInputEditText
    private lateinit var buttonSignup: MaterialButton
    private lateinit var loginAsStudent: TextView
    private lateinit var loginAsAdmin: TextView

    private val backend = BackendRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_account)

        // Bind views
        radioGroupRole = findViewById(R.id.radioGroupRole)
        radioStudent = findViewById(R.id.radioStudent)
        radioAdmin = findViewById(R.id.radioAdmin)
        inputDepartmentWrap = findViewById(R.id.inputDepartment)
        inputYearWrap = findViewById(R.id.inputYear)
        spinnerDepartment = findViewById(R.id.spinnerDepartment)
        spinnerYear = findViewById(R.id.spinnerYear)
        editTextName = findViewById(R.id.editTextName)
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPassword = findViewById(R.id.editTextPassword)
        editTextConfirm = findViewById(R.id.editTextConfirmPassword)
        buttonSignup = findViewById(R.id.buttonSignup)
        loginAsStudent = findViewById(R.id.loginAsStudent)
        loginAsAdmin = findViewById(R.id.loginAsAdmin)

        val departments = listOf(
            "Computer Science",
            "Electrical Engineering",
            "Mechanical Engineering",
            "Civil Engineering",
            "Business Administration"
        )
        val years = listOf("1", "2", "3", "4", "Graduate")

        spinnerDepartment.setAdapter(
            ArrayAdapter(this, R.layout.item_dropdown, departments)
        )
        spinnerYear.setAdapter(
            ArrayAdapter(this, R.layout.item_dropdown, years)
        )

        fun updateInputVisibility() {
            if (radioStudent.isChecked) {
                inputDepartmentWrap.visibility = View.VISIBLE
                inputYearWrap.visibility = View.VISIBLE
            } else {
                inputDepartmentWrap.visibility = View.GONE
                inputYearWrap.visibility = View.GONE
                spinnerDepartment.setText("")
                spinnerYear.setText("")
            }
        }

        radioGroupRole.setOnCheckedChangeListener { _, _ -> updateInputVisibility() }
        updateInputVisibility()

        buttonSignup.setOnClickListener {
            val name = editTextName.text?.trim().toString()
            val email = editTextEmail.text?.trim().toString()
            val password = editTextPassword.text.toString()
            val confirm = editTextConfirm.text.toString()
            val role = when {
                radioStudent.isChecked -> "Student"
                radioAdmin.isChecked -> "Admin"
                else -> null
            }
            val department = spinnerDepartment.text?.toString()
            val year = spinnerYear.text?.toString()

            // Validation
            if (name.isEmpty()) {
                editTextName.error = "Required"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                editTextEmail.error = "Required"
                return@setOnClickListener
            }
            if (!email.endsWith(".edu", true) && !email.endsWith(".com", true)) {
                editTextEmail.error = "Use .edu or .com address"
                return@setOnClickListener
            }
            if (password.length < 6) {
                editTextPassword.error = "Minimum 6 characters"
                return@setOnClickListener
            }
            if (confirm != password) {
                editTextConfirm.error = "Passwords don't match"
                return@setOnClickListener
            }
            if (role == null) {
                Toast.makeText(this, "Select a role", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (role == "Student" && (department.isNullOrEmpty() || year.isNullOrEmpty())) {
                Toast.makeText(this, "Select department and year", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            buttonSignup.isEnabled = false

            backend.createUserAccount(name, email, password, role, department, year) { success, error ->
                runOnUiThread {
                    buttonSignup.isEnabled = true
                    if (success) {
                        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                        // Navigate according to role
                        if (role == "Admin") {
                            startActivity(Intent(this, DashboardActivity::class.java))
                        } else {
                            startActivity(Intent(this, HomeActivity::class.java))
                        }
                        finish()
                    } else {
                        Toast.makeText(this, "Failed: $error", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        loginAsStudent.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }

        loginAsAdmin.setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
            finish()
        }
    }
}
