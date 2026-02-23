package com.example.proyecto_spellwalker.fragments

import androidx.navigation.fragment.findNavController
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_spellwalker.recycler.CharacterAdapter
import com.example.proyecto_spellwalker.databinding.FragmentListBinding
import com.example.proyecto_spellwalker.viewmodels.ListViewModel
import com.example.proyecto_spellwalker.fragments.TabFragmentDirections

class ListFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ListViewModel by activityViewModels()
    private lateinit var adapter: CharacterAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvList.layoutManager = LinearLayoutManager(context)
        
        adapter = CharacterAdapter(
            listaDeItems = emptyList(), 
            clickEnPersonaje = { character ->
                val action = TabFragmentDirections.actionTabFragmentToCharacterDetailFragment(characterId = character.id)
                findNavController().navigate(action)
            },
            clickEnFavorito = { character ->
                viewModel.toggleFavorite(character)
            },
            favoritosHabilitados = true
        )
        
        binding.rvList.adapter = adapter

        viewModel.items.observe(viewLifecycleOwner) { items ->
            adapter.updateList(items)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


