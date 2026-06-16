package com.pakumia.haramblocker.ui

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.pakumia.haramblocker.R
import com.pakumia.haramblocker.data.PrefsManager

class SettingsActivity : AppCompatActivity() {
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = PrefsManager.getInstance(this)

        val autoStartSwitch = findViewById<SwitchCompat>(R.id.switch_auto_start)
        autoStartSwitch.isChecked = prefs.autoStart
        autoStartSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.autoStart = isChecked
        }

        val pinSwitch = findViewById<SwitchCompat>(R.id.switch_pin)
        pinSwitch.isChecked = prefs.pinEnabled
        pinSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                showSetPinDialog()
            } else {
                prefs.pinEnabled = false
                prefs.pinHash = null
            }
        }
    }

    private fun showSetPinDialog() {
        val input = EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        input.hint = "4 অঙ্কের PIN দিন"

        AlertDialog.Builder(this)
            .setTitle("PIN সেট করুন")
            .setView(input)
            .setPositiveButton("সাভ করুন") { _, _ ->
                val pin = input.text.toString()
                if (pin.length == 4 && pin.all { it.isDigit() }) {
                    prefs.pinHash = pin.hashCode().toString()
                    prefs.pinEnabled = true
                    Toast.makeText(this, "PIN সংরক্ষিত হয়েছে", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "4 অঙ্কের PIN দিন", Toast.LENGTH_SHORT).show()
                    prefs.pinEnabled = false
                    val pinSwitch = findViewById<SwitchCompat>(R.id.switch_pin)
                    pinSwitch.isChecked = false
                }
            }
            .setNegativeButton("বাতিল") { dialog, _ ->
                dialog.cancel()
                prefs.pinEnabled = false
                val pinSwitch = findViewById<SwitchCompat>(R.id.switch_pin)
                pinSwitch.isChecked = false
            }
            .show()
    }
}
