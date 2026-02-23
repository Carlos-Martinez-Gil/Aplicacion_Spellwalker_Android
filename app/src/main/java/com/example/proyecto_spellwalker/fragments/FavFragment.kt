package com.example.proyecto_spellwalker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_spellwalker.recycler.CharacterAdapter
import com.example.proyecto_spellwalker.databinding.FragmentFavBinding
import com.example.proyecto_spellwalker.viewmodels.ListViewModel
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.ViewModelProvider

class FavFragment : Fragment() {

    private var _binding: FragmentFavBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: ListViewModel
    private lateinit var miAdapter: CharacterAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        vm = ViewModelProvider(requireActivity()).get(ListViewModel::class.java)

        binding.rvFav.layoutManager = LinearLayoutManager(context)

        miAdapter = CharacterAdapter(
            listaDeItems = emptyList(), 
            clickEnPersonaje = { perso ->
                try {
                    val idDelP = perso.id
                    val direccion = TabFragmentDirections.actionTabFragmentToCharacterDetailFragment(characterId = idDelP)
                    findNavController().navigate(direccion)
                } catch (e: Exception) { }
            },
            clickEnFavorito = { perso ->
                vm.toggleFavorite(perso)
            },
            favoritosHabilitados = true
        )
        binding.rvFav.adapter = miAdapter

        vm.items.observe(viewLifecycleOwner) { _ ->
            val losFavoritos = vm.getFavorites()
            miAdapter.updateList(losFavoritos)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
