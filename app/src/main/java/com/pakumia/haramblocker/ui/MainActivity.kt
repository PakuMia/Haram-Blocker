package com.pakumia.haramblocker.ui

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import com.pakumia.haramblocker.R
import com.pakumia.haramblocker.data.PrefsManager
import com.pakumia.haramblocker.service.BlockerVpnService

class MainActivity : AppCompatActivity() {
    private lateinit var prefs: PrefsManager
    private lateinit var vpnSwitch: SwitchCompat
    private lateinit var statusText: TextView
    private lateinit var blockedCount: TextView
    private lateinit var lastDomain: TextView
    private lateinit var adultSwitch: SwitchCompat
    private lateinit var gamblingSwitch: SwitchCompat
    private lateinit var datingSwitch: SwitchCompat
    private lateinit var alcoholSwitch: SwitchCompat
    private lateinit var violenceSwitch: SwitchCompat

    private val blockBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BlockerVpnService.BROADCAST_BLOCKED) {
                val domain = intent.getStringExtra(BlockerVpnService.EXTRA_DOMAIN) ?: ""
                val count = intent.getIntExtra(BlockerVpnService.EXTRA_COUNT, 0)
                blockedCount.text = "ব্লক করা সাইট: $count"
                lastDomain.text = "সর্বশেষ ব্লক: $domain"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = PrefsManager.getInstance(this)

        vpnSwitch = findViewById(R.id.vpn_switch)
        statusText = findViewById(R.id.status_text)
        blockedCount = findViewById(R.id.blocked_count)
        lastDomain = findViewById(R.id.last_domain)
        adultSwitch = findViewById(R.id.switch_adult)
        gamblingSwitch = findViewById(R.id.switch_gambling)
        datingSwitch = findViewById(R.id.switch_dating)
        alcoholSwitch = findViewById(R.id.switch_alcohol)
        violenceSwitch = findViewById(R.id.switch_violence)

        vpnSwitch.isChecked = prefs.vpnEnabled
        vpnSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val intent = VpnService.prepare(this)
                if (intent != null) {
                    startActivityForResult(intent, 0)
                } else {
                    startVpn()
                }
            } else {
                if (prefs.pinEnabled) {
                    showPinDialog()
                } else {
                    stopVpn()
                }
            }
        }

        adultSwitch.isChecked = prefs.blockAdult
        adultSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.blockAdult = isChecked
            if (prefs.vpnEnabled) restartVpn()
        }

        gamblingSwitch.isChecked = prefs.blockGambling
        gamblingSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.blockGambling = isChecked
            if (prefs.vpnEnabled) restartVpn()
        }

        datingSwitch.isChecked = prefs.blockDating
        datingSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.blockDating = isChecked
            if (prefs.vpnEnabled) restartVpn()
        }

        alcoholSwitch.isChecked = prefs.blockAlcohol
        alcoholSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.blockAlcohol = isChecked
            if (prefs.vpnEnabled) restartVpn()
        }

        violenceSwitch.isChecked = prefs.blockViolence
        violenceSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.blockViolence = isChecked
            if (prefs.vpnEnabled) restartVpn()
        }

        val customListBtn = findViewById<Button>(R.id.btn_custom_list)
        customListBtn.setOnClickListener {
            startActivity(Intent(this, BlocklistActivity::class.java))
        }

        val settingsBtn = findViewById<Button>(R.id.btn_settings)
        settingsBtn.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        updateStatus()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
        val filter = IntentFilter(BlockerVpnService.BROADCAST_BLOCKED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(blockBroadcastReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(blockBroadcastReceiver, filter)
        }
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(blockBroadcastReceiver)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            startVpn()
        } else {
            vpnSwitch.isChecked = false
        }
    }

    private fun startVpn() {
        val intent = Intent(this, BlockerVpnService::class.java)
        intent.action = BlockerVpnService.ACTION_START
        startService(intent)
    }

    private fun stopVpn() {
        val intent = Intent(this, BlockerVpnService::class.java)
        intent.action = BlockerVpnService.ACTION_STOP
        startService(intent)
    }

    private fun restartVpn() {
        stopVpn()
        Thread.sleep(500)
        startVpn()
    }

    private fun showPinDialog() {
        val input = android.widget.EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        input.hint = "PIN দিন"

        AlertDialog.Builder(this)
            .setTitle("PIN নিশ্চিত করুন")
            .setView(input)
            .setPositiveButton("যাচাই করুন") { _, _ ->
                val pin = input.text.toString()
                if (pin.hashCode().toString() == prefs.pinHash) {
                    stopVpn()
                } else {
                    vpnSwitch.isChecked = true
                }
            }
            .setNegativeButton("বাতিল") { dialog, _ ->
                dialog.cancel()
                vpnSwitch.isChecked = true
            }
            .show()
    }

    private fun updateStatus() {
        vpnSwitch.isChecked = prefs.vpnEnabled
        if (prefs.vpnEnabled) {
            statusText.text = "সক্রিয়"
        } else {
            statusText.text = "নিষ্ক্রিয়"
        }
        blockedCount.text = "ব্লক করা সাইট: ${prefs.blockedCount}"
        lastDomain.text = "সর্বশেষ ব্লক: ${prefs.lastBlockedDomain}"
    }
}
