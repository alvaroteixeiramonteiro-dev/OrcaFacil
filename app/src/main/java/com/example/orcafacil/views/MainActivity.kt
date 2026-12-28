package com.example.orcafacil.views

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.orcafacil.R
import com.example.orcafacil.adapter.OrcamentoAdapter
import com.example.orcafacil.data.OrcamentoRepository
import com.example.orcafacil.databinding.ActivityMainBinding
import com.example.orcafacil.model.Orcamento
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

class MainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private val auth = FirebaseAuth.getInstance()

    private val lista = ArrayList<Orcamento>()
    private var ligacaoFirestore: ListenerRegistration? = null

    private var orcamentoEmEdicao: Orcamento? = null

    private val launcherOrcamento = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        val dados = resultado.data
        if (resultado.resultCode == RESULT_OK && dados != null) {
            val orcamento = Orcamento(
                descricao = dados.getStringExtra("descricao") ?: "",
                precoHora = dados.getDoubleExtra("precoHora", 0.0),
                horas = dados.getDoubleExtra("horas", 0.0),
                despesas = dados.getDoubleExtra("despesas", 0.0),
                custoServico = dados.getDoubleExtra("custoServico", 0.0),
                total = dados.getDoubleExtra("total", 0.0),
                criadoEm = System.currentTimeMillis()
            )
            // A lista atualiza-se sozinha, através do listener
            val original = orcamentoEmEdicao
            orcamentoEmEdicao = null
            if (original != null) {
                val atualizado = orcamento.copy(id = original.id, criadoEm = original.criadoEm)
                OrcamentoRepository.atualizar(atualizado) { sucesso ->
                    if (!sucesso) {
                        Toast.makeText(this, R.string.erro_guardar, Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                OrcamentoRepository.guardar(orcamento) { sucesso ->
                    if (!sucesso) {
                        Toast.makeText(this, R.string.erro_guardar, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private val adapter = OrcamentoAdapter(
        lista,
        onEdit = { posicao -> editar(posicao) },
        onDelete = { posicao -> confirmarRemocao(posicao) }
    )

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
            orcamentoEmEdicao = null
            val intent = Intent(this, OrcamentoActivity::class.java)
            launcherOrcamento.launch(intent)
        }

        binding.tvUtilizador.text = getString(R.string.sessao_iniciada, auth.currentUser?.email ?: "")
        binding.btnSair.setOnClickListener { confirmarSaida() }
    }

    override fun onStart() {
        super.onStart()
        ligacaoFirestore = OrcamentoRepository.ouvir(
            onDados = { novos ->
                val cresceu = novos.size > lista.size
                lista.clear()
                lista.addAll(novos)
                adapter.notifyDataSetChanged()
                atualizarEstadoVazio()
                if (cresceu) {
                    binding.rvOrcamentos.scrollToPosition(0)
                }
            },
            onErro = {
                Toast.makeText(this, R.string.erro_carregar, Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onStop() {
        super.onStop()
        pararListener()
    }

    private fun pararListener() {
        ligacaoFirestore?.remove()
        ligacaoFirestore = null
    }

    private fun confirmarRemocao(posicao: Int) {
        if (posicao == RecyclerView.NO_POSITION || posicao >= lista.size) return
        val orcamento = lista[posicao]
        AlertDialog.Builder(this)
            .setTitle(R.string.remover_titulo)
            .setMessage(R.string.remover_mensagem)
            .setPositiveButton(R.string.remover) { _, _ ->
                OrcamentoRepository.remover(orcamento.id) { sucesso ->
                    if (!sucesso) {
                        Toast.makeText(this, R.string.erro_remover, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun confirmarSaida() {
        AlertDialog.Builder(this)
            .setTitle(R.string.sair_titulo)
            .setMessage(R.string.sair_mensagem)
            .setPositiveButton(R.string.sair_confirmar) { _, _ ->
                pararListener() // evita um erro de permissões depois do signOut
                auth.signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun atualizarEstadoVazio() {
        binding.tvVazio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun editar(posicao: Int) {
        if (posicao == RecyclerView.NO_POSITION || posicao >= lista.size) return
        val orcamento = lista[posicao]
        orcamentoEmEdicao = orcamento
        val intent = Intent(this, OrcamentoActivity::class.java)
        intent.putExtra("descricao", orcamento.descricao)
        intent.putExtra("horas", orcamento.horas)
        intent.putExtra("precoHora", orcamento.precoHora)
        intent.putExtra("despesas", orcamento.despesas)
        launcherOrcamento.launch(intent)
    }
}