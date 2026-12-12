package com.example.storagelab_s75181

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class CourseManagerActivity : AppCompatActivity() {

    private lateinit var db: AppDb
    private lateinit var adapter: CourseAdapter

    private var observeJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course_manager)

        db = AppDb.get(applicationContext)

        val etCode = findViewById<EditText>(R.id.etCode)
        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etCredit = findViewById<EditText>(R.id.etCredit)
        val etLecturer = findViewById<EditText>(R.id.etLecturer)
        val etFilterCredit =
            findViewById<EditText>(R.id.etFilterCredit)

        val btnAdd = findViewById<Button>(R.id.btnAddCourse)
        val btnFilter = findViewById<Button>(R.id.btnFilter)
        val btnShowAll = findViewById<Button>(R.id.btnShowAll)

        val recyclerView =
            findViewById<RecyclerView>(R.id.rvCourses)

        adapter = CourseAdapter { course ->
            lifecycleScope.launch {
                db.courses().delete(course.code)
                Toast.makeText(
                    this@CourseManagerActivity,
                    "Course deleted",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Show all courses initially
        observeCourses(db.courses().getAllCourses())

        // Add course
        btnAdd.setOnClickListener {

            val code = etCode.text.toString().trim()
            val title = etTitle.text.toString().trim()
            val creditText = etCredit.text.toString().trim()
            val lecturer = etLecturer.text.toString().trim()

            if (code.isEmpty() || title.isEmpty() ||
                creditText.isEmpty() || lecturer.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val credit = creditText.toIntOrNull()

            if (credit == null || credit <= 0) {
                Toast.makeText(
                    this,
                    "Enter a valid credit number",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                db.courses().add(
                    Course(
                        code = code,
                        title = title,
                        credit = credit,
                        lecturer = lecturer
                    )
                )

                etCode.text.clear()
                etTitle.text.clear()
                etCredit.text.clear()
                etLecturer.text.clear()

                Toast.makeText(
                    this@CourseManagerActivity,
                    "Course saved successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Filter courses by credit
        btnFilter.setOnClickListener {

            val credit = etFilterCredit.text.toString().toIntOrNull()

            if (credit == null) {
                Toast.makeText(
                    this,
                    "Enter a valid credit number",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            observeCourses(
                db.courses().getCoursesByCredit(credit)
            )
        }

        // Show all courses again
        btnShowAll.setOnClickListener {
            etFilterCredit.text.clear()
            observeCourses(db.courses().getAllCourses())
        }
    }

    private fun observeCourses(
        flow: kotlinx.coroutines.flow.Flow<List<Course>>
    ) {
        observeJob?.cancel()

        observeJob = lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                flow.collect { courses ->
                    adapter.updateCourses(courses)
                }
            }
        }
    }
}
