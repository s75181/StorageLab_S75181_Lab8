package com.example.storagelab_s75181

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75181.databinding.ActivityTask8Binding

class Task8Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask8Binding

    private val helper by lazy {
        DbHelper(this)
    }

    private val db by lazy {
        helper.writableDatabase
    }

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Prepare four students
        helper.seedIfEmpty()

        // BUTTON 1: DISPLAY ALL STUDENTS
        b.btnLoop.setOnClickListener {

            b.tvOutput.text = ""

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { cursor ->

                if (cursor.moveToFirst()) {

                    do {
                        val id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                        )

                        val email = cursor.getString(
                            cursor.getColumnIndexOrThrow("email")
                        )

                        show("$id : $email")

                    } while (cursor.moveToNext())

                } else {
                    show("No rows found")
                }
            }
        }

        // BUTTON 2: TRACE CURSOR POSITION
        b.btnTrace.setOnClickListener {

            b.tvOutput.text = ""

            db.query(
                "students",
                arrayOf("id", "email"),
                "name LIKE ?",
                arrayOf("L%"),
                null,
                null,
                "id DESC"
            ).use { cursor ->

                var count = 0

                while (cursor.moveToNext()) {

                    val id = cursor.getInt(0)
                    val email = cursor.getString(1)

                    show("$id : $email")
                    count++
                }

                show("Total results: $count")
            }
        }

        // BUTTON 3: TEST CURSOR ERRORS
        b.btnCrash.setOnClickListener {

            b.tvOutput.text = ""

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { cursor ->

                try {
                    show(cursor.getString(1))

                } catch (e: Exception) {
                    show("Error 1: ${e.javaClass.simpleName}")
                }

                try {
                    cursor.getColumnIndexOrThrow("nama")

                } catch (e: Exception) {
                    show("Error 2: ${e.javaClass.simpleName}")
                }
            }
        }

        // BUTTON 4: SEARCH STUDENT
        b.btnSearch.setOnClickListener {

            b.tvOutput.text = ""

            val keyword = b.etSearch.text.toString().trim()

            if (keyword.isEmpty()) {
                show("Please enter a student name")
                b.lvStudents.adapter = null
                return@setOnClickListener
            }

            val results = helper.search(keyword)

            val displayList = results.map {
                "${it.id} | ${it.name} (${it.email})"
            }

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                displayList
            )

            b.lvStudents.adapter = adapter

            if (results.isEmpty()) {
                show("No results found")
                show("Count: 0")
            } else {
                show("Found ${results.size} student(s)")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        helper.close()
    }
}
