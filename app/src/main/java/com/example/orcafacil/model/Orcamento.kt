package com.example.orcafacil.model

data class Orcamento(
    val descricao: String = "",
    val horas: Double = 0.0,
    val precoHora: Double = 0.0,
    val despesas: Double = 0.0,
    val custoServico: Double = 0.0,
    val total: Double = 0.0
)