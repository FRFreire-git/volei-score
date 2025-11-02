package com.example.voleiscore.ui.historico

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.voleiscore.databinding.ItemPartidaHistoricoBinding
import com.example.voleiscore.viewmodel.HistoricoViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adapter para exibir partidas no histórico
 * Suporta tanto partidas finalizadas quanto em andamento
 */
class PartidaHistoricoAdapter(
    private val onVerDetalhesClick: (HistoricoViewModel.PartidaComEquipes) -> Unit,
    private val onContinuarClick: (HistoricoViewModel.PartidaComEquipes) -> Unit,
    private val onExcluirClick: (HistoricoViewModel.PartidaComEquipes) -> Unit
) : ListAdapter<HistoricoViewModel.PartidaComEquipes, PartidaHistoricoAdapter.PartidaViewHolder>(
    PartidaDiffCallback()
) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PartidaViewHolder {
        val binding = ItemPartidaHistoricoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PartidaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PartidaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PartidaViewHolder(
        private val binding: ItemPartidaHistoricoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault())

        fun bind(partidaComEquipes: HistoricoViewModel.PartidaComEquipes) {
            binding.apply {
                val partida = partidaComEquipes.partida
                
                // Nome das equipes
                tvEquipes.text = "${partidaComEquipes.nomeEquipeA} vs ${partidaComEquipes.nomeEquipeB}"
                
                // Resultado
                tvResultado.text = "Sets: ${partida.setsVencidosA} x ${partida.setsVencidosB}"
                
                // Data
                tvData.text = dateFormat.format(partida.data)
                
                // Status da partida
                if (partida.isPartidaFinalizada()) {
                    tvStatus.text = "Finalizada"
                    tvStatus.setTextColor(
                        binding.root.context.getColor(android.R.color.holo_green_dark)
                    )
                    btnContinuar.visibility = View.GONE
                } else {
                    tvStatus.text = "Em andamento"
                    tvStatus.setTextColor(
                        binding.root.context.getColor(android.R.color.holo_orange_dark)
                    )
                    btnContinuar.visibility = View.VISIBLE
                }
                
                // Configura cliques
                btnVerDetalhes.setOnClickListener { 
                    onVerDetalhesClick(partidaComEquipes) 
                }
                
                btnContinuar.setOnClickListener { 
                    onContinuarClick(partidaComEquipes) 
                }
                
                btnExcluir.setOnClickListener { 
                    onExcluirClick(partidaComEquipes) 
                }
                
                root.setOnClickListener { 
                    onVerDetalhesClick(partidaComEquipes) 
                }
            }
        }
    }

    /**
     * DiffCallback para otimizar atualizações da lista
     */
    private class PartidaDiffCallback : DiffUtil.ItemCallback<HistoricoViewModel.PartidaComEquipes>() {
        override fun areItemsTheSame(
            oldItem: HistoricoViewModel.PartidaComEquipes,
            newItem: HistoricoViewModel.PartidaComEquipes
        ): Boolean {
            return oldItem.partida.id == newItem.partida.id
        }

        override fun areContentsTheSame(
            oldItem: HistoricoViewModel.PartidaComEquipes,
            newItem: HistoricoViewModel.PartidaComEquipes
        ): Boolean {
            return oldItem == newItem
        }
    }
}
