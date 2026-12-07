package com.example.orcafacil

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.orcafacil.databinding.ActivityOrcamentoBinding

data class DadosFormulario(
    val descricao: String,
    val horas: Double,
    val precoHora: Double,
    val despesas: Double
)

class OrcamentoActivity : AppCompatActivity() {
    private val binding by lazy { ActivityOrcamentoBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.btnCalcular.setOnClickListener {
            val dados = validarFormulario()
            if (dados != null) {
                val intent = Intent(this, ResultadoActivity::class.java)
                intent.putExtra("descricao", dados.descricao)
                intent.putExtra("horas", dados.horas)
                intent.putExtra("precoHora", dados.precoHora)
                intent.putExtra("despesas", dados.despesas)
                startActivity(intent)
            }
        }
    }
    private fun validarFormulario(): DadosFormulario? {

        val descricao = binding.etDescricao.text.toString().trim()

        if (descricao.isEmpty()) {
            binding.etDescricao.error = getString(R.string.erro_descricao_obrigatoria)
            binding.etDescricao.requestFocus()
            return null
        }


        val horas = binding.etHoras.text.toString().trim().replace(',','.')
            .toDoubleOrNull()

        if (horas == null || !horas.isFinite() || horas <= 0){
            binding.etHoras.error = getString(R.string.erro_horas_invalidas)
            binding.etHoras.requestFocus()
            return null
        }

        val precoHora = binding.etPrecoHora.text.toString().trim().replace(',',
            '.').toDoubleOrNull()

        if (precoHora == null || !precoHora.isFinite() || precoHora <= 0) {
            binding.etPrecoHora.error = getString(R.string.erro_preco_hora_invalido)
            binding.etPrecoHora.requestFocus()
            return null
        }

        val despesas = binding.etDespesas.text.toString().trim().replace(','
            ,'.').toDoubleOrNull()

        if (despesas == null || !despesas.isFinite() || despesas < 0) {
            binding.etDespesas.error = getString(R.string.erro_despesas_invalidas)
            binding.etDespesas.requestFocus()
            return null
        }

        return DadosFormulario(descricao, horas, precoHora, despesas)
    }
}