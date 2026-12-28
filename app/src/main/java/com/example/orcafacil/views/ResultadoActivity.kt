package com.example.orcafacil.views

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.orcafacil.R
import com.example.orcafacil.calcularOrcamento
import com.example.orcafacil.databinding.ActivityResultadoBinding

/**
 * Ecrã de resultado. Calcula e mostra o orçamento (custo do serviço, despesas e total) a partir
 * dos valores do formulário. O utilizador pode voltar atrás para editar ou guardar o orçamento.
 */
class ResultadoActivity : AppCompatActivity() {

    // ViewBinding criado só quando é usado (lazy)
    private val binding by lazy { ActivityResultadoBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        // Ajusta o ecrã às barras do sistema (edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Lê os valores enviados pelo formulário
        val descricao = intent.getStringExtra("descricao") ?: ""
        val horas = intent.getDoubleExtra("horas", 0.0)
        val precoHora = intent.getDoubleExtra("precoHora", 0.0)
        val despesas = intent.getDoubleExtra("despesas", 0.0)

        // Faz o cálculo (custo do serviço, despesas e total, já arredondados)
        val resultado = calcularOrcamento(horas, precoHora, despesas)

        // Mostra os valores no ecrã (os textos têm marcadores que getString preenche)
        binding.tvDescricao.text = getString(R.string.resultado_descricao, descricao)
        binding.tvCustoServico.text = getString(R.string.resultado_custo, resultado.custoServico)
        binding.tvDespesas.text = getString(R.string.resultado_despesas, resultado.despesas)
        binding.tvTotal.text = getString(R.string.resultado_total, resultado.total)

        // Editar: fecha este ecrã e volta ao formulário, que ainda tem os valores
        binding.btnEditar.setOnClickListener { finish() }

        // Guardar: devolve os valores ao ecrã anterior, que os reencaminha até à lista
        binding.btnGuardar.setOnClickListener {
            val dados = Intent()
            dados.putExtra("descricao", descricao)
            dados.putExtra("horas", horas)
            dados.putExtra("precoHora", precoHora)

            // Valores calculados (arredondados)
            dados.putExtra("despesas", resultado.despesas)
            dados.putExtra("custoServico", resultado.custoServico)
            dados.putExtra("total", resultado.total)
            setResult(RESULT_OK, dados)
            finish()
        }
    }
}