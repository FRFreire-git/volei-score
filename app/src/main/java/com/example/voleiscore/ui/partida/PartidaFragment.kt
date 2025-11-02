package com.example.voleiscore.ui.partida

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.voleiscore.R
import com.example.voleiscore.databinding.FragmentPartidaBinding
import com.example.voleiscore.viewmodel.PartidaViewModel

/**
 * Fragment responsável por gerenciar uma partida de vôlei em tempo real
 * Exibe placar atual, permite adicionar/remover pontos e controla sets
 */
class PartidaFragment : Fragment() {
    
    private var _binding: FragmentPartidaBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: PartidaViewModel by viewModels()
    private val args: PartidaFragmentArgs by navArgs()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPartidaBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupButtons()
        observeViewModel()
        
        // Se tem ID da partida, carrega partida existente
        if (args.partidaId != -1L) {
            viewModel.carregarPartida(args.partidaId)
        } else {
            // Verifica se há uma partida em andamento
            viewModel.verificarPartidaEmAndamento()
        }
    }
    
    override fun onResume() {
        super.onResume()
        
        // Se não há ID específico da partida, verifica novamente se há partida em andamento
        // Isso garante que a tela seja atualizada quando o usuário volta da navegação
        if (args.partidaId == -1L) {
            viewModel.verificarPartidaEmAndamento()
        }
    }
    
    /**
     * Configura os botões da interface
     */
    private fun setupButtons() {
        // Botões de pontuação da Equipe A
        binding.btnAddPontoA.setOnClickListener {
            viewModel.adicionarPontoEquipeA()
        }
        
        binding.btnRemovePontoA.setOnClickListener {
            viewModel.removerPontoEquipeA()
        }
        
        // Botões de pontuação da Equipe B
        binding.btnAddPontoB.setOnClickListener {
            viewModel.adicionarPontoEquipeB()
        }
        
        binding.btnRemovePontoB.setOnClickListener {
            viewModel.removerPontoEquipeB()
        }
        
        // Botão para nova partida
        binding.btnNovaPartida.setOnClickListener {
            val action = PartidaFragmentDirections.actionPartidaToSelecionarEquipes()
            findNavController().navigate(action)
        }
    }
    
    /**
     * Observa mudanças no ViewModel
     */
    private fun observeViewModel() {
        // Partida atual
        viewModel.partidaAtual.observe(viewLifecycleOwner) { partida ->
            partida?.let {
                atualizarInfoPartida()
            }
        }
        
        // Equipes
        viewModel.equipeA.observe(viewLifecycleOwner) { equipe ->
            binding.tvNomeEquipeA.text = equipe?.nome ?: "Equipe A"
        }
        
        viewModel.equipeB.observe(viewLifecycleOwner) { equipe ->
            binding.tvNomeEquipeB.text = equipe?.nome ?: "Equipe B"
        }
        
        // Set atual
        viewModel.setAtual.observe(viewLifecycleOwner) { set ->
            set?.let {
                binding.tvPontuacaoA.text = it.pontuacaoA.toString()
                binding.tvPontuacaoB.text = it.pontuacaoB.toString()
                atualizarBotoesSet(it.isSetFinalizado())
            }
        }
        
        // Sets da partida
        viewModel.setsPartida.observe(viewLifecycleOwner) { sets ->
            atualizarInfoSets(sets.size)
        }
        
        // Estado de carregamento
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        // Mensagens
        viewModel.message.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                viewModel.clearMessages()
            }
        }
        
        // Partida finalizada
        viewModel.partidaFinalizada.observe(viewLifecycleOwner) { finalizada ->
            if (finalizada) {
                mostrarPartidaFinalizada()
            }
        }
        
        // Verifica se tem partida em andamento
        viewModel.temPartidaEmAndamento.observe(viewLifecycleOwner) { temPartida ->
            if (!temPartida) {
                // Não há partida em andamento, mostra opções para criar nova
                mostrarOpcoesPartida()
            } else {
                // Há partida em andamento, mostra interface de partida
                binding.cardPlacar.visibility = View.VISIBLE
                binding.cardBotoes.visibility = View.VISIBLE
            }
        }
    }
    
    /**
     * Atualiza as informações da partida
     */
    private fun atualizarInfoPartida() {
        val partida = viewModel.partidaAtual.value
        partida?.let {
            val setsVencidosA = it.setsVencidosA
            val setsVencidosB = it.setsVencidosB
            binding.tvSetsVencidos.text = "Sets: $setsVencidosA x $setsVencidosB"
            
            // Atualiza status da partida se não estiver finalizada
            if (!it.isPartidaFinalizada()) {
                binding.tvStatusPartida.visibility = View.VISIBLE
                binding.tvStatusPartida.text = "⚡ Em Andamento"
                binding.tvStatusPartida.setTextColor(
                    requireContext().getColor(R.color.primary)
                )
            }
        }
    }
    
    /**
     * Atualiza informações dos sets
     */
    private fun atualizarInfoSets(numeroSets: Int) {
        binding.tvSetAtual.text = "Set $numeroSets"
    }
    
    /**
     * Atualiza o estado dos botões quando o set está finalizado
     */
    private fun atualizarBotoesSet(setFinalizado: Boolean) {
        val alpha = if (setFinalizado) 0.5f else 1.0f
        val enabled = !setFinalizado
        
        binding.btnAddPontoA.alpha = alpha
        binding.btnAddPontoA.isEnabled = enabled
        binding.btnRemovePontoA.alpha = alpha
        binding.btnRemovePontoA.isEnabled = enabled
        
        binding.btnAddPontoB.alpha = alpha
        binding.btnAddPontoB.isEnabled = enabled
        binding.btnRemovePontoB.alpha = alpha
        binding.btnRemovePontoB.isEnabled = enabled
    }
    
    /**
     * Mostra opções quando não há partida carregada
     */
    private fun mostrarOpcoesPartida() {
        // Esconde cards de placar e mostra botão de nova partida
        binding.cardPlacar.visibility = View.GONE
        binding.cardBotoes.visibility = View.GONE
        binding.btnNovaPartida.text = getString(R.string.iniciar_partida)
        binding.btnNovaPartida.visibility = View.VISIBLE
        
        // Limpa dados da interface
        binding.tvNomeEquipeA.text = "Equipe A"
        binding.tvNomeEquipeB.text = "Equipe B" 
        binding.tvPontuacaoA.text = "0"
        binding.tvPontuacaoB.text = "0"
        binding.tvSetsVencidos.text = "Sets: 0 x 0"
        binding.tvSetAtual.text = "Set 1"
        binding.tvStatusPartida.visibility = View.GONE
    }
    
    /**
     * Mostra interface quando partida está finalizada
     */
    private fun mostrarPartidaFinalizada() {
        atualizarBotoesSet(true)
        
        // Mostra status de partida finalizada
        binding.tvStatusPartida.visibility = View.VISIBLE
        binding.tvStatusPartida.text = "🏆 Partida Finalizada"
        binding.tvStatusPartida.setTextColor(
            requireContext().getColor(R.color.success_green)
        )
        
        val partida = viewModel.partidaAtual.value
        val equipeA = viewModel.equipeA.value
        val equipeB = viewModel.equipeB.value
        
        if (partida != null && equipeA != null && equipeB != null) {
            val vencedor = partida.getVencedor()
            val nomeVencedor = if (vencedor == equipeA.id) {
                equipeA.nome
            } else {
                equipeB.nome
            }
            
            Toast.makeText(
                context,
                getString(R.string.vencedor, nomeVencedor),
                Toast.LENGTH_LONG
            ).show()
        }
        
        // Atualiza botão para nova partida
        binding.btnNovaPartida.text = getString(R.string.nova_partida)
        
        // Limpa o estado da partida e verifica se há outras partidas em andamento
        viewModel.limparPartida()
        
        // Força verificação do estado das partidas em andamento após um delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            viewModel.verificarPartidaEmAndamento()
        }, 500)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
