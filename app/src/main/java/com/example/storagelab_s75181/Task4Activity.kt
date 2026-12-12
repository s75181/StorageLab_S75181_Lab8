
package com.example.storagelab_s75181

import android.os.Bundle
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s75181.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    private val prefs by lazy {
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // MAKE PHASE: Count screen openings
        val count = prefs.getInt("open_count", 0) + 1

        prefs.edit()
            .putInt("open_count", count)
            .apply()

        show("Screen opened $count times")

        // Load remembered username
        val remember = prefs.getBoolean("remember", false)

        if (remember) {
            b.etName.setText(prefs.getString("name", ""))
            b.cbRemember.isChecked = true
        }

        // SAVE BUTTON
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            val editor = prefs.edit()
                .putInt("age", age)
                .putBoolean("dark", true)

            if (b.cbRemember.isChecked) {
                editor.putString("name", name)
                    .putBoolean("remember", true)
            } else {
                editor.remove("name")
                    .putBoolean("remember", false)
            }

            editor.apply()

            show("Saved successfully!")
        }

        // COMMIT BUTTON
        b.btnCommit.setOnClickListener {

            val success = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()

            show("Commit successful: $success")
        }

        // LOAD BUTTON
        b.btnLoad.setOnClickListener {

            val name = prefs.getString("name", "")
            val age = prefs.getInt("age", 0)
            val dark = prefs.getBoolean("dark", false)
            val remember = prefs.getBoolean("remember", false)
            val opens = prefs.getInt("open_count", 0)

            show("Name: $name")
            show("Age: $age")
            show("Dark mode: $dark")
            show("Remember me: $remember")
            show("Screen opened: $opens times")

            prefs.all.forEach { (key, value) ->
                show("$key = $value")
            }
        }

        // CLEAR BUTTON
        b.btnClear.setOnClickListener {

            prefs.edit()
                .clear()
                .apply()

            b.etName.text.clear()
            b.etAge.text.clear()
            b.cbRemember.isChecked = false

            show("All preferences cleared!")
        }
    }
}
