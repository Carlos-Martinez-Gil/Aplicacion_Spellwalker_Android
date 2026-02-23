package com.example.proyecto_spellwalker.models

data class Spell(
    val id: Int,
    val nombre: String,
    val costeAP: Int,
    val costeMana: Int,
    val tipo: String,
    val velocidad: String,
    val legendario: Boolean,
    val escuela: String
)
