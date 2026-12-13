package com.example.divideai.entity

data class Despesa(
    val id: Long = 0L,
    val valor: Double,
    val compartilhada: Boolean,
    val pessoaNome: String? = null
)
