package com.example.voleiscore.ui.equipe

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.voleiscore.data.model.Equipe
import com.example.voleiscore.databinding.ItemEquipeBinding

/**
 * Adapter para a lista de equipes usando ListAdapter com DiffUtil
 * Fornece callbacks para edição e exclusão de equipes
 */
class EquipeAdapter(
    private val onEquipeClick: (Equipe) -> Unit,
    private val onEditClick: (Equipe) -> Unit,
    private val onDeleteClick: (Equipe) -> Unit
) : ListAdapter<Equipe, EquipeAdapter.EquipeViewHolder>(EquipeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EquipeViewHolder {
        val binding = ItemEquipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EquipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EquipeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EquipeViewHolder(
        private val binding: ItemEquipeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(equipe: Equipe) {
            binding.apply {
                // Define o nome da equipe
                tvNomeEquipe.text = equipe.nome
                
                // Define a lista de jogadores
                if (equipe.jogadores.isNotEmpty()) {
                    tvJogadores.text = equipe.jogadores.joinToString(", ")
                } else {
                    tvJogadores.text = "Nenhum jogador cadastrado"
                }
                
                // Configura os cliques
                root.setOnClickListener { onEquipeClick(equipe) }
                btnEditar.setOnClickListener { onEditClick(equipe) }
                btnExcluir.setOnClickListener { onDeleteClick(equipe) }
            }
        }
    }

    /**
     * DiffCallback para otimizar atualizações da lista
     */
    private class EquipeDiffCallback : DiffUtil.ItemCallback<Equipe>() {
        override fun areItemsTheSame(oldItem: Equipe, newItem: Equipe): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Equipe, newItem: Equipe): Boolean {
            return oldItem == newItem
        }
    }
}
