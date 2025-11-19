package com.example.moodplanner

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.analytics.ktx.analytics

class MainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ✅ Initialize Firebase Firestore
        db = FirebaseFirestore.getInstance()

        // ✅ Test Firebase Connection
        val testData = hashMapOf("connected" to true, "timestamp" to System.currentTimeMillis())
        db.collection("test").add(testData)
            .addOnSuccessListener {
                Toast.makeText(this, "🔥 Firebase connected!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Firebase error: ${e.message}", Toast.LENGTH_LONG).show()
            }

        // ✅ Mood buttons
        val moods = mapOf(
            R.id.btnHappy to "Happy",
            R.id.btnSad to "Sad",
            R.id.btnAngry to "Angry",
            R.id.btnRelaxed to "Relaxed",
            R.id.btnExcited to "Excited",
            R.id.btnTired to "Tired",
            R.id.btnAnxious to "Anxious"
        )

        // ✅ Set click listeners for mood buttons
        for ((buttonId, moodName) in moods) {
            findViewById<Button>(buttonId).setOnClickListener {
                saveMoodToFirestore(moodName)
                val intent = Intent(this, PlannerActivity::class.java)
                intent.putExtra("MOOD", moodName)
                startActivity(intent)
            }
        }
    }

    // ✅ Function to save selected mood in Firestore
    private fun saveMoodToFirestore(mood: String) {
        val moodData = hashMapOf(
            "mood" to mood,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("moods").add(moodData)
            .addOnSuccessListener {
                Toast.makeText(this, "Mood saved: $mood 💾", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error saving mood: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
