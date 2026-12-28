package com.example.orcafacil.data

import com.example.orcafacil.model.Orcamento
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

/**
 * Acesso ao Firestore para guardar, ler, atualizar e remover orçamentos.
 *
 * Os orçamentos de cada utilizador ficam em `utilizadores/{uid}/orcamentos`, por isso cada
 * conta só vê os seus. As regras de segurança, definidas na consola do Firebase, garantem
 * o mesmo do lado do servidor.
 */
object OrcamentoRepository {

    // Ligações à base de dados e ao serviço de autenticação
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // utilizadores/{uid}/orcamentos
    /** Devolve a coleção de orçamentos do utilizador com sessão iniciada, ou null se não houver sessão. */
    private fun colecao(): CollectionReference? {
        // Sem sessão iniciada não há coleção a que aceder
        val uid = auth.currentUser?.uid ?: return null
        return db.collection("utilizadores").document(uid).collection("orcamentos")
    }

    /**
     * Fica a ouvir a lista de orçamentos em tempo real.
     *
     * @param onDados chamada sempre que a lista muda (incluindo na primeira leitura), com os
     * orçamentos do mais recente para o mais antigo
     * @param onErro chamada se não for possível ler os dados
     * @return o registo do listener, que deve ser removido com remove() quando o ecrã deixa de
     * estar visível, ou null se não houver sessão iniciada
     */
    fun ouvir(onDados: (List<Orcamento>) -> Unit, onErro: () -> Unit): ListenerRegistration? {
        return colecao()
            // Ordena pelo momento de criação, do mais recente para o mais antigo
            ?.orderBy("criadoEm", Query.Direction.DESCENDING)
            ?.addSnapshotListener { snapshot, erro ->
                if (erro != null || snapshot == null) {
                    onErro()
                    return@addSnapshotListener
                }
                // Converte cada documento num Orcamento e junta-lhe o id do documento
                val lista = snapshot.documents.mapNotNull { documento ->
                    documento.toObject(Orcamento::class.java)?.copy(id = documento.id)
                }
                onDados(lista)
            }
    }

    /**
     * Cria um orçamento novo (o Firestore gera o identificador).
     *
     * @param onResultado recebe true se o orçamento foi guardado
     */
    fun guardar(orcamento: Orcamento, onResultado: (Boolean) -> Unit) {
        val colecao = colecao()
        if (colecao == null) {
            onResultado(false)
            return
        }
        colecao.add(orcamento).addOnCompleteListener { onResultado(it.isSuccessful) }
    }

    /**
     * Remove o orçamento com o identificador indicado.
     *
     * @param onResultado recebe true se o orçamento foi removido
     */
    fun remover(id: String, onResultado: (Boolean) -> Unit) {
        val colecao = colecao()
        if (colecao == null || id.isEmpty()) {
            onResultado(false)
            return
        }
        colecao.document(id).delete().addOnCompleteListener { onResultado(it.isSuccessful) }
    }

    /**
     * Substitui os dados de um orçamento que já existe, identificado pelo seu id.
     *
     * @param onResultado recebe true se o orçamento foi atualizado
     */
    fun atualizar(orcamento: Orcamento, onResultado: (Boolean) -> Unit) {
        val colecao = colecao()
        if (colecao == null || orcamento.id.isEmpty()) {
            onResultado(false)
            return
        }
        colecao.document(orcamento.id).set(orcamento).addOnCompleteListener { onResultado(it.isSuccessful) }
    }
}