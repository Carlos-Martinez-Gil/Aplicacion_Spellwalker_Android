package com.example.proyecto_spellwalker

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.example.proyecto_spellwalker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var miBinding: ActivityMainBinding
    private lateinit var miNavController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        miBinding = ActivityMainBinding.inflate(layoutInflater)
        val vRaiz = miBinding.root
        setContentView(vRaiz)

        setSupportActionBar(miBinding.toolbar)

        val fragmentoHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        miNavController = fragmentoHost.navController

        NavigationUI.setupWithNavController(miBinding.bottomNavigation, miNavController)
        NavigationUI.setupWithNavController(miBinding.navigationView, miNavController)
        NavigationUI.setupActionBarWithNavController(this, miNavController, miBinding.drawerLayout)

        miNavController.addOnDestinationChangedListener { _, destino, _ ->
            val idDest = destino.id
            if (idDest == R.id.loginFragment) {
                miBinding.appBarLayout.visibility = View.GONE
                miBinding.bottomNavigation.visibility = View.GONE
            } else {
                miBinding.appBarLayout.visibility = View.VISIBLE
                miBinding.bottomNavigation.visibility = View.VISIBLE
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val nup = NavigationUI.navigateUp(miNavController, miBinding.drawerLayout)
        if (nup == true) {
            return true
        } else {
            return super.onSupportNavigateUp()
        }
    }
}
