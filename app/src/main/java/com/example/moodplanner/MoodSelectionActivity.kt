package com.example.moodplanner

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MoodSelectionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_selection)

        val moodButtons = listOf(
            Pair(findViewById<Button>(R.id.btnHappy), "Happy"),
            Pair(findViewById<Button>(R.id.btnSad), "Sad"),
            Pair(findViewById<Button>(R.id.btnAngry), "Angry"),
            Pair(findViewById<Button>(R.id.btnRelaxed), "Relaxed"),
            Pair(findViewById<Button>(R.id.btnExcited), "Excited"),
            Pair(findViewById<Button>(R.id.btnTired), "Tired"),
            Pair(findViewById<Button>(R.id.btnAnxious), "Anxious")
        )

        for ((button, moodName) in moodButtons) {
            button.setOnClickListener {
                val intent = Intent(this, PlannerActivity::class.java)
                intent.putExtra("MOOD", moodName)
                startActivity(intent)
            }
        }
    }
}
