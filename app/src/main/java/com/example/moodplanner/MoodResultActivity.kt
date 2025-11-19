package com.example.moodplanner

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MoodResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_result)

        val mood = intent.getStringExtra("MOOD") ?: "Unknown"

        val moodTextView = findViewById<TextView>(R.id.tvMoodResult)
        val layout = findViewById<LinearLayout>(R.id.moodResultLayout)

        // Define mood-specific messages, colors, and emojis
        val (emoji, message, colorRes) = when (mood) {
            "Happy" -> Triple("😄", "Your happiness is contagious! Keep smiling!", R.color.mood_happy)
            "Sad" -> Triple("😢", "It’s okay to feel sad. Take care of yourself today.", R.color.mood_sad)
            "Angry" -> Triple("😠", "Take a deep breath. You’ve got this!", R.color.mood_angry)
            "Relaxed" -> Triple("😌", "You’re at peace — enjoy your calm energy.", R.color.mood_relaxed)
            "Excited" -> Triple("🤩", "Your excitement lights up the world!", R.color.mood_excited)
            "Tired" -> Triple("😴", "You’ve done enough — rest and recharge.", R.color.mood_tired)
            "Anxious" -> Triple("😰", "Try to breathe slowly — it will be okay.", R.color.mood_anxious)
            else -> Triple("🙂", "Every mood is valid — you’re doing great.", R.color.mood_default)
        }

        // Update the layout dynamically
        layout.setBackgroundColor(ContextCompat.getColor(this, colorRes))
        moodTextView.text = "$emoji  $message"
    }
}
