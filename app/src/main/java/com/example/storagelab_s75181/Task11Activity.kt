package com.example.storagelab_s75181

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Task11Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task11)

        // Connect buttons
        val btnRoom = findViewById<Button>(R.id.btnRoom)
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        val btnAttachment = findViewById<Button>(R.id.btnAttachment)
        val btnExport = findViewById<Button>(R.id.btnExport)

        val txtResult = findViewById<TextView>(R.id.txtResult)

        // Room Database
        btnRoom.setOnClickListener {
            txtResult.text = "Room Database: Notes storage selected"
        }

        // DataStore
        btnSettings.setOnClickListener {
            txtResult.text = "DataStore: Settings storage selected"
        }

        // Internal Files
        btnAttachment.setOnClickListener {
            txtResult.text = "Files: Image attachment storage selected"
        }

        // Storage Access Framework
        btnExport.setOnClickListener {
            txtResult.text = "SAF: Export note selected"
        }
    }
}
