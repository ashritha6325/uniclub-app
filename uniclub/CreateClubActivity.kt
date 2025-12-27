package com.saveetha.clubeventmanagement

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.saveetha.clubeventmanagement.backend.BackendRepository

class CreateClubActivity : AppCompatActivity() {
    private val backend = BackendRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_club)

        val etName = findViewById<EditText>(R.id.et_club_name)
        val etDesc = findViewById<EditText>(R.id.et_club_description)
        val btn = findViewById<Button>(R.id.btn_create_club)

        btn.setOnClickListener {
            val name = etName.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            if (name.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            backend.createClubAdmin(name, desc) { ok, error ->
                runOnUiThread {
                    if (ok) {
                        Toast.makeText(this, "Created!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Failed: $error", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
