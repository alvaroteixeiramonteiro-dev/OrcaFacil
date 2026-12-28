package com.example.orcafacil.views

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.orcafacil.R
import com.example.orcafacil.databinding.ActivityOrcamentoBinding
import com.example.orcafacil.model.DadosFormulario

/**
 * Formulário de orçamento (descrição, horas, preço por hora e despesas).
 * Serve para criar um orçamento novo e para editar um que já existe: no segundo caso o
 * ecrã abre preenchido com os valores recebidos.
 */
class OrcamentoActivity : AppCompatActivity() {
    // ViewBinding criado só quando é usado (lazy)
    private val binding by lazy { ActivityOrcamentoBinding.inflate(layoutInflater) }

    // Recebe o resultado do ecrã de resultado: se o utilizador guardou, reencaminha os dados
    // para o ecrã anterior (a lista) e fecha o formulário
    private val launcherResultado = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        resultado ->
        if (resultado.resultCode == RESULT_OK) {
            setResult(RESULT_OK, resultado.data)
            finish()
        }
    }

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

        // Calcular: valida o formulário e, se estiver tudo certo, abre o ecrã de resultado
        binding.btnCalcular.setOnClickListener {
            val dados = validarFormulario()
            if (dados != null) {
                val intent = Intent(this, ResultadoActivity::class.java)
                intent.putExtra("descricao", dados.descricao)
                intent.putExtra("horas", dados.horas)
                intent.putExtra("precoHora", dados.precoHora)
                intent.putExtra("despesas", dados.despesas)
                launcherResultado.launch(intent)
            }
        }

        // Modo edição: o formulário abre preenchido (só na primeira criação do ecrã)
        if (savedInstanceState == null && intent.hasExtra("descricao")) {
            binding.etDescricao.setText(intent.getStringExtra("descricao"))
            binding.etHoras.setText(formatar(intent.getDoubleExtra("horas", 0.0)))
            binding.etPrecoHora.setText(formatar(intent.getDoubleExtra("precoHora", 0.0)))
            binding.etDespesas.setText(formatar(intent.getDoubleExtra("despesas", 0.0)))
        }
    }
    /**
     * Valida os campos do formulário.
     *
     * @return os dados validados, ou null se algum campo for inválido (nesse caso o erro fica
     * visível e o foco vai para esse campo)
     */
    private fun validarFormulario(): DadosFormulario? {
        // Limpa os erros da validação anterior (nos TextInputLayout não desaparecem sozinhos)
        binding.tilDescricao.error = null
        binding.tilHoras.error = null
        binding.tilPrecoHora.error = null
        binding.tilDespesas.error = null

        // A descrição é obrigatória
        val descricao = binding.etDescricao.text.toString().trim()

        if (descricao.isEmpty()) {
            binding.tilDescricao.error = getString(R.string.erro_descricao_obrigatoria)
            binding.etDescricao.requestFocus()
            return null
        }

        // Horas: número maior que zero. A vírgula é aceite como separador decimal (trocada por ponto)
        val horas = binding.etHoras.text.toString().trim().replace(',','.')
            .toDoubleOrNull()

        if (horas == null || !horas.isFinite() || horas <= 0){
            binding.tilHoras.error = getString(R.string.erro_horas_invalidas)
            binding.etHoras.requestFocus()
            return null
        }

        // Preço por hora: número maior que zero
        val precoHora = binding.etPrecoHora.text.toString().trim().replace(',',
            '.').toDoubleOrNull()

        if (precoHora == null || !precoHora.isFinite() || precoHora <= 0) {
            binding.tilPrecoHora.error = getString(R.string.erro_preco_hora_invalido)
            binding.etPrecoHora.requestFocus()
            return null
        }

        // Despesas: podem ser zero, mas não negativas
        val despesas = binding.etDespesas.text.toString().trim().replace(','
            ,'.').toDoubleOrNull()

        if (despesas == null || !despesas.isFinite() || despesas < 0) {
            binding.tilDespesas.error = getString(R.string.erro_despesas_invalidas)
            binding.etDespesas.requestFocus()
            return null
        }

        return DadosFormulario(descricao, horas, precoHora, despesas)
    }

    private fun formatar(valor: Double): String {
        return valor.toString().removeSuffix(".0")
    }
}