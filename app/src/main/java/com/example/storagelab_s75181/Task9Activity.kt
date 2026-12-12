package com.example.storagelab_s75181

import android.os.Bundle
import android.database.sqlite.SQLiteDatabase
import android.database.SQLException
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75181.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask9Binding
    private lateinit var db: SQLiteDatabase

    private fun openDb() {
        db = openOrCreateDatabase(
            "import_demo",
            MODE_PRIVATE,
            null
        )
        db.setForeignKeyConstraintsEnabled(true)
    }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
    }

    // IMPORT SQL FILE
    private fun importSql(
        database: SQLiteDatabase,
        resId: Int
    ): Int {

        var count = 0
        val query = StringBuilder()

        Scanner(resources.openRawResource(resId)).use { scan ->

            while (scan.hasNextLine()) {

                val line = scan.nextLine().trim()

                if (line.isBlank() || line.startsWith("--")) {
                    continue
                }

                query.append(line).append("\n")

                if (query.toString().trim().endsWith(";")) {
                    database.execSQL(query.toString())
                    count++
                    query.clear()
                }
            }
        }

        if (query.isNotEmpty()) {
            throw SQLException("SQL statement is missing a semicolon")
        }

        return count
    }

    // COPY DATABASE FROM ASSETS
    private fun copyDatabaseFromAssets(): SQLiteDatabase {

        val target = getDatabasePath("school_copy.db")

        if (!target.exists()) {

            target.parentFile?.mkdirs()

            assets.open("school.db").use { input ->

                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }

        return SQLiteDatabase.openDatabase(
            target.path,
            null,
            SQLiteDatabase.OPEN_READWRITE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        openDb()

        // BUTTON 1: IMPORT SQL
        b.btnImport.setOnClickListener {

            b.tvOutput.text = ""

            try {
                db.beginTransaction()

                try {
                    val n = importSql(db, R.raw.school_seed)

                    db.setTransactionSuccessful()

                    show("$n statements executed")
                    show("Import successful")

                } finally {
                    db.endTransaction()
                }

            } catch (e: Exception) {
                show("Import cancelled: ${e.message}")
            }
        }

        // BUTTON 2: LIST RECORDS
        b.btnList.setOnClickListener {

            b.tvOutput.text = ""

            try {
                db.rawQuery(
                    "SELECT * FROM lecturers",
                    null
                ).use { c ->

                    show("--- ${c.count} lecturers ---")

                    while (c.moveToNext()) {
                        show("${c.getInt(0)} | ${c.getString(1)}")
                    }
                }

                db.rawQuery(
                    "SELECT code, title, credit FROM courses",
                    null
                ).use { c ->

                    show("--- ${c.count} courses ---")

                    while (c.moveToNext()) {
                        show(
                            "${c.getString(0)} | " +
                                    "${c.getString(1)} | " +
                                    "${c.getInt(2)}"
                        )
                    }
                }

            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        }

        // BUTTON 3: RESET DATABASE
        b.btnReset.setOnClickListener {

            b.tvOutput.text = ""

            try {
                db.close()
                deleteDatabase("import_demo")
                openDb()

                db.beginTransaction()

                try {
                    val n = importSql(db, R.raw.school_seed)
                    db.setTransactionSuccessful()

                    show("Database reset successfully")
                    show("$n statements executed")

                } finally {
                    db.endTransaction()
                }

            } catch (e: Exception) {
                show("Reset failed: ${e.message}")
            }
        }

        // EXTENSION: COPY .DB FROM ASSETS
        // Uses btnImport after normal SQL import is complete.
        b.btnImport.setOnLongClickListener {

            b.tvOutput.text = ""

            try {
                copyDatabaseFromAssets().use { copiedDb ->

                    copiedDb.rawQuery(
                        "SELECT COUNT(*) FROM lecturers",
                        null
                    ).use { c ->
                        c.moveToFirst()
                        show("Copied DB lecturers: ${c.getInt(0)}")
                    }

                    copiedDb.rawQuery(
                        "SELECT COUNT(*) FROM courses",
                        null
                    ).use { c ->
                        c.moveToFirst()
                        show("Copied DB courses: ${c.getInt(0)}")
                    }
                }

                show("Assets database copied and opened successfully")

            } catch (e: Exception) {
                show("Assets import error: ${e.message}")
            }

            true
        }
    }

    override fun onDestroy() {
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }
        super.onDestroy()
    }
}
