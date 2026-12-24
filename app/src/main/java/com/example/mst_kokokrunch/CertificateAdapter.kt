package com.example.mst_kokokrunch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CertificateAdapter(
    private val items: List<CertificateItem>,
    private val onDetailClick: (CertificateItem) -> Unit
) : RecyclerView.Adapter<CertificateAdapter.CertViewHolder>() {

    class CertViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCertificate: ImageView = view.findViewById(R.id.imgCertificate)
        val tvCertTitle: TextView = view.findViewById(R.id.tvCertTitle)
        val btnCertDetail: TextView = view.findViewById(R.id.btnCertDetail)
        val tvCertTime: TextView = view.findViewById(R.id.tvCertTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CertViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_certificate, parent, false)
        return CertViewHolder(view)
    }

    override fun onBindViewHolder(holder: CertViewHolder, position: Int) {
        val item = items[position]
        holder.imgCertificate.setImageResource(item.imageRes)
        holder.tvCertTitle.text = item.title
        holder.tvCertTime.text = item.timeAgo
        holder.btnCertDetail.setOnClickListener {
            onDetailClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}