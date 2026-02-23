package com.example.proyecto_spellwalker.recycler

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_spellwalker.R
import com.example.proyecto_spellwalker.models.Spell

class SpellAdapter(
    private var listaSpells: List<Spell>,
    private val clickEnHechizo: (Int) -> Unit
) : RecyclerView.Adapter<SpellAdapter.HechizoViewHolder>() {

    class HechizoViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val nombreTxt: TextView = v.findViewById(R.id.tvSpellName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HechizoViewHolder {
        val inflador = LayoutInflater.from(parent.context)
        val vista = inflador.inflate(R.layout.item_spell, parent, false)
        return HechizoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: HechizoViewHolder, position: Int) {
        val hechizoActual = listaSpells.get(position)
        holder.nombreTxt.text = hechizoActual.nombre
        
        holder.itemView.setOnClickListener {
            clickEnHechizo(hechizoActual.id)
        }
    }

    override fun getItemCount(): Int {
        return listaSpells.size
    }

    fun updateData(nuevaLista: List<Spell>) {
        this.listaSpells = nuevaLista
        this.notifyDataSetChanged()
    }
}
