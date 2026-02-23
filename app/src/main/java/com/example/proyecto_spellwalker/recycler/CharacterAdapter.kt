package com.example.proyecto_spellwalker.recycler

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_spellwalker.R
import com.example.proyecto_spellwalker.models.Character

class CharacterAdapter(
    private var listaDeItems: List<Character>,
    private val clickEnPersonaje: (Character) -> Unit,
    private val clickEnFavorito: ((Character) -> Unit)? = null,
    private val favoritosHabilitados: Boolean = true
) : RecyclerView.Adapter<CharacterAdapter.MiViewHolder>() {

    class MiViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val textoNombre: TextView = v.findViewById(R.id.tvCharName)
        val textoInfo: TextView = v.findViewById(R.id.tvCharDetails)
        val iconoPersonaje: ImageView = v.findViewById(R.id.ivCharIcon)
        val checkFavorito: android.widget.CheckBox = v.findViewById(R.id.cbFavorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MiViewHolder {
        val inflador = LayoutInflater.from(parent.context)
        val vistaItem = inflador.inflate(R.layout.item_character, parent, false)
        val holder = MiViewHolder(vistaItem)
        return holder
    }

    override fun onBindViewHolder(holder: MiViewHolder, position: Int) {
        val personajeActual = listaDeItems.get(position)

        holder.textoNombre.text = personajeActual.name

        val detalles = personajeActual.campaign + " - " + personajeActual.school
        holder.textoInfo.text = detalles

        val campanaLower = personajeActual.campaign.trim().lowercase()
        val imagenRes = when {
            campanaLower == "chaos wizards rise" -> R.drawable.chaos_wizard_rise
            campanaLower == "test" || campanaLower.isEmpty() -> R.drawable.imagen_sin_campana
            else -> R.drawable.spellwalker_logo
        }
        holder.iconoPersonaje.setImageResource(imagenRes)

        holder.checkFavorito.setOnCheckedChangeListener(null)
        if (personajeActual.isFavorite == true) {
            holder.checkFavorito.isChecked = true
        } else {
            holder.checkFavorito.isChecked = false
        }

        if (favoritosHabilitados == true && clickEnFavorito != null) {
            holder.checkFavorito.visibility = View.VISIBLE
            holder.checkFavorito.setOnClickListener {
                clickEnFavorito.invoke(personajeActual)
            }
        } else {
            holder.checkFavorito.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            clickEnPersonaje(personajeActual)
        }
    }

    override fun getItemCount(): Int {
        val total = listaDeItems.size
        return total
    }
    
    fun updateList(nuevaLista: List<Character>) {
        listaDeItems = nuevaLista
        this.notifyDataSetChanged()
    }
}
