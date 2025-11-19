package com.example.moodplanner

import android.content.Context

object AppStorage {

    fun saveData(context: Context, key: String, value: String) {
        val sp = context.getSharedPreferences("MoodPlannerData", Context.MODE_PRIVATE)
        sp.edit().putString(key, value).apply()
    }

    fun getData(context: Context, key: String): String? {
        val sp = context.getSharedPreferences("MoodPlannerData", Context.MODE_PRIVATE)
        return sp.getString(key, "")
    }
}
