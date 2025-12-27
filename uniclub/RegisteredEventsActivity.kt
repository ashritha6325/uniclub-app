package com.saveetha.clubeventmanagement

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore

class RegisteredEventsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyMessage: TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private val registeredEvents = mutableListOf<RegisteredEvent>()
    private lateinit var adapter: RegisteredEventsAdapter

    companion object {
        private const val TAG = "RegisteredEventsActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registered_events)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        recyclerView = findViewById(R.id.rv_registered_events)
        emptyMessage = findViewById(R.id.tv_empty_message)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = RegisteredEventsAdapter(registeredEvents) { event ->
            val intent = Intent(this, EventRegistrationsActivity::class.java)
            intent.putExtra("EVENT_ID", event.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        loadRegisteredEvents()
    }

    private fun loadRegisteredEvents() {
        val user = auth.currentUser
        if (user == null) {
            emptyMessage.text = "Please log in to view your registered events."
            emptyMessage.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            return
        }

        db.collection("registrations")
            .whereEqualTo("userId", user.uid)
            .get()
            .addOnSuccessListener { registrationSnapshots ->
                val eventIds = registrationSnapshots.documents.mapNotNull { it.getString("eventId") }
                if (eventIds.isEmpty()) {
                    emptyMessage.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                    return@addOnSuccessListener
                }

                // Firestore "whereIn" supports max 10 items. Paginate if needed.
                db.collection("events")
                    .whereIn(FieldPath.documentId(), eventIds.take(10))
                    .get()
                    .addOnSuccessListener { eventSnapshots ->
                        registeredEvents.clear()
                        for (doc in eventSnapshots.documents) {
                            val event = RegisteredEvent(
                                id = doc.id,
                                title = doc.getString("title") ?: "Untitled",
                                dateTime = doc.getString("dateTime") ?: "TBD",
                                location = doc.getString("location") ?: "TBD"
                            )
                            registeredEvents.add(event)
                        }
                        if (registeredEvents.isEmpty()) {
                            emptyMessage.visibility = View.VISIBLE
                            recyclerView.visibility = View.GONE
                        } else {
                            emptyMessage.visibility = View.GONE
                            recyclerView.visibility = View.VISIBLE
                            adapter.notifyDataSetChanged()
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to load event details", e)
                        emptyMessage.text = "Failed to load your registered events."
                        emptyMessage.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to load user registrations", e)
                emptyMessage.text = "Failed to load your registrations."
                emptyMessage.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            }
    }
}
