package com.example.voleiscore.ui.partida

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.voleiscore.R
import com.example.voleiscore.data.model.Equipe
import com.example.voleiscore.databinding.FragmentSelecionarEquipesBinding
import com.example.voleiscore.viewmodel.EquipeViewModel
import com.example.voleiscore.viewmodel.PartidaViewModel

/**
 * Fragment responsável por selecionar duas equipes para iniciar uma partida
 * Permite escolher equipes da lista de equipes cadastradas
 */
class SelecionarEquipesFragment : Fragment() {
    
    private var _binding: FragmentSelecionarEquipesBinding? = null
    private val binding get() = _binding!!
    
    private val equipeViewModel: EquipeViewModel by viewModels()
    private val partidaViewModel: PartidaViewModel by viewModels()
    
    private var equipeSelecionadaA: Equipe? = null
    private var equipeSelecionadaB: Equipe? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSelecionarEquipesBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners()
        observeViewModels()
        
        // Carrega as equipes disponíveis
        equipeViewModel.carregarEquipes()
    }
    
    /**
     * Configura os listeners de clique
     */
    private fun setupClickListeners() {
        binding.cardEquipeA.setOnClickListener {
            mostrarSeletorEquipe(true)
        }
        
        binding.cardEquipeB.setOnClickListener {
            mostrarSeletorEquipe(false)
        }
        
        binding.btnIniciarPartida.setOnClickListener {
            iniciarPartida()
        }
    }
    
    /**
     * Observa mudanças nos ViewModels
     */
    private fun observeViewModels() {
        // Observa mensagens do PartidaViewModel
        partidaViewModel.message.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                partidaViewModel.clearMessages()
                
                // Se a partida foi iniciada com sucesso, navega para a tela de partida
                if (message.contains("iniciada", ignoreCase = true)) {
                    val action = SelecionarEquipesFragmentDirections
                        .actionSelecionarToPartida()
                    findNavController().navigate(action)
                }
            }
        }
        
        // Estado de carregamento
        partidaViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnIniciarPartida.isEnabled = !isLoading && podeIniciarPartida()
        }
    }
    
    /**
     * Mostra o seletor de equipe
     * @param isEquipeA true para selecionar equipe A, false para equipe B
     */
    private fun mostrarSeletorEquipe(isEquipeA: Boolean) {
        val equipes = equipeViewModel.equipes.value ?: emptyList()
        
        if (equipes.isEmpty()) {
            Toast.makeText(
                context,
                "Nenhuma equipe cadastrada. Cadastre equipes primeiro.",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        
        val nomesEquipes = equipes.map { it.nome }.toTypedArray()
        
        AlertDialog.Builder(requireContext())
            .setTitle(
                if (isEquipeA) getString(R.string.selecionar_equipe_a)
                else getString(R.string.selecionar_equipe_b)
            )
            .setItems(nomesEquipes) { _, which ->
                val equipeSelecionada = equipes[which]
                
                // Verifica se a mesma equipe já foi selecionada para o outro lado
                val outraEquipe = if (isEquipeA) equipeSelecionadaB else equipeSelecionadaA
                if (outraEquipe?.id == equipeSelecionada.id) {
                    Toast.makeText(
                        context,
                        "Não é possível selecionar a mesma equipe duas vezes",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setItems
                }
                
                if (isEquipeA) {
                    equipeSelecionadaA = equipeSelecionada
                    binding.tvEquipeASelecionada.text = equipeSelecionada.nome
                } else {
                    equipeSelecionadaB = equipeSelecionada
                    binding.tvEquipeBSelecionada.text = equipeSelecionada.nome
                }
                
                atualizarBotaoIniciar()
            }
            .setNegativeButton(getString(R.string.cancelar), null)
            .show()
    }
    
    /**
     * Inicia a partida com as equipes selecionadas
     */
    private fun iniciarPartida() {
        val equipeA = equipeSelecionadaA
        val equipeB = equipeSelecionadaB
        
        if (equipeA == null || equipeB == null) {
            Toast.makeText(
                context,
                "Selecione ambas as equipes antes de iniciar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        
        partidaViewModel.iniciarPartida(equipeA.id, equipeB.id)
    }
    
    /**
     * Atualiza o estado do botão iniciar partida
     */
    private fun atualizarBotaoIniciar() {
        binding.btnIniciarPartida.isEnabled = podeIniciarPartida()
    }
    
    /**
     * Verifica se pode iniciar a partida
     */
    private fun podeIniciarPartida(): Boolean {
        return equipeSelecionadaA != null && 
               equipeSelecionadaB != null && 
               equipeSelecionadaA!!.id != equipeSelecionadaB!!.id
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
