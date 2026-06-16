package com.pakumia.haramblocker.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pakumia.haramblocker.R

class DomainListAdapter(
    private val domains: MutableList<String>,
    private val onDelete: (Int, String) -> Unit
) : RecyclerView.Adapter<DomainListAdapter.ViewHolder>() {

    class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        val domainText: TextView = itemView.findViewById(R.id.domain_text)
        val deleteBtn: Button = itemView.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_domain, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val domain = domains[position]
        holder.domainText.text = domain
        holder.deleteBtn.setOnClickListener {
            onDelete(position, domain)
        }
    }

    override fun getItemCount(): Int = domains.size
}
