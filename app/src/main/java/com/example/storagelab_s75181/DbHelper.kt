
package com.example.storagelab_s75181

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

data class Student(
    val id: Int,
    val name: String,
    val email: String
)

class DbHelper(ctx: Context) :
    SQLiteOpenHelper(ctx, "school.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {

        Log.d("LAB", "onCreate called")

        db.execSQL(
            "CREATE TABLE students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, " +
                    "email TEXT)"
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        Log.d("LAB", "onUpgrade $oldVersion -> $newVersion")

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE students ADD COLUMN phone TEXT")
        }
    }

    // Insert four students if database is empty
    fun seedIfEmpty() {

        val db = writableDatabase

        val empty = db.rawQuery(
            "SELECT COUNT(*) FROM students",
            null
        ).use {
            it.moveToFirst() && it.getInt(0) == 0
        }

        if (!empty) return

        val students = listOf(
            "Bart" to "bart@fox.com",
            "Milhouse" to "milhouse@fox.com",
            "Lisa" to "lisa@fox.com",
            "Ralph" to "ralph@fox.com"
        )

        students.forEach { (name, email) ->

            val values = ContentValues().apply {
                put("name", name)
                put("email", email)
            }

            db.insert("students", null, values)
        }
    }

    // Search students using Cursor
    fun search(term: String): List<Student> {

        val list = mutableListOf<Student>()

        readableDatabase.query(
            "students",
            arrayOf("id", "name", "email"),
            "name LIKE ?",
            arrayOf("%$term%"),
            null,
            null,
            "name ASC"
        ).use { cursor ->

            val idIndex =
                cursor.getColumnIndexOrThrow("id")

            val nameIndex =
                cursor.getColumnIndexOrThrow("name")

            val emailIndex =
                cursor.getColumnIndexOrThrow("email")

            while (cursor.moveToNext()) {

                list.add(
                    Student(
                        cursor.getInt(idIndex),
                        cursor.getString(nameIndex),
                        cursor.getString(emailIndex)
                    )
                )
            }
        }

        return list
    }
}
