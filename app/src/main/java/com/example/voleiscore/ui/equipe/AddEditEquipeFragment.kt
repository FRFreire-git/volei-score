package com.example.voleiscore.ui.equipe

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
import com.example.voleiscore.data.model.Equipe
import com.example.voleiscore.databinding.FragmentAddEditEquipeBinding
import com.example.voleiscore.databinding.ItemJogadorBinding
import com.example.voleiscore.viewmodel.EquipeViewModel

/**
 * Fragment responsável por adicionar ou editar uma equipe
 * Permite gerenciar nome da equipe e lista de jogadores
 */
class AddEditEquipeFragment : Fragment() {
    
    private var _binding: FragmentAddEditEquipeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: EquipeViewModel by viewModels()
    private val args: AddEditEquipeFragmentArgs by navArgs()
    
    private var equipeAtual: Equipe? = null
    private val jogadoresViews = mutableListOf<ItemJogadorBinding>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditEquipeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        setupButtons()
        observeViewModel()
        
        // Se tem ID da equipe, carrega dados para edição
        if (args.equipeId != -1L) {
            carregarEquipe()
        } else {
            // Adiciona um campo de jogador inicial
            adicionarCampoJogador()
        }
    }
    
    /**
     * Configura a interface do usuário
     */
    private fun setupUI() {
        val isEdicao = args.equipeId != -1L
        binding.tvTitulo.text = if (isEdicao) {
            getString(R.string.editar_equipe)
        } else {
            getString(R.string.adicionar_equipe)
        }
    }
    
    /**
     * Configura os botões
     */
    private fun setupButtons() {
        binding.btnSalvar.setOnClickListener {
            salvarEquipe()
        }
        
        binding.btnCancelar.setOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.btnAdicionarJogador.setOnClickListener {
            adicionarCampoJogador()
        }
    }
    
    /**
     * Observa mudanças no ViewModel
     */
    private fun observeViewModel() {
        // Estado de carregamento
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSalvar.isEnabled = !isLoading
        }
        
        // Mensagens de erro
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                viewModel.clearMessages()
            }
        }
        
        // Mensagens de sucesso
        viewModel.successMessage.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                viewModel.clearMessages()
                findNavController().navigateUp()
            }
        }
    }
    
    /**
     * Carrega dados da equipe para edição
     */
    private fun carregarEquipe() {
        equipeAtual = viewModel.getEquipeById(args.equipeId)
        equipeAtual?.let { equipe ->
            binding.etNomeEquipe.setText(equipe.nome)
            
            // Adiciona campos para jogadores existentes
            equipe.jogadores.forEach { jogador ->
                adicionarCampoJogador(jogador)
            }
            
            // Adiciona um campo vazio extra
            adicionarCampoJogador()
        }
    }
    
    /**
     * Adiciona um novo campo de jogador
     */
    private fun adicionarCampoJogador(nomeJogador: String = "") {
        val itemBinding = ItemJogadorBinding.inflate(layoutInflater)
        
        // Define o nome do jogador se fornecido
        itemBinding.etNomeJogador.setText(nomeJogador)
        
        // Configura o botão de remover
        itemBinding.btnRemoverJogador.setOnClickListener {
            removerCampoJogador(itemBinding)
        }
        
        // Adiciona à lista e ao layout
        jogadoresViews.add(itemBinding)
        binding.llJogadores.addView(itemBinding.root)
    }
    
    /**
     * Remove um campo de jogador
     */
    private fun removerCampoJogador(itemBinding: ItemJogadorBinding) {
        jogadoresViews.remove(itemBinding)
        binding.llJogadores.removeView(itemBinding.root)
    }
    
    /**
     * Salva ou atualiza a equipe
     */
    private fun salvarEquipe() {
        val nomeEquipe = binding.etNomeEquipe.text.toString().trim()
        
        if (nomeEquipe.isEmpty()) {
            binding.tilNomeEquipe.error = getString(R.string.erro_nome_vazio)
            return
        } else {
            binding.tilNomeEquipe.error = null
        }
        
        // Coleta os jogadores dos campos
        val jogadores = jogadoresViews.mapNotNull { itemBinding ->
            val nome = itemBinding.etNomeJogador.text.toString().trim()
            if (nome.isNotEmpty()) nome else null
        }
        
        if (equipeAtual != null) {
            // Atualiza equipe existente
            val equipeAtualizada = equipeAtual!!.copy(
                nome = nomeEquipe,
                jogadores = jogadores
            )
            viewModel.atualizarEquipe(equipeAtualizada)
        } else {
            // Salva nova equipe
            viewModel.salvarEquipe(nomeEquipe, jogadores)
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
