package com.example.voleiscore.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.voleiscore.data.model.Equipe
import com.example.voleiscore.data.repository.EquipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel responsável por gerenciar os dados das equipes na interface do usuário
 * Segue o padrão MVVM fornecendo uma camada entre a UI e o repositório
 */
class EquipeViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = EquipeRepository(application)
    
    // LiveData para lista de equipes
    private val _equipes = MutableLiveData<List<Equipe>>()
    val equipes: LiveData<List<Equipe>> = _equipes
    
    // LiveData para estado de carregamento
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // LiveData para mensagens de erro
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    // LiveData para mensagens de sucesso
    private val _successMessage = MutableLiveData<String>()
    val successMessage: LiveData<String> = _successMessage

    init {
        carregarEquipes()
    }

    /**
     * Carrega todas as equipes do repositório
     */
    fun carregarEquipes() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val listaEquipes = repository.getAllEquipes()
                _equipes.value = listaEquipes
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao carregar equipes: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Salva uma nova equipe
     * @param nome Nome da equipe
     * @param jogadores Lista de jogadores (opcional)
     */
    fun salvarEquipe(nome: String, jogadores: List<String> = emptyList()) {
        viewModelScope.launch {
            try {
                // Validações
                if (nome.isBlank()) {
                    _errorMessage.value = "Nome da equipe não pode estar vazio"
                    return@launch
                }

                if (repository.existsEquipeWithNome(nome)) {
                    _errorMessage.value = "Já existe uma equipe com este nome"
                    return@launch
                }

                _isLoading.value = true
                
                val novaEquipe = Equipe(
                    nome = nome.trim(),
                    jogadores = jogadores.filter { it.isNotBlank() }.map { it.trim() }
                )
                
                repository.saveEquipe(novaEquipe)
                _successMessage.value = "Equipe salva com sucesso"
                carregarEquipes()
                
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao salvar equipe: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Atualiza uma equipe existente
     * @param equipe Equipe com dados atualizados
     */
    fun atualizarEquipe(equipe: Equipe) {
        viewModelScope.launch {
            try {
                // Validações
                if (equipe.nome.isBlank()) {
                    _errorMessage.value = "Nome da equipe não pode estar vazio"
                    return@launch
                }

                if (repository.existsEquipeWithNome(equipe.nome, equipe.id)) {
                    _errorMessage.value = "Já existe uma equipe com este nome"
                    return@launch
                }

                _isLoading.value = true
                
                val equipeAtualizada = equipe.copy(
                    nome = equipe.nome.trim(),
                    jogadores = equipe.jogadores.filter { it.isNotBlank() }.map { it.trim() }
                )
                
                val sucesso = repository.updateEquipe(equipeAtualizada)
                if (sucesso) {
                    _successMessage.value = "Equipe atualizada com sucesso"
                    carregarEquipes()
                } else {
                    _errorMessage.value = "Equipe não encontrada"
                }
                
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao atualizar equipe: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Remove uma equipe
     * @param id ID da equipe a ser removida
     */
    fun removerEquipe(id: Long) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val sucesso = repository.deleteEquipe(id)
                if (sucesso) {
                    _successMessage.value = "Equipe removida com sucesso"
                    carregarEquipes()
                } else {
                    _errorMessage.value = "Equipe não encontrada"
                }
                
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao remover equipe: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Busca equipes pelo nome
     * @param nome Nome ou parte do nome para buscar
     */
    fun buscarEquipes(nome: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val resultado = if (nome.isBlank()) {
                    repository.getAllEquipes()
                } else {
                    repository.searchEquipesByNome(nome)
                }
                
                _equipes.value = resultado
                
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao buscar equipes: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Obtém uma equipe por ID
     * @param id ID da equipe
     * @return Equipe encontrada ou null
     */
    fun getEquipeById(id: Long): Equipe? {
        return repository.getEquipeById(id)
    }

    /**
     * Limpa mensagens de erro e sucesso
     */
    fun clearMessages() {
        _errorMessage.value = ""
        _successMessage.value = ""
    }
}
