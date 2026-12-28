package com.example.orcafacil.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.orcafacil.R
import com.example.orcafacil.databinding.ItemOrcamentoBinding
import com.example.orcafacil.model.Orcamento

class OrcamentoAdapter(
    private val lista: ArrayList<Orcamento>,
    private val onEdit: (Int) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<OrcamentoAdapter.OrcamentoViewHolder>() {

    class OrcamentoViewHolder(val binding: ItemOrcamentoBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrcamentoViewHolder {
        val binding = ItemOrcamentoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrcamentoViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return lista.size
    }

    override fun onBindViewHolder(holder: OrcamentoViewHolder, position: Int) {
        val orcamento = lista[position]
        holder.binding.tvItemDescricao.text = orcamento.descricao
        holder.binding.tvItemTotal.text = holder.itemView.context.getString(R.string.resultado_total, orcamento.total)
        holder.itemView.setOnClickListener {
            onEdit(holder.bindingAdapterPosition)
        }
        holder.itemView.setOnLongClickListener {
            onDelete(holder.bindingAdapterPosition)
            true
        }
    }

}

