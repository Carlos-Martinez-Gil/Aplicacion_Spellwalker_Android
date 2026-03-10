package com.example.proyecto_spellwalker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.proyecto_spellwalker.R
import com.example.proyecto_spellwalker.databinding.FragmentTabBinding
import com.example.proyecto_spellwalker.viewpager.ViewPagerAdapter
import com.google.android.material.tabs.TabLayoutMediator

class TabFragment : Fragment() {

    private var _binding: FragmentTabBinding? = null
    private val binding get() = _binding!!
    private lateinit var miVM: com.example.proyecto_spellwalker.viewmodels.ListViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabBinding.inflate(inflater, container, false)
        
        miVM = ViewModelProvider(requireActivity()).get(com.example.proyecto_spellwalker.viewmodels.ListViewModel::class.java)

        val miMenuProv = object : androidx.core.view.MenuProvider {
            override fun onCreateMenu(m: android.view.Menu, mi: android.view.MenuInflater) {
                mi.inflate(R.menu.toolbar_menu, m)
                
                val itemBusqueda = m.findItem(R.id.action_search)
                val vistaBS = itemBusqueda.actionView as? androidx.appcompat.widget.SearchView
                
                if (vistaBS != null) {
                    vistaBS.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
                        override fun onQueryTextSubmit(q: String?): Boolean {
                            return false
                        }
                        override fun onQueryTextChange(t: String?): Boolean {
                            var textoFinal = ""
                            if (t != null) {
                                textoFinal = t
                            }
                            miVM.filter(textoFinal)
                            return true
                        }
                    })
                }
            }

            override fun onMenuItemSelected(itemM: android.view.MenuItem): Boolean {
                val idSel = itemM.itemId
                if (idSel == R.id.action_sort) {
                    miVM.sort()
                    return true
                }
                return false
            }
        }
        
        requireActivity().addMenuProvider(miMenuProv, viewLifecycleOwner, androidx.lifecycle.Lifecycle.State.RESUMED)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val elAdapter = ViewPagerAdapter(this)
        binding.viewPager.adapter = elAdapter

        val mediador = TabLayoutMediator(binding.tabLayout, binding.viewPager) { t, p ->
            if (p == 0) {
                t.text = getString(R.string.tab_list)
            } else if (p == 1) {
                t.text = getString(R.string.tab_favorites)
            } else if (p == 2) {
                t.text = getString(R.string.tab_campaigns)
            } else {
                t.text = ""
            }
        }
        mediador.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
