package com.example.proyecto_spellwalker.recycler

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_spellwalker.R
import com.example.proyecto_spellwalker.models.Campaign

class CampaignAdapter(
    private var list: List<Campaign>,
    private val onClick: (Campaign) -> Unit
) : RecyclerView.Adapter<CampaignAdapter.CampaignViewHolder>() {

    class CampaignViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvName: TextView = v.findViewById(R.id.tvCampaignName)
        val tvDescription: TextView = v.findViewById(R.id.tvCampaignDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CampaignViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_campaign, parent, false)
        return CampaignViewHolder(view)
    }

    override fun onBindViewHolder(holder: CampaignViewHolder, position: Int) {
        val campaign = list[position]
        holder.tvName.text = campaign.name
        holder.tvDescription.text = campaign.description
        holder.itemView.setOnClickListener { onClick(campaign) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Campaign>) {
        list = newList
        notifyDataSetChanged()
    }
}
