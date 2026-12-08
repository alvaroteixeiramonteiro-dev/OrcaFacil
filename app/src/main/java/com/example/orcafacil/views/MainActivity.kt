package com.example.orcafacil.views

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.orcafacil.adapter.OrcamentoAdapter
import com.example.orcafacil.data.OrcamentoMock
import com.example.orcafacil.databinding.ActivityMainBinding
import com.example.orcafacil.model.Orcamento

class MainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }

    private val lista = OrcamentoMock.obterLista()
    private val adapter = OrcamentoAdapter(lista)

    private val launcherOrcamento = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        resultado ->
        val dados = resultado.data
        if (resultado.resultCode == RESULT_OK && dados != null) {
            val orcamento = Orcamento(
                descricao = dados.getStringExtra("descricao") ?: "",
                precoHora = dados.getDoubleExtra("precoHora", 0.0),
                horas = dados.getDoubleExtra("horas", 0.0),
                despesas = dados.getDoubleExtra("despesas", 0.0),
                custoServico = dados.getDoubleExtra("custoServico", 0.0),
                total = dados.getDoubleExtra("total", 0.0)
            )
            lista.add(orcamento)
            adapter.notifyItemInserted(lista.size- 1)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.rvOrcamentos.layoutManager = LinearLayoutManager(this)
        binding.rvOrcamentos.adapter = adapter

        binding.btnCriarOrcamento.setOnClickListener {
            val intent = Intent(this, OrcamentoActivity::class.java)
            launcherOrcamento.launch(intent)
        }
    }
}