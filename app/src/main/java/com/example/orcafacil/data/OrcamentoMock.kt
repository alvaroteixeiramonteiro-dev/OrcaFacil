package com.example.orcafacil.data

import com.example.orcafacil.model.Orcamento

object OrcamentoMock {
    fun obterLista(): ArrayList<Orcamento> {
        return arrayListOf(
            Orcamento(descricao = "Página web", horas = 4.0, precoHora = 15.0, despesas = 10.0, custoServico = 60.0, total = 70.0),
            Orcamento(descricao = "App telemóvel", horas = 24.0, precoHora = 20.0, despesas = 20.0, custoServico = 480.0, total = 500.0),
            Orcamento(descricao = "Aumento de RAM", horas = 2.0, precoHora = 10.0, despesas = 200.0, custoServico = 20.0, total = 220.0)
        )
    }
}