package com.pakumia.haramblocker.ui

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.pakumia.haramblocker.R
import com.pakumia.haramblocker.data.PrefsManager

class BlocklistActivity : AppCompatActivity() {
    private lateinit var prefs: PrefsManager
    private lateinit var tabLayout: TabLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DomainListAdapter
    private var currentList = "blocklist"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blocklist)

        prefs = PrefsManager.getInstance(this)

        tabLayout = findViewById(R.id.tab_layout)
        recyclerView = findViewById(R.id.recycler_view)
        val fab = findViewById<Button>(R.id.fab_add)

        recyclerView.layoutManager = LinearLayoutManager(this)

        tabLayout.addTab(tabLayout.newTab().setText("কাস্টম ব্লক তালিকা"))
        tabLayout.addTab(tabLayout.newTab().setText("হোয়াইটলিস্ট"))

        updateList()

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentList = if (tab?.position == 0) "blocklist" else "whitelist"
                updateList()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        fab.setOnClickListener {
            showAddDomainDialog()
        }
    }

    private fun updateList() {
        val domains = if (currentList == "blocklist") {
            prefs.getCustomBlocklist().toMutableList()
        } else {
            prefs.getCustomWhitelist().toMutableList()
        }

        adapter = DomainListAdapter(domains) { position, domain ->
            deleteDomain(position, domain)
        }
        recyclerView.adapter = adapter
    }

    private fun showAddDomainDialog() {
        val input = EditText(this)
        input.hint = "ডোমেইন (যেমন: example.com)"

        AlertDialog.Builder(this)
            .setTitle("ডোমেইন যোগ করুন")
            .setView(input)
            .setPositiveButton("যোগ করুন") { _, _ ->
                val domain = input.text.toString().trim()
                    .removePrefix("http://")
                    .removePrefix("https://")
                    .removePrefix("www.")
                    .lowercase()

                if (domain.isNotEmpty() && domain.contains(".")) {
                    val currentDomains = if (currentList == "blocklist") {
                        prefs.getCustomBlocklist().toMutableSet()
                    } else {
                        prefs.getCustomWhitelist().toMutableSet()
                    }

                    currentDomains.add(domain)

                    if (currentList == "blocklist") {
                        prefs.setCustomBlocklist(currentDomains)
                    } else {
                        prefs.setCustomWhitelist(currentDomains)
                    }

                    updateList()
                    Toast.makeText(this, "ডোমেইন যোগ হয়েছে", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "বৈধ ডোমেইন দিন", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun deleteDomain(position: Int, domain: String) {
        AlertDialog.Builder(this)
            .setTitle("মুছুন?")
            .setMessage("$domain মুছতে চান?")
            .setPositiveButton("হ্যাঁ") { _, _ ->
                val currentDomains = if (currentList == "blocklist") {
                    prefs.getCustomBlocklist().toMutableSet()
                } else {
                    prefs.getCustomWhitelist().toMutableSet()
                }

                currentDomains.remove(domain)

                if (currentList == "blocklist") {
                    prefs.setCustomBlocklist(currentDomains)
                } else {
                    prefs.setCustomWhitelist(currentDomains)
                }

                updateList()
                Toast.makeText(this, "ডোমেইন মুছা হয়েছে", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("না", null)
            .show()
    }
}
