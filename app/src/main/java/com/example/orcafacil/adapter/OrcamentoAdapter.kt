package com.example.orcafacil.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.orcafacil.R
import com.example.orcafacil.databinding.ItemOrcamentoBinding
import com.example.orcafacil.model.Orcamento

/**
 * Adaptador do RecyclerView que mostra a lista de orçamentos.
 *
 * @param lista os orçamentos a mostrar
 * @param onEdit chamada com a posição do item quando este é tocado (editar)
 * @param onDelete chamada com a posição do item quando este é premido longamente (remover)
 */
class OrcamentoAdapter(
    private val lista: ArrayList<Orcamento>,
    private val onEdit: (Int) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<OrcamentoAdapter.OrcamentoViewHolder>() {

    /** Guarda as vistas de um item (ViewBinding), para não as procurar de cada vez. */
    class OrcamentoViewHolder(val binding: ItemOrcamentoBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Cria a vista de um item a partir do layout item_orcamento.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrcamentoViewHolder {
        val binding = ItemOrcamentoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrcamentoViewHolder(binding)
    }

    // Número de itens da lista
    override fun getItemCount(): Int {
        return lista.size
    }

    // Preenche um item com os dados do orçamento que está nessa posição
    override fun onBindViewHolder(holder: OrcamentoViewHolder, position: Int) {
        val orcamento = lista[position]
        holder.binding.tvItemDescricao.text = orcamento.descricao
        holder.binding.tvItemTotal.text = holder.itemView.context.getString(R.string.resultado_total, orcamento.total)
        // Toque curto: editar o orçamento
        holder.itemView.setOnClickListener {
            onEdit(holder.bindingAdapterPosition)
        }
        // Toque longo: remover o orçamento. Devolver true indica que o evento foi tratado.
        holder.itemView.setOnLongClickListener {
            onDelete(holder.bindingAdapterPosition)
            true
        }
    }

}

