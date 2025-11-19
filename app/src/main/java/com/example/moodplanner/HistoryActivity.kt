package com.example.moodplanner

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.google.firebase.firestore.FirebaseFirestore

class HistoryActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var historyContainer: LinearLayout
    private lateinit var pieChart: PieChart
    private lateinit var btnRefresh: Button

    // moods order (keeps colors stable)
    private val moods = listOf("Happy", "Sad", "Angry", "Relaxed", "Excited", "Tired", "Anxious")
    private val colors = listOf(
        Color.parseColor("#FFD54F"), // Happy - amber
        Color.parseColor("#64B5F6"), // Sad - blue
        Color.parseColor("#EF9A9A"), // Angry - red
        Color.parseColor("#A5D6A7"), // Relaxed - green
        Color.parseColor("#FFCC80"), // Excited - orange
        Color.parseColor("#BDBDBD"), // Tired - grey
        Color.parseColor("#D7CCC8")  // Anxious - brownish
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        db = FirebaseFirestore.getInstance()
        historyContainer = findViewById(R.id.historyContainer)
        pieChart = findViewById(R.id.pieChart)
        btnRefresh = findViewById(R.id.btnRefresh)

        setupPieChart()
        loadHistoryAndPopulate()

        btnRefresh.setOnClickListener {
            loadHistoryAndPopulate()
            Toast.makeText(this, "Refreshed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupPieChart() {
        pieChart.setUsePercentValues(true)
        pieChart.description.isEnabled = false
        pieChart.setExtraOffsets(8f, 8f, 8f, 8f)
        pieChart.dragDecelerationFrictionCoef = 0.95f
        pieChart.isDrawHoleEnabled = true
        pieChart.setHoleColor(Color.WHITE)
        pieChart.setTransparentCircleAlpha(110)
        pieChart.setEntryLabelColor(Color.BLACK)
        pieChart.setEntryLabelTextSize(12f)
        val l: Legend = pieChart.legend
        l.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
        l.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        l.orientation = Legend.LegendOrientation.HORIZONTAL
        l.setDrawInside(false)
        l.textSize = 12f
    }

    private fun loadHistoryAndPopulate() {
        historyContainer.removeAllViews()
        // Initialize counts map
        val counts = mutableMapOf<String, Int>()
        for (m in moods) counts[m] = 0

        db.collection("moods")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    showEmptyState()
                    populatePie(counts) // empty chart
                    return@addOnSuccessListener
                }

                // Build list entries and aggregate counts
                for (doc in result) {
                    val mood = doc.getString("mood") ?: "Unknown"
                    val date = doc.getString("date") ?: "N/A"
                    val notes = doc.getString("notes") ?: ""
                    val tasks = doc.getString("tasks") ?: ""

                    // Aggregate only recognized moods
                    if (counts.containsKey(mood)) {
                        counts[mood] = counts[mood]!! + 1
                    } else {
                        // unknown moods will be grouped under "Unknown" in UI
                        counts["Unknown"] = (counts["Unknown"] ?: 0) + 1
                    }

                    // Create a readable entry view
                    val entry = TextView(this).apply {
                        text = buildString {
                            append("📅 $date\n")
                            append("Mood: $mood\n")
                            if (notes.isNotEmpty()) {
                                append("📝 Notes: $notes\n")
                            }
                            if (tasks.isNotEmpty()) {
                                append("✅ Tasks: $tasks\n")
                            }
                        }
                        textSize = 15f
                        setPadding(16, 14, 16, 20)
                    }
                    historyContainer.addView(entry)
                }

                // After populating list, build pie chart
                populatePie(counts)
            }
            .addOnFailureListener { e ->
                Log.e("HistoryActivity", "Firestore read error", e)
                val err = TextView(this).apply {
                    text = "Error loading history:\n${e.message}"
                    textSize = 16f
                    setPadding(16, 16, 16, 16)
                }
                historyContainer.addView(err)
                populatePie(counts) // show empty pie
            }
    }

    private fun showEmptyState() {
        val tv = TextView(this).apply {
            text = "No mood history yet 😅\nStart adding moods to see analytics."
            textSize = 16f
            setPadding(16, 16, 16, 16)
            gravity = Gravity.CENTER
        }
        historyContainer.addView(tv)
    }

    private fun populatePie(counts: Map<String, Int>) {
        // Create entries only for moods with count > 0
        val entries = mutableListOf<PieEntry>()
        val entryColors = mutableListOf<Int>()

        for ((index, mood) in moods.withIndex()) {
            val c = counts[mood] ?: 0
            if (c > 0) {
                entries.add(PieEntry(c.toFloat(), mood))
                entryColors.add(colors.getOrElse(index) { Color.LTGRAY })
            }
        }

        // If no data, add tiny entry so chart doesn't crash
        if (entries.isEmpty()) {
            entries.add(PieEntry(1f, "No Data"))
            entryColors.add(Color.LTGRAY)
            pieChart.centerText = "No data"
        } else {
            pieChart.centerText = "Mood distribution"
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = entryColors
        dataSet.sliceSpace = 2f
        dataSet.valueTextSize = 12f
        dataSet.valueTextColor = Color.BLACK

        val data = PieData(dataSet)
        pieChart.data = data
        pieChart.invalidate() // refresh
        pieChart.animateY(600)
    }
}
