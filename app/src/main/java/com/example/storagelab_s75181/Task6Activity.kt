package com.example.storagelab_s75181

import android.os.Bundle
import android.util.Log
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75181.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask6Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun openSchoolDatabase() {
        db = openOrCreateDatabase("school", MODE_PRIVATE, null)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        openSchoolDatabase()

        // CREATE STUDENTS TABLE
        b.btnCreate.setOnClickListener {
            try {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS students (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT,
                        email TEXT
                    )
                    """.trimIndent()
                )

                show("Table students is ready")

            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }

        // INSERT FOUR STUDENTS
        b.btnInsert.setOnClickListener {
            try {
                db.execSQL(
                    "INSERT INTO students (name, email) VALUES (?, ?)",
                    arrayOf("Bart", "bart@fox.com")
                )

                db.execSQL(
                    "INSERT INTO students (name, email) VALUES (?, ?)",
                    arrayOf("Milhouse", "milhouse@fox.com")
                )

                db.execSQL(
                    "INSERT INTO students (name, email) VALUES (?, ?)",
                    arrayOf("Lisa", "lisa@fox.com")
                )

                db.execSQL(
                    "INSERT INTO students (name, email) VALUES (?, ?)",
                    arrayOf("Ralph", "ralph@fox.com")
                )

                show("4 students inserted successfully")

            } catch (e: SQLiteException) {
                show("Insert error: ${e.message}")
            }
        }

        // COUNT STUDENTS
        b.btnCount.setOnClickListener {
            try {
                db.rawQuery(
                    "SELECT COUNT(*) FROM students",
                    null
                ).use { cursor ->

                    if (cursor.moveToFirst()) {
                        show("Row count: ${cursor.getInt(0)}")
                    }
                }

            } catch (e: SQLiteException) {
                show("Count error: ${e.message}")
            }
        }

        // BAD SQL TEST
        b.btnBad.setOnClickListener {
            try {
                db.execSQL("CREAT TABLE x (id INTEGER)")

                show("SQL executed")

            } catch (e: SQLiteException) {
                show("SQLite error: ${e.message}")
            }
        }

        // TRANSACTION TEST
        b.btnTransaction.setOnClickListener {
            try {
                db.beginTransaction()

                try {
                    db.execSQL(
                        "INSERT INTO students (name, email) VALUES (?, ?)",
                        arrayOf("Transaction1", "t1@test.com")
                    )

                    db.execSQL(
                        "INSERT INTO students (name, email) VALUES (?, ?)",
                        arrayOf("Transaction2", "t2@test.com")
                    )

                    db.execSQL(
                        "INSERT INTO students (name, email) VALUES (?, ?)",
                        arrayOf("Transaction3", "t3@test.com")
                    )

                    db.execSQL(
                        "INSERT INTO students (name, email) VALUES (?, ?)",
                        arrayOf("Transaction4", "t4@test.com")
                    )

                    db.setTransactionSuccessful()

                    show("Transaction completed: 4 rows inserted")

                } finally {
                    db.endTransaction()
                }

            } catch (e: SQLiteException) {
                show("Transaction error: ${e.message}")
            }
        }

        // MAKE PHASE: COURSES TABLE
        b.btnCourses.setOnClickListener {
            try {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS courses (
                        code TEXT PRIMARY KEY,
                        title TEXT,
                        credit INTEGER
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    "INSERT OR IGNORE INTO courses VALUES (?, ?, ?)",
                    arrayOf("CS101", "Programming", 3)
                )

                db.execSQL(
                    "INSERT OR IGNORE INTO courses VALUES (?, ?, ?)",
                    arrayOf("CS102", "Database", 3)
                )

                db.execSQL(
                    "INSERT OR IGNORE INTO courses VALUES (?, ?, ?)",
                    arrayOf("CS103", "Mathematics", 2)
                )

                db.rawQuery(
                    "SELECT COUNT(*) FROM courses WHERE credit = ?",
                    arrayOf("3")
                ).use { cursor ->

                    if (cursor.moveToFirst()) {
                        show("Courses table created")
                        show("Courses with 3 credits: ${cursor.getInt(0)}")
                    }
                }

            } catch (e: SQLiteException) {
                show("Course error: ${e.message}")
            }
        }

        // DELETE DATABASE SAFELY
        b.btnDrop.setOnClickListener {
            try {
                db.close()

                val deleted = deleteDatabase("school")

                show("Database deleted: $deleted")

                // Reopen a fresh database connection
                openSchoolDatabase()

                show("Database connection reopened")
                show("Press Create Students Table to recreate it")

            } catch (e: Exception) {
                show("Delete error: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }

        super.onDestroy()
    }
}
