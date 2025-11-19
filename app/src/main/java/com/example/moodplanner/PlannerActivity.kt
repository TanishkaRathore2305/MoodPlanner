package com.example.moodplanner

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class PlannerActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var tvMoodTitle: TextView
    private lateinit var tvQuote: TextView
    private lateinit var etNotes: EditText
    private lateinit var btnSaveNotes: Button
    private lateinit var etTask: EditText
    private lateinit var btnAddTask: Button
    private lateinit var tvTasks: TextView
    private lateinit var btnHistory: Button

    private val taskList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_planner)

        db = FirebaseFirestore.getInstance()

        // UI setup
        tvMoodTitle = findViewById(R.id.tvMoodTitle)
        tvQuote = findViewById(R.id.tvQuote)
        etNotes = findViewById(R.id.etNotes)
        btnSaveNotes = findViewById(R.id.btnSaveNotes)
        etTask = findViewById(R.id.etTask)
        btnAddTask = findViewById(R.id.btnAddTask)
        tvTasks = findViewById(R.id.tvTasks)
        btnHistory = findViewById(R.id.btnHistory)

        val mood = intent.getStringExtra("MOOD") ?: "Unknown"
        tvMoodTitle.text = mood
        tvQuote.text = getQuoteForMood(mood)

        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // 🔹 Load saved data from Firestore
        loadMoodData(mood, date)

        // 💾 Save Notes
        btnSaveNotes.setOnClickListener {
            val notes = etNotes.text.toString().trim()
            saveOrUpdateMood(mood, date, notes, taskList)
        }

        // ➕ Add Task
        btnAddTask.setOnClickListener {
            val task = etTask.text.toString().trim()
            if (task.isNotEmpty()) {
                taskList.add(task)
                tvTasks.text = taskList.joinToString("\n• ", prefix = "• ")
                etTask.text.clear()
            } else {
                Toast.makeText(this, "Enter a task first!", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ OPEN MOOD HISTORY (instead of 'coming soon')
        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }
    }

    // 🔥 Save or Update mood data (not duplicate)
    private fun saveOrUpdateMood(mood: String, date: String, notes: String, tasks: List<String>) {
        val docId = "$date-$mood" // unique document name for each mood per day

        val data = hashMapOf(
            "date" to date,
            "mood" to mood,
            "notes" to notes,
            "tasks" to tasks.joinToString(", ")
        )

        db.collection("moods").document(docId)
            .set(data) // <- this overwrites or creates if not exists
            .addOnSuccessListener {
                Toast.makeText(this, "Mood data saved ✅", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error saving data: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // 🧠 Load existing data
    private fun loadMoodData(mood: String, date: String) {
        val docId = "$date-$mood"

        db.collection("moods").document(docId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    etNotes.setText(doc.getString("notes") ?: "")
                    val tasks = doc.getString("tasks") ?: ""
                    if (tasks.isNotEmpty()) {
                        taskList.clear()
                        taskList.addAll(tasks.split(", "))
                        tvTasks.text = taskList.joinToString("\n• ", prefix = "• ")
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error loading data ❌", Toast.LENGTH_SHORT).show()
            }
    }

    private fun getQuoteForMood(mood: String): String {
        return when (mood) {
            "Happy" -> "Happiness looks good on you 😊"
            "Sad" -> "It’s okay to cry, it heals 💧"
            "Angry" -> "Let it out, then let it go 🔥"
            "Relaxed" -> "Peace begins with a deep breath 🌿"
            "Excited" -> "Good vibes only ⚡"
            "Tired" -> "Rest is productive too 🌙"
            "Anxious" -> "One step at a time, you’re safe 🌸"
            else -> "Every feeling matters 🌈"
        }
    }
}