package com.example.proyecto_spellwalker.viewpager

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.proyecto_spellwalker.fragments.CampaignListFragment
import com.example.proyecto_spellwalker.fragments.FavFragment
import com.example.proyecto_spellwalker.fragments.ListFragment

class ViewPagerAdapter(f: Fragment) : FragmentStateAdapter(f) {

    override fun getItemCount(): Int {
        val numeroDeTabs = 3
        return numeroDeTabs
    }

    override fun createFragment(p: Int): Fragment {
        if (p == 0) {
            val f1 = ListFragment()
            return f1
        } else if (p == 1) {
            val f2 = FavFragment()
            return f2
        } else if (p == 2) {
            val f3 = CampaignListFragment()
            return f3
        } else {
            val fDefecto = ListFragment()
            return fDefecto
        }
    }
}
