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

/**
 * Ecrã principal. Mostra a lista de orçamentos do utilizador, atualizada em tempo real a
 * partir do Firestore, e permite criar, editar e remover orçamentos e terminar a sessão.
 *
 * Criar ou editar passa por três ecrãs: MainActivity → OrcamentoActivity (formulário) →
 * ResultadoActivity (cálculo). O orçamento guardado volta pela mesma cadeia até aqui.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding criado só quando é usado (lazy)
    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    // Serviço de autenticação do Firebase (indica o utilizador com sessão iniciada)
    private val auth = FirebaseAuth.getInstance()

    // Lista mostrada no ecrã. É esvaziada e voltada a preencher sempre que chegam dados novos.
    private val lista = ArrayList<Orcamento>()
    // Ligação ao listener do Firestore; tem de ser removida quando o ecrã deixa de estar visível
    private var ligacaoFirestore: ListenerRegistration? = null

    // Orçamento que está a ser editado (null quando se está a criar um novo)
    private var orcamentoEmEdicao: Orcamento? = null

    // Recebe o resultado do fluxo do formulário. Com RESULT_OK chegam os valores do orçamento.
    private val launcherOrcamento = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        val dados = resultado.data
        if (resultado.resultCode == RESULT_OK && dados != null) {
            // Reconstrói o orçamento a partir dos valores devolvidos pelo ecrã de resultado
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
            // Se havia um orçamento em edição, atualiza-o (mantendo o id e a data de criação);
            // caso contrário, cria um orçamento novo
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

    // Adaptador da lista: toque curto edita e toque longo remove (com confirmação)
    private val adapter = OrcamentoAdapter(
        lista,
        onEdit = { posicao -> editar(posicao) },
        onDelete = { posicao -> confirmarRemocao(posicao) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Se o ecrã foi recriado (por exemplo, ao rodar o telemóvel) a meio de uma edição,
        // recupera o orçamento em edição, para o guardar por cima em vez de criar um duplicado
        if (savedInstanceState != null) {
            val idEmEdicao = savedInstanceState.getString("idEmEdicao")
            if (idEmEdicao != null) {
                orcamentoEmEdicao = Orcamento(
                    criadoEm = savedInstanceState.getLong("criadoEmEdicao"),
                    id = idEmEdicao
                )
            }
        }

        enableEdgeToEdge()
        setContentView(binding.root)
        // Ajusta o ecrã às barras do sistema (edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Configura a lista: disposição vertical e adaptador
        binding.rvOrcamentos.layoutManager = LinearLayoutManager(this)
        binding.rvOrcamentos.adapter = adapter

        // Criar orçamento novo: descarta qualquer edição pendente e abre o formulário vazio
        binding.btnCriarOrcamento.setOnClickListener {
            orcamentoEmEdicao = null
            val intent = Intent(this, OrcamentoActivity::class.java)
            launcherOrcamento.launch(intent)
        }

        // Mostra o email da conta com sessão iniciada e liga o botão de terminar sessão
        binding.tvUtilizador.text = getString(R.string.sessao_iniciada, auth.currentUser?.email ?: "")
        binding.btnSair.setOnClickListener { confirmarSaida() }
    }

    // Guarda o orçamento em edição (só o id e a data de criação, que é o que o resultado precisa)
    // para não se perder se o ecrã for recriado enquanto o formulário está aberto
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        orcamentoEmEdicao?.let {
            outState.putString("idEmEdicao", it.id)
            outState.putLong("criadoEmEdicao", it.criadoEm)
        }
    }

    // Começa a ouvir o Firestore quando o ecrã fica visível
    override fun onStart() {
        super.onStart()
        ligacaoFirestore = OrcamentoRepository.ouvir(
            onDados = { novos ->
                // Se a lista cresceu (orçamento novo), volta ao topo para o mostrar
                val cresceu = novos.size > lista.size
                lista.clear()
                lista.addAll(novos)
                // Avisa o adaptador de que os dados mudaram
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

    // Deixa de ouvir o Firestore quando o ecrã deixa de estar visível (poupa dados e bateria)
    override fun onStop() {
        super.onStop()
        pararListener()
    }

    /** Remove o listener do Firestore, se existir. */
    private fun pararListener() {
        ligacaoFirestore?.remove()
        ligacaoFirestore = null
    }

    /**
     * Pede confirmação antes de remover o orçamento da posição indicada.
     * A lista atualiza-se sozinha depois, através do listener.
     */
    private fun confirmarRemocao(posicao: Int) {
        // Ignora posições inválidas (por exemplo, se o item já foi removido entretanto)
        if (posicao == RecyclerView.NO_POSITION || posicao >= lista.size) return
        // Guarda já o orçamento, porque a lista pode mudar enquanto o diálogo está aberto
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

    /** Pede confirmação e termina a sessão, voltando ao ecrã de início de sessão. */
    private fun confirmarSaida() {
        AlertDialog.Builder(this)
            .setTitle(R.string.sair_titulo)
            .setMessage(R.string.sair_mensagem)
            .setPositiveButton(R.string.sair_confirmar) { _, _ ->
                pararListener() // evita um erro de permissões depois do signOut
                auth.signOut()
                // Abre o início de sessão e limpa o histórico, para o gesto de voltar não regressar à lista
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    /** Mostra a mensagem «Sem orçamentos» só quando a lista está vazia. */
    private fun atualizarEstadoVazio() {
        binding.tvVazio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
    }

    /** Abre o formulário preenchido com os dados do orçamento da posição indicada. */
    private fun editar(posicao: Int) {
        if (posicao == RecyclerView.NO_POSITION || posicao >= lista.size) return
        val orcamento = lista[posicao]
        // Memoriza o orçamento para o atualizar (e não duplicar) quando o resultado voltar
        orcamentoEmEdicao = orcamento
        val intent = Intent(this, OrcamentoActivity::class.java)
        intent.putExtra("descricao", orcamento.descricao)
        intent.putExtra("horas", orcamento.horas)
        intent.putExtra("precoHora", orcamento.precoHora)
        intent.putExtra("despesas", orcamento.despesas)
        launcherOrcamento.launch(intent)
    }
}