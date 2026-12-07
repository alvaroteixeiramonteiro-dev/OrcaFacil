package com.example.orcafacil.views

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.orcafacil.adapter.OrcamentoAdapter
import com.example.orcafacil.data.OrcamentoMock
import com.example.orcafacil.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }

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
        binding.rvOrcamentos.adapter = OrcamentoAdapter(OrcamentoMock.obterLista())

        binding.btnCriarOrcamento.setOnClickListener {
            val intent = Intent(this, OrcamentoActivity::class.java)
            startActivity(intent)
        }
    }
}