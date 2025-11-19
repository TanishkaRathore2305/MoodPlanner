package com.example.moodplanner

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.moodplanner.databinding.ActivityAddTaskBinding

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSaveTask.setOnClickListener {
            // For now just close this screen
            finish()
        }
    }
}
