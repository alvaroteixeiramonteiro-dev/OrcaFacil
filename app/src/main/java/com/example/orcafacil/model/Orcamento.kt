package com.example.orcafacil.model

import com.google.firebase.firestore.Exclude

/**
 * Um orçamento guardado.
 *
 * Todos os campos têm valor por omissão: o Firestore precisa de um construtor sem argumentos
 * para converter um documento num objeto.
 */
data class Orcamento(
    val descricao: String = "",
    val horas: Double = 0.0,
    val precoHora: Double = 0.0,
    val despesas: Double = 0.0,
    val custoServico: Double = 0.0,
    val total: Double = 0.0,
    // Momento da criação, em milissegundos; serve para ordenar a lista (mais recente primeiro)
    val criadoEm: Long = 0L,
    // Identificador do documento no Firestore. Não é gravado (@get:Exclude): é preenchido ao ler,
    // a partir do id do documento.
    @get:Exclude val id: String = ""
)