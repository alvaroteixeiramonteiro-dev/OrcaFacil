package com.example.orcafacil.model

import com.google.firebase.firestore.Exclude

data class Orcamento(
    val descricao: String = "",
    val horas: Double = 0.0,
    val precoHora: Double = 0.0,
    val despesas: Double = 0.0,
    val custoServico: Double = 0.0,
    val total: Double = 0.0,
    val criadoEm: Long = 0L,
    @get:Exclude val id: String = ""
)