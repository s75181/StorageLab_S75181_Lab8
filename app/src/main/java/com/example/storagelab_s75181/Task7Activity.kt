
package com.example.storagelab_s75181

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75181.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask7Binding

    private val helper by lazy { DbHelper(this) }
    private val db: SQLiteDatabase by lazy {
        helper.writableDatabase
    }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    // INSERT STUDENT
    private fun insertStudent() {

        val name = b.etName.text.toString().trim()
        val email = b.etEmail.text.toString().trim()

        if (name.isBlank()) {
            show("Name cannot be blank")
            return
        }

        if (!email.contains("@")) {
            show("Enter a valid email")
            return
        }

        val exists = db.rawQuery(
            "SELECT id FROM students WHERE email = ?",
            arrayOf(email)
        ).use { it.moveToFirst() }

        if (exists) {
            show("Email already exists!")
            return
        }

        val cv = ContentValues().apply {
            put("name", name)
            put("email", email)
        }

        val result = db.insert("students", null, cv)

        show(
            if (result == -1L)
                "Insert failed"
            else
                "Student inserted! ID = $result"
        )

        refreshList()
    }

    // UPDATE STUDENT
    private fun updateStudent() {

        val id = b.etId.text.toString().trim()
        val email = b.etEmail.text.toString().trim()

        if (id.isBlank() || !email.contains("@")) {
            show("Enter valid ID and email")
            return
        }

        val cv = ContentValues().apply {
            put("email", email)
        }

        val result = db.update(
            "students",
            cv,
            "id = ?",
            arrayOf(id)
        )

        show("$result row(s) updated")
        refreshList()
    }

    // DELETE STUDENT WITH CONFIRMATION
    private fun deleteStudent() {

        val id = b.etId.text.toString().trim()

        if (id.isBlank()) {
            show("Enter student ID")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirm Delete")
            .setMessage("Are you sure you want to delete student ID $id?")
            .setPositiveButton("Yes") { _, _ ->

                val result = db.delete(
                    "students",
                    "id = ?",
                    arrayOf(id)
                )

                show("$result row(s) deleted")
                refreshList()
            }
            .setNegativeButton("No", null)
            .show()
    }

    // LIST STUDENTS
    private fun listStudents() {
        refreshList()
    }

    // REFRESH LIST AND TOTAL
    private fun refreshList() {

        b.tvOutput.text = ""

        db.rawQuery(
            "SELECT id, name, email FROM students ORDER BY id",
            null
        ).use { cursor ->

            show("Total students: ${cursor.count}")

            while (cursor.moveToNext()) {

                show(
                    "${cursor.getInt(0)} | " +
                            "${cursor.getString(1)} | " +
                            "${cursor.getString(2)}"
                )
            }
        }
    }

    // UNSAFE SEARCH (DEMONSTRATION ONLY)
    private fun unsafeSearch() {

        val q = b.etName.text.toString()

        try {
            db.rawQuery(
                "SELECT id, name FROM students WHERE name = '$q'",
                null
            ).use { cursor ->

                show("[unsafe] ${cursor.count} results")

                while (cursor.moveToNext()) {
                    show(
                        "${cursor.getInt(0)} | ${cursor.getString(1)}"
                    )
                }
            }
        } catch (e: SQLiteException) {
            show("SQL Error: ${e.message}")
        }
    }

    // SAFE SEARCH
    private fun safeSearch() {

        val q = b.etName.text.toString()

        db.rawQuery(
            "SELECT id, name FROM students WHERE name = ?",
            arrayOf(q)
        ).use { cursor ->

            show("[safe] ${cursor.count} results")

            while (cursor.moveToNext()) {
                show(
                    "${cursor.getInt(0)} | ${cursor.getString(1)}"
                )
            }
        }
    }

    // ON CREATE
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnInsert.setOnClickListener {
            insertStudent()
        }

        b.btnUpdate.setOnClickListener {
            updateStudent()
        }

        b.btnDelete.setOnClickListener {
            deleteStudent()
        }

        b.btnList.setOnClickListener {
            listStudents()
        }

        b.btnSearchUnsafe.setOnClickListener {
            unsafeSearch()
        }

        b.btnSearchSafe.setOnClickListener {
            safeSearch()
        }
    }

    // CLOSE DATABASE
    override fun onDestroy() {
        if (::b.isInitialized) {
            helper.close()
        }
        super.onDestroy()
    }
}
