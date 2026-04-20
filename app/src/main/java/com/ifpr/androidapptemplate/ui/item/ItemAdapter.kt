package com.ifpr.androidapptemplate.ui.item

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ifpr.androidapptemplate.databinding.ItemListaBinding
import com.ifpr.androidapptemplate.model.Item

class ItemAdapter(
    private var itens: List<Item>
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    inner class ItemViewHolder(private val binding: ItemListaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Item) {
            binding.textNomeItem.text = item.nome
            binding.textCategoriaItem.text = buildString {
                append(if (item.categoria.isBlank()) "Sem categoria" else item.categoria)
                if (item.endereco.isNotBlank()) {
                    append(" - ")
                    append(item.endereco)
                }
            }
            binding.textQuantidadeItem.text = "Quantidade: ${item.quantidade}"
            binding.textDescricaoItem.text =
                if (item.descricao.isBlank()) "Sem descricao" else item.descricao
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemListaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(itens[position])
    }

    override fun getItemCount(): Int = itens.size

    fun updateData(novosItens: List<Item>) {
        itens = novosItens
        notifyDataSetChanged()
    }
}
