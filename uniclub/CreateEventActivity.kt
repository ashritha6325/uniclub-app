package com.saveetha.clubeventmanagement

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class CreateEventActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etLocation: EditText
    private lateinit var etDate: EditText
    private lateinit var etVenue: EditText
    private lateinit var etClubName: EditText
    private lateinit var etDeadline: EditText
    private lateinit var etMaxParticipants: EditText

    private lateinit var btnCreateEvent: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private val calendar = Calendar.getInstance()
    private val TAG = "CreateEventActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContentView(R.layout.activity_create_event)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        etTitle = findViewById(R.id.edit_event_title)
        etDescription = findViewById(R.id.edit_event_description)
        etLocation = findViewById(R.id.edit_event_venue)
        etDate = findViewById(R.id.edit_event_date)
        etVenue = findViewById(R.id.edit_event_venue)
        etClubName = findViewById(R.id.edit_club_name)
        etDeadline = findViewById(R.id.edit_deadline)
        etMaxParticipants = findViewById(R.id.edit_max_participants)

        btnCreateEvent = findViewById(R.id.btn_create_event)

        setBlackInputText()

        btnCreateEvent.setOnClickListener { createEvent() }

        setupDatePicker(etDate)
        setupDatePicker(etDeadline)
    }

    private fun setBlackInputText() {
        val black = resources.getColor(android.R.color.black)
        etTitle.setTextColor(black)
        etDescription.setTextColor(black)
        etLocation.setTextColor(black)
        etDate.setTextColor(black)
        etVenue.setTextColor(black)
        etClubName.setTextColor(black)
        etDeadline.setTextColor(black)
        etMaxParticipants.setTextColor(black)
    }

    private fun setupDatePicker(editText: EditText) {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
            calendar.set(year, month, day)
            val sdf = SimpleDateFormat("yyyy / MM / dd", Locale.getDefault())
            editText.setText(sdf.format(calendar.time))
        }
        editText.setOnClickListener {
            // Use the custom styled DatePickerDialog to ensure black text visibility
            DatePickerDialog(
                this,
                R.style.CustomDatePickerDialogTheme,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun createEvent() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val dateStr = etDate.text.toString().trim()
        val venue = etVenue.text.toString().trim()
        val clubName = etClubName.text.toString().trim()
        val deadline = etDeadline.text.toString().trim()
        val maxParticipantsStr = etMaxParticipants.text.toString().trim()

        if (title.isEmpty() || description.isEmpty() || location.isEmpty()
            || dateStr.isEmpty() || venue.isEmpty() || clubName.isEmpty()
            || deadline.isEmpty() || maxParticipantsStr.isEmpty()
        ) {
            Toast.makeText(this, "Please fill all required fields.", Toast.LENGTH_SHORT).show()
            return
        }

        val maxParticipants = maxParticipantsStr.toIntOrNull()
        if (maxParticipants == null || maxParticipants <= 0) {
            Toast.makeText(this, "Please enter a valid number for max participants.", Toast.LENGTH_SHORT).show()
            return
        }

        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to create an event.", Toast.LENGTH_SHORT).show()
            return
        }

        val eventDoc = db.collection("events").document()
        val eventId = eventDoc.id

        saveEventData(
            eventId, title, description, location, dateStr, venue,
            clubName, deadline, maxParticipants, currentUser.uid, eventDoc
        )
    }

    private fun saveEventData(
        eventId: String, title: String, description: String, location: String,
        dateStr: String, venue: String, clubName: String, deadline: String,
        maxParticipants: Int, adminId: String, docRef: com.google.firebase.firestore.DocumentReference
    ) {
        val eventMap = mutableMapOf<String, Any>(
            "title" to title,
            "description" to description,
            "location" to location,
            "date" to dateStr,
            "venue" to venue,
            "organizer" to clubName,
            "deadline" to deadline,
            "maxParticipants" to maxParticipants,
            "adminId" to adminId
        )

        docRef.set(eventMap).addOnSuccessListener {
            Toast.makeText(this, "Event created successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Failed to create event: ${e.message}", Toast.LENGTH_LONG).show()
            Log.e(TAG, "Firestore save failed", e)
        }
    }
}
