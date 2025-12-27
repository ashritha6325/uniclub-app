package com.saveetha.clubeventmanagement

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ActivityAccountCreated : AppCompatActivity() {

    private lateinit var backButton: ImageButton
    private lateinit var getStartedButton: Button
    private lateinit var returnToLoginText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_created)

        backButton = findViewById(R.id.back_button)
        getStartedButton = findViewById(R.id.btn_get_started)
        returnToLoginText = findViewById(R.id.return_to_login)

        backButton.setOnClickListener {
            onBackPressed()
        }

        getStartedButton.setOnClickListener {
            // Navigate to HomeActivity (main dashboard)
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        returnToLoginText.setOnClickListener {
            // Navigate to SignInActivity (login screen)
            val intent = Intent(this, SignInActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
