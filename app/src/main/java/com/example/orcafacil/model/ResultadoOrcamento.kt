package com.example.orcafacil.model

/**
 * Resultado do cálculo de um orçamento, com os valores já arredondados aos cêntimos.
 *
 * @property custoServico horas x preço por hora
 * @property despesas despesas adicionais
 * @property total custo do serviço mais despesas
 */
data class ResultadoOrcamento(
    val custoServico : Double,
    val despesas: Double,
    val total: Double
)