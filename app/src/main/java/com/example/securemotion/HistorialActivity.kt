package com.example.securemotion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistorialActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_historial)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBack = findViewById<Button>(R.id.btnBack)
        val rvHistory = findViewById<RecyclerView>(R.id.rvHistory)
        val tvEmptyHistory = findViewById<TextView>(R.id.tvEmptyHistory)

        btnBack.setOnClickListener {
            finish()
        }

        val events = StorageManager(this).getEvents()

        if (events.isEmpty()) {
            rvHistory.visibility = View.GONE
            tvEmptyHistory.visibility = View.VISIBLE
        } else {
            rvHistory.visibility = View.VISIBLE
            tvEmptyHistory.visibility = View.GONE
            rvHistory.layoutManager = LinearLayoutManager(this)
            rvHistory.adapter = EventAdapter(events)
        }
    }

    private class EventAdapter(
        private val items: List<AlarmEvent>
    ) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

        class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvEventType: TextView = view.findViewById(R.id.tvEventType)
            val tvEventDetail: TextView = view.findViewById(R.id.tvEventDetail)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_evento, parent, false)
            return EventViewHolder(view)
        }

        override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
            val item = items[position]
            holder.tvEventType.text = item.type
            holder.tvEventDetail.text = item.detail
        }

        override fun getItemCount(): Int = items.size
    }
}