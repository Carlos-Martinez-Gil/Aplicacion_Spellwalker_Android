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
import com.example.proyecto_spellwalker.databinding.FragmentCampaignDetailBinding
import com.example.proyecto_spellwalker.models.DatabaseManager
import com.example.proyecto_spellwalker.recycler.CharacterAdapter
import kotlinx.coroutines.launch

class CampaignDetailFragment : Fragment() {

    private var _binding: FragmentCampaignDetailBinding? = null
    private val binding get() = _binding!!
    private val args: CampaignDetailFragmentArgs by navArgs()
    private lateinit var characterAdapter: CharacterAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCampaignDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        characterAdapter = CharacterAdapter(
            listaDeItems = emptyList(),
            clickEnPersonaje = { character ->
                val action = CampaignDetailFragmentDirections.actionCampaignDetailFragmentToCharacterDetailFragment(characterId = character.id)
                findNavController().navigate(action)
            },
            clickEnFavorito = null,
            favoritosHabilitados = false
        )

        binding.rvCampaignCharacters.layoutManager = LinearLayoutManager(context)
        binding.rvCampaignCharacters.adapter = characterAdapter

        loadCampaignData()
    }

    private fun loadCampaignData() {
        lifecycleScope.launch {
            val campaignId = args.campaignId
            val campaign = DatabaseManager.fetchCampaignById(campaignId)
            
            if (campaign != null) {
                binding.tvCampaignDetailName.text = campaign.name
                binding.tvCampaignDetailDesc.text = campaign.description
                
                val characters = DatabaseManager.fetchUserCharactersByCampaign(campaignId)
                characterAdapter.updateList(characters)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
