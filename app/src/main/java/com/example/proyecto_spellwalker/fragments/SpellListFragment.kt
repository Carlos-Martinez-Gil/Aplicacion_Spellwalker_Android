package com.example.proyecto_spellwalker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_spellwalker.databinding.FragmentSpellListBinding
import com.example.proyecto_spellwalker.models.DatabaseManager
import com.example.proyecto_spellwalker.recycler.SpellAdapter
import kotlinx.coroutines.launch

class SpellListFragment : Fragment() {

    private var _binding: FragmentSpellListBinding? = null
    private val binding get() = _binding!!
    private lateinit var elAdaptador: SpellAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSpellListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prepararLista()
        cargarLosHechizos()
    }

    private fun prepararLista() {
        elAdaptador = SpellAdapter(emptyList()) { idHechizo ->
            val accion = SpellListFragmentDirections.actionSpellListFragmentToSpellDetailFragment(idHechizo)
            findNavController().navigate(accion)
        }
        
        binding.rvSpells.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSpells.adapter = elAdaptador
    }

    private fun cargarLosHechizos() {
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            val h = DatabaseManager.fetchSpells()
            if (h != null) {
                elAdaptador.updateData(h)
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
