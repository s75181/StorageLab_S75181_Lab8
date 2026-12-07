package com.example.storagelab_s75181

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75181.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // RUN: WRITE FILE
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_PRIVATE).use {
                it.write(text.toByteArray())
            }

            show("Written: $text")
        }

        // RUN: READ FILE
        b.btnRead.setOnClickListener {
            try {
                val text = openFileInput("note.txt")
                    .bufferedReader().use { it.readText() }

                show("Read: $text")

            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // INVESTIGATE: FILE INFORMATION
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")

            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // INVESTIGATE: CACHE
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt")
                .writeText("temporary data")

            show("Written to cacheDir")
        }

        // INVESTIGATE: EXTERNAL STORAGE
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState() ==
                Environment.MEDIA_MOUNTED) {

                val dir = getExternalFilesDir(null)

                if (dir != null) {
                    File(dir, "ext.txt")
                        .writeText("external app-specific data")

                    show("Written to: ${dir.absolutePath}")
                } else {
                    show("External directory unavailable")
                }

            } else {
                show("External storage is not available")
            }
        }

        // MODIFY A: APPEND FILE
        b.btnWrite.setOnLongClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_APPEND).use {
                it.write(
                    ("${System.currentTimeMillis()}: $text\n")
                        .toByteArray()
                )
            }

            show("Appended: $text")
            true
        }

        // MODIFY B: READ LINE BY LINE
        b.btnRead.setOnLongClickListener {
            try {
                openFileInput("note.txt").bufferedReader().use { br ->
                    var n = 1

                    br.forEachLine {
                        show("${n++}. $it")
                    }
                }

            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }

            true
        }

        // MODIFY C: READ RAW RESOURCE
        b.btnRaw.setOnClickListener {
            Scanner(resources.openRawResource(R.raw.sample)).use { sc ->
                while (sc.hasNextLine()) {
                    show(sc.nextLine())
                }
            }
        }

        // MAKE: SAVE NOTE
        b.btnSaveNote.setOnClickListener {
            val name = b.etFileName.text.toString().trim()
            val content = b.etInput.text.toString()

            if (name.isBlank()) {
                show("File name cannot be blank")
            } else if (name.contains("/") ||
                name.contains("\\") ||
                name == "." || name == "..") {

                show("Invalid file name")

            } else {
                openFileOutput(name, MODE_PRIVATE).use {
                    it.write(content.toByteArray())
                }

                show("Saved: $name")
            }
        }

        // MAKE: LIST FILES
        b.btnList.setOnClickListener {
            val files = fileList()

            if (files.isEmpty()) {
                show("No files found")
            } else {
                show("Files:")

                files.forEach {
                    show(it)
                }
            }
        }

        // MAKE: DELETE FILE
        b.btnDelete.setOnClickListener {
            val name = b.etFileName.text.toString().trim()

            if (name.isBlank()) {
                show("File name cannot be blank")
            } else {
                val deleted = deleteFile(name)

                if (deleted) {
                    show("File deleted: $name")
                } else {
                    show("File not found: $name")
                }
            }
        }
    }
}
