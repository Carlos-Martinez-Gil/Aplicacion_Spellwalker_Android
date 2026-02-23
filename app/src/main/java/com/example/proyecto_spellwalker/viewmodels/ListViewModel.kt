package com.example.proyecto_spellwalker.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_spellwalker.models.Character

import com.example.proyecto_spellwalker.models.DatabaseManager
import kotlinx.coroutines.launch

class ListViewModel : ViewModel() {

    private val _itemsLiveData = MutableLiveData<List<Character>>()
    val items: LiveData<List<Character>> = _itemsLiveData

    private var listaDePers: MutableList<Character> = mutableListOf()
    private var ordenAsc = true

    init {
        recuperarDatos()
    }

    private fun recuperarDatos() {
        viewModelScope.launch {
            val personajesDeLaBD = DatabaseManager.fetchCharacters()
            
            if (personajesDeLaBD.size > 0) {
                listaDePers = personajesDeLaBD.toMutableList()
            }
            
            val copiaDeLista = mutableListOf<Character>()
            for (p in listaDePers) {
                copiaDeLista.add(p)
            }
            _itemsLiveData.value = copiaDeLista
        }
    }

    fun toggleFavorite(p: Character) {
        if (p.isFavorite == true) {
            p.isFavorite = false
        } else {
            p.isFavorite = true
        }
        _itemsLiveData.value = _itemsLiveData.value 
    }
    
    fun getFavorites(): List<Character> {
        val listaFavs = mutableListOf<Character>()
        val actual = _itemsLiveData.value
        if (actual != null) {
            for (item in actual) {
                if (item.isFavorite == true) {
                    listaFavs.add(item)
                }
            }
        }
        return listaFavs
    }

    fun filter(query: String) {
        var listaFiltrada = mutableListOf<Character>()
        
        if (query.isEmpty() || query == "") {
            listaFiltrada = listaDePers
        } else {
            for (p in listaDePers) {
                if (p.name.lowercase().contains(query.lowercase())) {
                    listaFiltrada.add(p)
                }
            }
        }
        _itemsLiveData.value = listaFiltrada
    }

    fun sort() {
        val listaAModificar = _itemsLiveData.value
        if (listaAModificar == null) {
            return
        }
        
        var listaOrdenada: List<Character>
        if (ordenAsc == true) {
            listaOrdenada = listaAModificar.sortedBy { it.name }
            ordenAsc = false
        } else {
            listaOrdenada = listaAModificar.sortedByDescending { it.name }
            ordenAsc = true
        }
        
        _itemsLiveData.value = listaOrdenada
    }
}
