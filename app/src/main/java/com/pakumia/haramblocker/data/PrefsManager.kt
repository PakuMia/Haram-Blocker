package com.pakumia.haramblocker.data

import android.content.Context
import android.content.SharedPreferences

class PrefsManager private constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "haram_blocker_prefs",
        Context.MODE_PRIVATE
    )

    var vpnEnabled: Boolean
        get() = prefs.getBoolean("vpn_enabled", false)
        set(value) = prefs.edit().putBoolean("vpn_enabled", value).apply()

    var blockAdult: Boolean
        get() = prefs.getBoolean("block_adult", true)
        set(value) = prefs.edit().putBoolean("block_adult", value).apply()

    var blockGambling: Boolean
        get() = prefs.getBoolean("block_gambling", true)
        set(value) = prefs.edit().putBoolean("block_gambling", value).apply()

    var blockDating: Boolean
        get() = prefs.getBoolean("block_dating", true)
        set(value) = prefs.edit().putBoolean("block_dating", value).apply()

    var blockAlcohol: Boolean
        get() = prefs.getBoolean("block_alcohol", true)
        set(value) = prefs.edit().putBoolean("block_alcohol", value).apply()

    var blockViolence: Boolean
        get() = prefs.getBoolean("block_violence", true)
        set(value) = prefs.edit().putBoolean("block_violence", value).apply()

    var blockedCount: Int
        get() = prefs.getInt("blocked_count", 0)
        set(value) = prefs.edit().putInt("blocked_count", value).apply()

    var lastBlockedDomain: String
        get() = prefs.getString("last_blocked_domain", "") ?: ""
        set(value) = prefs.edit().putString("last_blocked_domain", value).apply()

    var pinEnabled: Boolean
        get() = prefs.getBoolean("pin_enabled", false)
        set(value) = prefs.edit().putBoolean("pin_enabled", value).apply()

    var pinHash: String?
        get() = prefs.getString("pin_hash", null)
        set(value) = if (value != null) prefs.edit().putString("pin_hash", value).apply()
            else prefs.edit().remove("pin_hash").apply()

    var autoStart: Boolean
        get() = prefs.getBoolean("auto_start", false)
        set(value) = prefs.edit().putBoolean("auto_start", value).apply()

    fun getCustomBlocklist(): Set<String> =
        prefs.getStringSet("custom_blocklist", mutableSetOf()) ?: mutableSetOf()

    fun setCustomBlocklist(domains: Set<String>) {
        prefs.edit().putStringSet("custom_blocklist", domains).apply()
    }

    fun getCustomWhitelist(): Set<String> =
        prefs.getStringSet("custom_whitelist", mutableSetOf()) ?: mutableSetOf()

    fun setCustomWhitelist(domains: Set<String>) {
        prefs.edit().putStringSet("custom_whitelist", domains).apply()
    }

    companion object {
        @Volatile
        private var instance: PrefsManager? = null

        fun getInstance(context: Context): PrefsManager {
            return instance ?: synchronized(this) {
                instance ?: PrefsManager(context).also { instance = it }
            }
        }
    }
}
