package com.example.orcafacil.data

import com.example.orcafacil.model.Orcamento
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

object OrcamentoRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // utilizadores/{uid}/orcamentos
    private fun colecao(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null
        return db.collection("utilizadores").document(uid).collection("orcamentos")
    }

    fun ouvir(onDados: (List<Orcamento>) -> Unit, onErro: () -> Unit): ListenerRegistration? {
        return colecao()
            ?.orderBy("criadoEm", Query.Direction.DESCENDING)
            ?.addSnapshotListener { snapshot, erro ->
                if (erro != null || snapshot == null) {
                    onErro()
                    return@addSnapshotListener
                }
                val lista = snapshot.documents.mapNotNull { documento ->
                    documento.toObject(Orcamento::class.java)?.copy(id = documento.id)
                }
                onDados(lista)
            }
    }

    fun guardar(orcamento: Orcamento, onResultado: (Boolean) -> Unit) {
        val colecao = colecao()
        if (colecao == null) {
            onResultado(false)
            return
        }
        colecao.add(orcamento).addOnCompleteListener { onResultado(it.isSuccessful) }
    }

    fun remover(id: String, onResultado: (Boolean) -> Unit) {
        val colecao = colecao()
        if (colecao == null || id.isEmpty()) {
            onResultado(false)
            return
        }
        colecao.document(id).delete().addOnCompleteListener { onResultado(it.isSuccessful) }
    }

    fun atualizar(orcamento: Orcamento, onResultado: (Boolean) -> Unit) {
        val colecao = colecao()
        if (colecao == null || orcamento.id.isEmpty()) {
            onResultado(false)
            return
        }
        colecao.document(orcamento.id).set(orcamento).addOnCompleteListener { onResultado(it.isSuccessful) }
    }
}