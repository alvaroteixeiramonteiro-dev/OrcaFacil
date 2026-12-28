package com.example.orcafacil.model

/**
 * Valores do formulário de orçamento, já validados.
 * Passam do formulário para o ecrã de resultado, onde são usados no cálculo.
 */
data class DadosFormulario(
    val descricao: String,
    val horas: Double,
    val precoHora: Double,
    val despesas: Double
)