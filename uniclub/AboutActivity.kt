package com.saveetha.clubeventmanagement

import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        findViewById<ImageButton>(R.id.back_button).setOnClickListener { finish() }

        findViewById<LinearLayout>(R.id.terms_item).setOnClickListener {
            Toast.makeText(this, "Terms of Service tapped", Toast.LENGTH_SHORT).show()
            // TODO: launch Terms of Service screen or dialog
        }
        findViewById<LinearLayout>(R.id.privacy_item).setOnClickListener {
            Toast.makeText(this, "Privacy Policy tapped", Toast.LENGTH_SHORT).show()
            // TODO: launch Privacy Policy screen or dialog
        }
        findViewById<LinearLayout>(R.id.licenses_item).setOnClickListener {
            Toast.makeText(this, "Licenses tapped", Toast.LENGTH_SHORT).show()
            // TODO: launch Licenses screen or dialog
        }
    }
}
