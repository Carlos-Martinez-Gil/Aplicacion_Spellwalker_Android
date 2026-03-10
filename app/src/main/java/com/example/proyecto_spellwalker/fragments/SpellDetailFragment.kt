package com.example.proyecto_spellwalker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.example.proyecto_spellwalker.R
import com.example.proyecto_spellwalker.databinding.FragmentSpellDetailBinding
import com.example.proyecto_spellwalker.models.DatabaseManager
import kotlinx.coroutines.launch

class SpellDetailFragment : Fragment() {

    private var _binding: FragmentSpellDetailBinding? = null
    private val binding get() = _binding!!
    private val misArgs: SpellDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSpellDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cargarDatos()
    }

    private fun cargarDatos() {
        lifecycleScope.launch {
            val id = misArgs.spellId
            val s = DatabaseManager.fetchSpellById(id)
            
            if (s != null) {
                binding.tvSpellName.text = s.nombre
                
                val texto1 = getString(R.string.spell_cost_ap) + " " + s.costeAP
                binding.tvCosteAP.text = texto1
                
                val texto2 = getString(R.string.spell_cost_mana) + " " + s.costeMana
                binding.tvCosteMana.text = texto2
                
                val texto3 = getString(R.string.spell_type) + " " + s.tipo
                binding.tvTipo.text = texto3
                
                val texto4 = getString(R.string.spell_speed) + " " + s.velocidad
                binding.tvVelocidad.text = texto4
                
                var esL = "No"
                if (s.legendario == true) {
                    esL = "Sí"
                }
                val texto5 = getString(R.string.spell_legendary) + " " + esL
                binding.tvLegendario.text = texto5
                
                val texto6 = getString(R.string.spell_school) + " " + s.escuela
                binding.tvEscuela.text = texto6

                val personajes = DatabaseManager.fetchUserCharactersBySpell(id)
                if (personajes.isNotEmpty()) {
                    val nombres = personajes.joinToString("\n") { it.name }
                    binding.tvCharactersList.text = nombres
                } else {
                    binding.tvCharactersList.text = getString(R.string.spell_learned_none)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
