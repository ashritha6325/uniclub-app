package com.saveetha.clubeventmanagement.backend

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import com.saveetha.clubeventmanagement.Club
import com.saveetha.clubeventmanagement.Registration

class BackendRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ---------- User Account Creation ----------
    fun createUserAccount(
        name: String,
        email: String,
        password: String,
        role: String,
        department: String?,
        year: String?,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val user = auth.currentUser
                if (user == null) {
                    onResult(false, "User not found after signup")
                    return@addOnSuccessListener
                }
                val userData = hashMapOf<String, Any>(
                    "fullName" to name,
                    "email" to email,
                    "role" to role,
                    "isAdmin" to (role == "Admin")
                )
                if (role == "Student") {
                    userData["department"] = department ?: ""
                    userData["year"] = year ?: ""
                }
                db.collection("users").document(user.uid).set(userData)
                    .addOnSuccessListener { onResult(true, null) }
                    .addOnFailureListener { onResult(false, it.message) }
            }
            .addOnFailureListener { onResult(false, it.message) }
    }

    // ---------- Club Creation ----------
    fun createClubAdmin(
        name: String,
        desc: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val adminId = auth.currentUser?.uid ?: ""
        val club = hashMapOf(
            "name" to name,
            "description" to desc,
            "adminId" to adminId,
            "createdAt" to Timestamp.now()
        )
        db.collection("clubs")
            .add(club)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { onResult(false, it.message) }
    }

    // ---------- Get All Clubs ----------
    fun listenAllClubs(listener: (List<Club>) -> Unit): ListenerRegistration {
        return db.collection("clubs").orderBy("name")
            .addSnapshotListener { snapshot, _ ->
                val results = mutableListOf<Club>()
                snapshot?.forEach { doc ->
                    results.add(
                        Club(
                            id = doc.id,
                            name = doc["name"]?.toString() ?: "",
                            description = doc["description"]?.toString() ?: "",
                            adminId = doc["adminId"]?.toString() ?: ""
                        )
                    )
                }
                listener(results)
            }
    }

    // ---------- Listen to General Registrations (not event-specific) ----------
    fun listenToRegistrations(listener: (List<Registration>) -> Unit): ListenerRegistration {
        return db.collection("registrations")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, _ ->
                val regList = mutableListOf<Registration>()
                snapshots?.forEach { doc ->
                    val registration = doc.toObject(Registration::class.java)
                    registration.id = doc.id
                    regList.add(registration)
                }
                listener(regList)
            }
    }

    // ---------- Listen to Event Details ----------
    fun listenEventDetails(
        eventId: String,
        listener: (DocumentSnapshot?) -> Unit
    ): ListenerRegistration {
        return db.collection("events").document(eventId)
            .addSnapshotListener { snapshot, _ ->
                listener(snapshot)
            }
    }

    // ---------- Check if already registered for event ----------
    fun isAlreadyRegistered(
        eventId: String,
        userId: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        db.collection("event_registrations")
            .whereEqualTo("userId", userId)
            .whereEqualTo("eventId", eventId)
            .get()
            .addOnSuccessListener { snapshot ->
                onResult(!snapshot.isEmpty, null)
            }
            .addOnFailureListener { onResult(false, it.message) }
    }

    // ---------- Register For Event ----------
    fun registerForEvent(
        eventId: String,
        registrationData: Map<String, Any>,
        onResult: (Boolean, String?, String?) -> Unit
    ) {
        db.collection("event_registrations")
            .add(registrationData)
            .addOnSuccessListener { doc ->
                onResult(true, doc.id, null)
            }
            .addOnFailureListener { e ->
                onResult(false, null, e.message)
            }
    }

    // ---------- Listen to Club's Event Registrations (for Admin) ----------
    fun listenClubRegistrations(
        adminId: String,
        onResult: (List<Map<String, Any>>) -> Unit
    ): ListenerRegistration {
        // First listen to events of this admin (adminId)
        return db.collection("events")
            .whereEqualTo("adminId", adminId)
            .addSnapshotListener { eventSnapshot, error ->
                if (error != null || eventSnapshot == null) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }
                val eventIds = eventSnapshot.documents.map { it.id }
                if (eventIds.isEmpty()) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }
                // Firestore allows max 10 items in whereIn
                val limitedEventIds = eventIds.take(10)
                db.collection("event_registrations")
                    .whereIn("eventId", limitedEventIds)
                    .get()
                    .addOnSuccessListener { regSnapshot ->
                        val list = regSnapshot.documents.mapNotNull { it.data }
                        onResult(list)
                    }
                    .addOnFailureListener { onResult(emptyList()) }
            }
    }
}
