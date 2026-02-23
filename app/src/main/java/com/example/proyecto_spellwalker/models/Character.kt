package com.example.proyecto_spellwalker.models

import com.example.proyecto_spellwalker.R
data class Character(
    val id: Int,
    val name: String,
    val campaign: String,
    val school: String,
    var isFavorite: Boolean = false,
    val imageResId: Int = com.example.proyecto_spellwalker.R.drawable.spellwalker_logo
)


