package com.example.proyecto_spellwalker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_spellwalker.databinding.FragmentCampaignListBinding
import com.example.proyecto_spellwalker.models.DatabaseManager
import com.example.proyecto_spellwalker.recycler.CampaignAdapter
import com.example.proyecto_spellwalker.fragments.TabFragmentDirections
import kotlinx.coroutines.launch

class CampaignListFragment : Fragment() {

    private var _binding: FragmentCampaignListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: CampaignAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCampaignListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CampaignAdapter(emptyList()) { campaign ->
            val action = TabFragmentDirections.actionTabFragmentToCampaignDetailFragment(campaignId = campaign.id)
            findNavController().navigate(action)
        }

        binding.rvCampaigns.layoutManager = LinearLayoutManager(context)
        binding.rvCampaigns.adapter = adapter

        loadCampaigns()
    }

    private fun loadCampaigns() {
        lifecycleScope.launch {
            val campaigns = DatabaseManager.fetchUserCampaigns()
            adapter.updateData(campaigns)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
