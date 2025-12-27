import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView
import com.saveetha.clubeventmanagement.R
import com.saveetha.clubeventmanagement.Event



class EventAdapter(
    private val events: MutableList<Event>,
    private val onRegisterClick: (Event) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): EventViewHolder {
        TODO("Not yet implemented")
    }

    inner class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val registerBtn: Button = view.findViewById(R.id.btn_event_register)
        // ... other views
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]

        // Set button click listener
        holder.registerBtn.setOnClickListener {
            onRegisterClick(event)
        }

        // ... bind other views as needed
    }

    override fun getItemCount(): Int {
        TODO("Not yet implemented")
    }
}
