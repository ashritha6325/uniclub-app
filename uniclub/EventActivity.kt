package com.saveetha.clubeventmanagement

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity

class EventActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_events)

        // Create or receive list of Event
        val events = mutableListOf<Event>()
        // Example: Populate events


        Log.d("EventActivity", "Passing events: $events")

        // Pass to EventListFragment
        val fragment = EventListFragment()
        val bundle = Bundle()
        bundle.putParcelableArrayList("events", ArrayList(events))
        fragment.arguments = bundle

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}