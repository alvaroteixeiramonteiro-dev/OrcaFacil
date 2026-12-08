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

class ResultadoActivity : AppCompatActivity() {

    private val binding by lazy { ActivityResultadoBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val descricao = intent.getStringExtra("descricao") ?: ""
        val horas = intent.getDoubleExtra("horas", 0.0)
        val precoHora = intent.getDoubleExtra("precoHora", 0.0)
        val despesas = intent.getDoubleExtra("despesas", 0.0)

        val resultado = calcularOrcamento(horas, precoHora, despesas)

        binding.tvDescricao.text = getString(R.string.resultado_descricao, descricao)
        binding.tvCustoServico.text = getString(R.string.resultado_custo, resultado.custoServico)
        binding.tvDespesas.text = getString(R.string.resultado_despesas, resultado.despesas)
        binding.tvTotal.text = getString(R.string.resultado_total, resultado.total)

        binding.btnEditar.setOnClickListener { finish() }

        binding.btnGuardar.setOnClickListener {
            val dados = Intent()
            dados.putExtra("descricao", descricao)
            dados.putExtra("horas", horas)
            dados.putExtra("precoHora", precoHora)

            // TODO: despesas, custoServico e total (os valores de "resultado", já arredondados)
            dados.putExtra("despesas", resultado.despesas)
            dados.putExtra("custoServico", resultado.custoServico)
            dados.putExtra("total", resultado.total)
            setResult(RESULT_OK, dados)
            finish()
        }
    }
}