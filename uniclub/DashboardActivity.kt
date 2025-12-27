package com.saveetha.clubeventmanagement

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var totalEventsTextView: TextView
    private lateinit var totalClubsTextView: TextView
    private lateinit var totalRegistrationsTextView: TextView
    private lateinit var recentActivityContainer: LinearLayout
    private lateinit var recentCreatedContainer: LinearLayout

    private lateinit var btnLogout: Button
    private lateinit var btnCreate: Button
    private lateinit var btnManage: Button
    private lateinit var btnViewRegistrations: Button

    private var eventsListener: ListenerRegistration? = null
    private var clubsListener: ListenerRegistration? = null
    private var registrationsListener: ListenerRegistration? = null
    private var recentActivityListener: ListenerRegistration? = null
    private var recentCreatedEventsListener: ListenerRegistration? = null
    private var recentCreatedClubsListener: ListenerRegistration? = null

    companion object {
        private const val TAG = "DashboardActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        totalEventsTextView = findViewById(R.id.total_events)
        totalClubsTextView = findViewById(R.id.total_clubs)
        totalRegistrationsTextView = findViewById(R.id.total_registrations)
        recentActivityContainer = findViewById(R.id.recent_activity_container)
        recentCreatedContainer = findViewById(R.id.recent_created_container)

        btnLogout = findViewById(R.id.btn_logout)
        btnCreate = findViewById(R.id.btn_create)
        btnManage = findViewById(R.id.btn_manage)
        btnViewRegistrations = findViewById(R.id.btn_view_registrations)

        btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }

        btnCreate.setOnClickListener {
            showChoiceDialog("Create") { isEvent ->
                val intent = if (isEvent) {
                    Intent(this, CreateEventActivity::class.java)
                } else {
                    Intent(this, CreateClubActivity::class.java)
                }
                startActivitySafely(intent)
            }
        }

        btnManage.setOnClickListener {
            showChoiceDialog("Manage") { isEvent ->
                val intent = if (isEvent) {
                    Intent(this, ManageEventsActivity::class.java)
                } else {
                    Intent(this, ManageClubsActivity::class.java)
                }
                startActivitySafely(intent)
            }
        }

        btnViewRegistrations.setOnClickListener {
            showChoiceDialog("View Registrations") { isEvent ->
                val intent = if (isEvent) {
                    Intent(this, ViewRegistrationsActivity::class.java)
                } else {
                    Intent(this, ViewClubRegistrationsActivity::class.java)
                }
                startActivitySafely(intent)
            }
        }

        listenToStats()
        listenToRecentActivity()
        listenToRecentCreated()
    }

    override fun onDestroy() {
        eventsListener?.remove()
        clubsListener?.remove()
        registrationsListener?.remove()
        recentActivityListener?.remove()
        recentCreatedEventsListener?.remove()
        recentCreatedClubsListener?.remove()
        super.onDestroy()
    }

    private fun showChoiceDialog(title: String, callback: (Boolean) -> Unit) {
        val options = arrayOf("Event", "Club")
        AlertDialog.Builder(this)
            .setTitle("Select $title Type")
            .setItems(options) { _, which -> callback(which == 0) }
            .setOnCancelListener { }
            .show()
    }

    private fun startActivitySafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start activity $intent", e)
            Toast.makeText(this, "Unable to open this section", Toast.LENGTH_SHORT).show()
        }
    }

    private fun listenToStats() {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        eventsListener = db.collection("events")
            .whereEqualTo("adminId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Events listen failed", error)
                    totalEventsTextView.text = "0"
                    return@addSnapshotListener
                }
                totalEventsTextView.text = snapshot?.size()?.toString() ?: "0"
            }

        clubsListener = db.collection("clubs")
            .whereEqualTo("adminId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Clubs listen failed", error)
                    totalClubsTextView.text = "0"
                    return@addSnapshotListener
                }
                totalClubsTextView.text = snapshot?.size()?.toString() ?: "0"
            }

        db.collection("events")
            .whereEqualTo("adminId", uid)
            .get()
            .addOnSuccessListener { eventSnapshot ->
                val eventIds = eventSnapshot.documents.map { it.id }
                if (eventIds.isEmpty()) {
                    totalRegistrationsTextView.text = "0"
                    return@addOnSuccessListener
                }

                val batchSize = 10
                if (eventIds.size <= batchSize) {
                    registrationsListener = db.collection("registrations")
                        .whereIn("eventId", eventIds)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                Log.e(TAG, "Registrations listen failed", error)
                                totalRegistrationsTextView.text = "0"
                                return@addSnapshotListener
                            }
                            totalRegistrationsTextView.text = snapshot?.size()?.toString() ?: "0"
                        }
                } else {
                    var totalRegs = 0
                    eventIds.chunked(batchSize).forEach { chunk ->
                        db.collection("registrations")
                            .whereIn("eventId", chunk)
                            .get()
                            .addOnSuccessListener { snap ->
                                totalRegs += snap.size()
                                totalRegistrationsTextView.text = totalRegs.toString()
                            }
                            .addOnFailureListener { e ->
                                Log.e(TAG, "Registration batch failed", e)
                                Toast.makeText(this, "Error loading registrations", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed loading registrations", Toast.LENGTH_SHORT).show()
            }
    }

    private fun listenToRecentActivity() {
        recentActivityListener = db.collection("recent_activity")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(5)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Failed to get recent activity", error)
                    recentActivityContainer.removeAllViews()
                    recentActivityContainer.addView(createSimpleTextView("Error loading activity"))
                    return@addSnapshotListener
                }
                recentActivityContainer.removeAllViews()
                if (snapshot == null || snapshot.isEmpty) {
                    recentActivityContainer.addView(createSimpleTextView("No recent activity"))
                    return@addSnapshotListener
                }
                snapshot.documents.forEach { doc ->
                    val desc = doc.getString("description") ?: "No description"
                    val view = layoutInflater.inflate(R.layout.item_recent_activity, recentActivityContainer, false)
                    view.findViewById<TextView>(R.id.activity_description)?.text = desc
                    recentActivityContainer.addView(view)
                }
            }
    }

    private fun listenToRecentCreated() {
        val uid = auth.currentUser?.uid ?: return
        val recentEvents = mutableListOf<RecentItem>()
        val recentClubs = mutableListOf<RecentItem>()

        recentCreatedEventsListener = db.collection("events")
            .whereEqualTo("adminId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(3)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Failed to fetch recent events", error)
                    updateRecentCreatedList(recentEvents, recentClubs)
                    return@addSnapshotListener
                }
                recentEvents.clear()
                snapshot?.documents?.forEach { doc ->
                    recentEvents.add(
                        RecentItem(
                            id = doc.id,
                            title = doc.getString("title") ?: "Unnamed Event",
                            type = "Event",
                            createdAt = doc.getTimestamp("createdAt")
                        )
                    )
                }
                updateRecentCreatedList(recentEvents, recentClubs)
            }

        recentCreatedClubsListener = db.collection("clubs")
            .whereEqualTo("adminId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(3)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Failed to fetch recent clubs", error)
                    updateRecentCreatedList(recentEvents, recentClubs)
                    return@addSnapshotListener
                }
                recentClubs.clear()
                snapshot?.documents?.forEach { doc ->
                    recentClubs.add(
                        RecentItem(
                            id = doc.id,
                            title = doc.getString("name") ?: "Unnamed Club",
                            type = "Club",
                            createdAt = doc.getTimestamp("createdAt")
                        )
                    )
                }
                updateRecentCreatedList(recentEvents, recentClubs)
            }
    }

    private fun updateRecentCreatedList(eventsList: List<RecentItem>, clubsList: List<RecentItem>) {
        val combined = (eventsList + clubsList)
            .filter { it.createdAt != null }
            .sortedByDescending { it.createdAt!!.toDate() }
            .take(3)

        recentCreatedContainer.removeAllViews()
        if (combined.isEmpty()) {
            recentCreatedContainer.addView(createSimpleTextView("No recent events or clubs"))
            return
        }

        combined.forEach { item ->
            recentCreatedContainer.addView(createSimpleTextView("${item.type}: ${item.title}"))
        }
    }

    private fun createSimpleTextView(text: String): TextView {
        return TextView(this).apply {
            setPadding(16, 16, 16, 16)
            textSize = 16f
            this.text = text
        }
    }
}

data class RecentItem(
    val id: String,
    val title: String,
    val type: String,
    val createdAt: Timestamp?
)