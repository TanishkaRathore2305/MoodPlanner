
package com.example.moodplanner

import com.google.firebase.firestore.FirebaseFirestore

object FirebaseHelper {
    private val db = FirebaseFirestore.getInstance()

    fun saveMood(mood: String, notes: String, tasks: String, date: String) {
        val moodData = hashMapOf(
            "mood" to mood,
            "notes" to notes,
            "tasks" to tasks,
            "date" to date
        )
        db.collection("moods")
            .add(moodData)
            .addOnSuccessListener { println("✅ Mood saved!") }
            .addOnFailureListener { e -> println("❌ Error: ${e.message}") }
    }

    fun getMoodHistory(onResult: (List<Map<String, Any>>) -> Unit) {
        db.collection("moods").get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { it.data }
                onResult(list)
            }
            .addOnFailureListener { e ->
                println("❌ Error fetching: ${e.message}")
                onResult(emptyList())
            }
    }
}
