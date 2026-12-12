package com.example.storagelab_s75181

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab_s75181.databinding.ActivityTask5Binding
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException

class Task5Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask5Binding

    private var updatingUi = false

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        // RUN PHASE: Observe DataStore continuously
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dataStore.data
                    .catch { e ->
                        if (e is IOException) {
                            emit(emptyPreferences())
                        } else {
                            throw e
                        }
                    }
                    .collect { prefs ->

                        val name = prefs[Keys.NAME] ?: "(none yet)"
                        val age = prefs[Keys.AGE] ?: 0
                        val dark = prefs[Keys.DARK] ?: false
                        val font = prefs[Keys.FONT_SIZE] ?: 1

                        updatingUi = true

                        // Refill saved values
                        b.etName.setText(
                            if (name == "(none yet)") "" else name
                        )

                        b.etAge.setText(
                            if (age == 0) "" else age.toString()
                        )

                        b.swDark.isChecked = dark

                        when (font) {
                            0 -> b.rgFont.check(R.id.rbSmall)
                            1 -> b.rgFont.check(R.id.rbMedium)
                            2 -> b.rgFont.check(R.id.rbLarge)
                        }

                        // Live display
                        b.tvLive.text =
                            "Current name: $name\n" +
                                    "Age: $age\n" +
                                    "Dark mode: $dark\n" +
                                    "Font size: $font"

                        // Apply font size
                        b.tvLive.textSize = when (font) {
                            0 -> 14f
                            1 -> 18f
                            else -> 24f
                        }

                        // Apply dark mode
                        AppCompatDelegate.setDefaultNightMode(
                            if (dark)
                                AppCompatDelegate.MODE_NIGHT_YES
                            else
                                AppCompatDelegate.MODE_NIGHT_NO
                        )

                        updatingUi = false

                        Log.d("LAB", "collect: $name")
                    }
            }
        }

        // SAVE BUTTON
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            val dark = b.swDark.isChecked

            val font = when (b.rgFont.checkedRadioButtonId) {
                R.id.rbSmall -> 0
                R.id.rbLarge -> 2
                else -> 1
            }

            lifecycleScope.launch {

                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.AGE] = age
                    prefs[Keys.DARK] = dark
                    prefs[Keys.FONT_SIZE] = font
                }

                show("Saved: $name, $age")
            }
        }

        // READ BUTTON
        b.btnRead.setOnClickListener {

            lifecycleScope.launch {

                val prefs = dataStore.data.first()

                val name = prefs[Keys.NAME] ?: ""
                val age = prefs[Keys.AGE] ?: 0

                show("Read: $name, $age")
            }
        }

        // DARK MODE SWITCH
        b.swDark.setOnCheckedChangeListener { _, isChecked ->

            if (!updatingUi) {

                lifecycleScope.launch {

                    dataStore.edit { prefs ->
                        prefs[Keys.DARK] = isChecked
                    }

                    show("Dark mode saved: $isChecked")
                }
            }
        }

        // FONT SIZE RADIO BUTTONS
        b.rgFont.setOnCheckedChangeListener { _, checkedId ->

            if (!updatingUi) {

                val font = when (checkedId) {
                    R.id.rbSmall -> 0
                    R.id.rbLarge -> 2
                    else -> 1
                }

                lifecycleScope.launch {

                    dataStore.edit { prefs ->
                        prefs[Keys.FONT_SIZE] = font
                    }

                    show("Font size saved: $font")
                }
            }
        }
    }
}
