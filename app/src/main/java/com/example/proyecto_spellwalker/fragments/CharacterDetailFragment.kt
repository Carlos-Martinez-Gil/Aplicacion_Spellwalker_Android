package com.example.proyecto_spellwalker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_spellwalker.R
import com.example.proyecto_spellwalker.databinding.FragmentCharacterDetailBinding
import com.example.proyecto_spellwalker.models.DatabaseManager
import com.example.proyecto_spellwalker.recycler.SpellAdapter
import kotlinx.coroutines.launch

class CharacterDetailFragment : Fragment() {

    private var _binding: FragmentCharacterDetailBinding? = null
    private val binding get() = _binding!!
    private val misArgumentos: CharacterDetailFragmentArgs by navArgs()
    private lateinit var miAdaptador: SpellAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCharacterDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        miAdaptador = SpellAdapter(emptyList()) { idHechizo ->
            val accion = CharacterDetailFragmentDirections.actionCharacterDetailFragmentToSpellDetailFragment(idHechizo)
            findNavController().navigate(accion)
        }
        binding.rvCharacterSpells.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCharacterSpells.adapter = miAdaptador

        datosDelPersonaje()
    }

    private fun datosDelPersonaje() {
        lifecycleScope.launch {
            val id = misArgumentos.characterId
            val p = DatabaseManager.fetchCharacterById(id)
            
            if (p != null) {
                binding.tvDetailName.text = p.name
                
                val txtC = "Campaña: " + p.campaign
                binding.tvDetailCampaign.text = txtC
                
                val txtE = "Escuela: " + p.school
                binding.tvDetailSchool.text = txtE

                val hechizos = DatabaseManager.fetchSpellsByCharacterId(id)
                if (hechizos != null) {
                    miAdaptador.updateData(hechizos)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
