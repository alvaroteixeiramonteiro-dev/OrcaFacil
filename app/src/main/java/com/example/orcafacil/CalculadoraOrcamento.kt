package com.example.orcafacil

import com.example.orcafacil.model.ResultadoOrcamento
import kotlin.math.round

/**
 * Calcula o orçamento de um serviço.
 *
 * Cada valor é arredondado a duas casas decimais (cêntimos) e o total é a soma dos valores
 * já arredondados, para que as linhas mostradas no ecrã somem exatamente o total.
 *
 * @param horas horas de trabalho previstas
 * @param precoHora preço de cada hora, em euros
 * @param despesas despesas adicionais, em euros
 * @return o custo do serviço, as despesas e o total
 */
fun calcularOrcamento(horas: Double, precoHora: Double, despesas: Double) : ResultadoOrcamento {
        // Custo do serviço = horas x preço por hora
        val custoServico = arredondar(horas * precoHora)
        // As despesas também são arredondadas aos cêntimos
        val despesasArredondadas = arredondar(despesas)
        // O total soma os valores já arredondados, para bater certo com o que é mostrado
        val total = arredondar(custoServico + despesasArredondadas)

        return ResultadoOrcamento(custoServico, despesasArredondadas, total)
    }

/** Arredonda um valor a duas casas decimais (cêntimos). */
private fun arredondar(valor: Double) : Double {
        // Multiplica por 100, arredonda ao inteiro mais próximo e volta a dividir por 100
        return round(valor * 100.0) / 100.0
    }