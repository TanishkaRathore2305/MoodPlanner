package com.example.moodplanner

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate

class AnalyticsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)

        val pieChart = findViewById<PieChart>(R.id.pieChart)
        val sharedPref = getSharedPreferences("mood_pref", MODE_PRIVATE)
        val history = sharedPref.getString("mood_history", "") ?: ""

        // Count occurrences
        val moodCounts = mutableMapOf<String, Int>()
        val moods = listOf("Happy", "Sad", "Angry", "Relaxed", "Excited", "Tired", "Anxious")

        moods.forEach { mood ->
            moodCounts[mood] = history.split("\n").count { it == mood }
        }

        val entries = ArrayList<PieEntry>()
        moodCounts.forEach { (mood, count) ->
            if (count > 0) entries.add(PieEntry(count.toFloat(), mood))
        }

        val dataSet = PieDataSet(entries, "Mood Distribution")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
        val data = PieData(dataSet)
        data.setValueTextSize(14f)

        pieChart.data = data
        pieChart.setUsePercentValues(true)
        pieChart.centerText = "Your Moods"
        pieChart.setEntryLabelTextSize(12f)
        pieChart.animateY(1000)
        pieChart.description = Description().apply { text = "" }
        pieChart.invalidate()
    }
}
