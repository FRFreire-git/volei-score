package com.example.voleiscore.ui.equipe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.voleiscore.R
import com.example.voleiscore.databinding.FragmentListaEquipesBinding
import com.example.voleiscore.viewmodel.EquipeViewModel
import kotlinx.coroutines.launch

/**
 * Fragment responsável por exibir a lista de equipes cadastradas
 * Permite buscar, adicionar, editar e excluir equipes
 */
class ListaEquipesFragment : Fragment() {
    
    private var _binding: FragmentListaEquipesBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: EquipeViewModel by viewModels()
    private lateinit var adapter: EquipeAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListaEquipesBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupSearchView()
        setupFab()
        observeViewModel()
    }
    
    /**
     * Configura o RecyclerView com o adapter
     */
    private fun setupRecyclerView() {
        adapter = EquipeAdapter(
            onEquipeClick = { equipe ->
                // Ação ao clicar na equipe (pode navegar para detalhes)
                Toast.makeText(context, "Equipe: ${equipe.nome}", Toast.LENGTH_SHORT).show()
            },
            onEditClick = { equipe ->
                // Navega para edição da equipe
                val action = ListaEquipesFragmentDirections
                    .actionEquipesToAddEdit(equipe.id)
                findNavController().navigate(action)
            },
            onDeleteClick = { equipe ->
                // Confirma exclusão da equipe
                confirmarExclusao(equipe)
            }
        )
        
        binding.rvEquipes.apply {
            this.adapter = this@ListaEquipesFragment.adapter
            layoutManager = LinearLayoutManager(context)
        }
    }
    
    /**
     * Configura o campo de busca
     */
    private fun setupSearchView() {
        binding.etBuscar.doOnTextChanged { text, _, _, _ ->
            val query = text.toString().trim()
            viewModel.buscarEquipes(query)
        }
    }
    
    /**
     * Configura o FAB para adicionar equipes
     */
    private fun setupFab() {
        binding.fabAddEquipe.setOnClickListener {
            val action = ListaEquipesFragmentDirections.actionEquipesToAddEdit(-1L)
            findNavController().navigate(action)
        }
    }
    
    /**
     * Observa as mudanças no ViewModel
     */
    private fun observeViewModel() {
        // Lista de equipes
        viewModel.equipes.observe(viewLifecycleOwner) { equipes ->
            adapter.submitList(equipes)
            updateEmptyState(equipes.isEmpty())
        }
        
        // Estado de carregamento
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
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
            }
        }
    }
    
    /**
     * Atualiza o estado vazio da lista
     */
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvEquipes.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    /**
     * Confirma a exclusão de uma equipe
     */
    private fun confirmarExclusao(equipe: com.example.voleiscore.data.model.Equipe) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.confirmar_exclusao))
            .setMessage(getString(R.string.mensagem_exclusao_equipe))
            .setPositiveButton(getString(R.string.sim)) { _, _ ->
                viewModel.removerEquipe(equipe.id)
            }
            .setNegativeButton(getString(R.string.nao), null)
            .show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
