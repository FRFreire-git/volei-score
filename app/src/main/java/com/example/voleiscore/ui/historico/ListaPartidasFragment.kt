package com.example.voleiscore.ui.historico

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.voleiscore.R
import com.example.voleiscore.databinding.FragmentListaPartidasBinding
import com.example.voleiscore.viewmodel.HistoricoViewModel

/**
 * Fragment que exibe uma lista de partidas (finalizadas ou em andamento)
 * Usado dentro do ViewPager no HistoricoFragment
 */
class ListaPartidasFragment : Fragment() {
    
    companion object {
        private const val ARG_TIPO_PARTIDA = "tipo_partida"
        const val TIPO_FINALIZADAS = "finalizadas"
        const val TIPO_EM_ANDAMENTO = "em_andamento"
        
        fun newInstance(tipo: String): ListaPartidasFragment {
            return ListaPartidasFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TIPO_PARTIDA, tipo)
                }
            }
        }
    }
    
    private var _binding: FragmentListaPartidasBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var adapter: PartidaHistoricoAdapter
    private lateinit var viewModel: HistoricoViewModel
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListaPartidasBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Obtém o ViewModel do fragment pai
        viewModel = (parentFragment as HistoricoFragment).getHistoricoViewModel()
        
        setupRecyclerView()
        observeViewModel()
    }
    
    override fun onResume() {
        super.onResume()
        // Força atualização quando o fragment volta a ser visível
        viewModel.atualizarDados()
    }
    
    /**
     * Força uma atualização imediata dos dados
     */
    fun forcarAtualizacao() {
        viewModel.atualizarDados()
    }

    /**
     * Configura o RecyclerView
     */
    private fun setupRecyclerView() {
        adapter = PartidaHistoricoAdapter(
            onVerDetalhesClick = { partidaComEquipes ->
                // Navega para os detalhes da partida
                (parentFragment as HistoricoFragment).verDetalhesPartida(partidaComEquipes.partida.id)
            },
            onContinuarClick = { partidaComEquipes ->
                // Navega para continuar a partida
                (parentFragment as HistoricoFragment).continuarPartida(partidaComEquipes.partida.id)
            },
            onExcluirClick = { partidaComEquipes ->
                confirmarExclusaoPartida(partidaComEquipes)
            }
        )
        
        binding.rvPartidas.apply {
            this.adapter = this@ListaPartidasFragment.adapter
            layoutManager = LinearLayoutManager(context)
        }
    }
    
    /**
     * Observa mudanças no ViewModel
     */
    private fun observeViewModel() {
        val tipoPartida = arguments?.getString(ARG_TIPO_PARTIDA) ?: TIPO_FINALIZADAS
        
        // Observa o tipo correto de partidas
        val liveData = if (tipoPartida == TIPO_FINALIZADAS) {
            viewModel.partidasFinalizadas
        } else {
            viewModel.partidasEmAndamento
        }
        
        liveData.observe(viewLifecycleOwner) { partidas ->
            println("ListaPartidasFragment ($tipoPartida): Recebeu ${partidas.size} partidas")
            partidas.forEach { partida ->
                println("  - ${partida.nomeEquipeA} vs ${partida.nomeEquipeB}")
            }
            adapter.submitList(partidas)
            updateEmptyState(partidas.isEmpty())
        }
        
        // Estado de carregamento
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        // Mensagens de erro
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                viewModel.clearErrorMessage()
            }
        }
    }
    
    /**
     * Atualiza o estado vazio da lista
     */
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvPartidas.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    /**
     * Confirma a exclusão de uma partida
     */
    private fun confirmarExclusaoPartida(partidaComEquipes: HistoricoViewModel.PartidaComEquipes) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.confirmar_exclusao))
            .setMessage(getString(R.string.mensagem_exclusao_partida))
            .setPositiveButton(getString(R.string.sim)) { _, _ ->
                viewModel.removerPartida(partidaComEquipes.partida.id)
            }
            .setNegativeButton(getString(R.string.nao), null)
            .show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
