package com.example.voleiscore.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.voleiscore.data.model.Equipe
import com.example.voleiscore.data.model.Partida
import com.example.voleiscore.data.model.Set
import com.example.voleiscore.data.repository.EquipeRepository
import com.example.voleiscore.data.repository.PartidaRepository
import com.example.voleiscore.data.repository.SetRepository
import com.example.voleiscore.utils.EventBus
import kotlinx.coroutines.launch

/**
 * ViewModel responsável por gerenciar o histórico de partidas e sets
 * Fornece dados para a tela de histórico do aplicativo
 */
class HistoricoViewModel(application: Application) : AndroidViewModel(application) {
    
    private val partidaRepository = PartidaRepository(application)
    private val setRepository = SetRepository(application)
    private val equipeRepository = EquipeRepository(application)
    
    // LiveData para partidas finalizadas
    private val _partidasFinalizadas = MutableLiveData<List<PartidaComEquipes>>()
    val partidasFinalizadas: LiveData<List<PartidaComEquipes>> = _partidasFinalizadas
    
    // LiveData para partidas em andamento
    private val _partidasEmAndamento = MutableLiveData<List<PartidaComEquipes>>()
    val partidasEmAndamento: LiveData<List<PartidaComEquipes>> = _partidasEmAndamento
    
    // LiveData para sets de uma partida específica
    private val _setsPartida = MutableLiveData<List<Set>>()
    val setsPartida: LiveData<List<Set>> = _setsPartida
    
    // LiveData para estado de carregamento
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // LiveData para mensagens de erro
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    /**
     * Classe auxiliar para combinar dados da partida com nomes das equipes
     */
    data class PartidaComEquipes(
        val partida: Partida,
        val nomeEquipeA: String,
        val nomeEquipeB: String
    )

    init {
        carregarHistorico()
        observarEventos()
    }
    
    /**
     * Observa eventos do EventBus para atualizar dados automaticamente
     */
    private fun observarEventos() {
        viewModelScope.launch {
            EventBus.events.collect { event ->
                println("HistoricoViewModel: Recebeu evento: $event")
                when (event) {
                    is EventBus.Event.PartidaCriada,
                    is EventBus.Event.PartidaAtualizada,
                    is EventBus.Event.PartidaFinalizada,
                    is EventBus.Event.PartidaRemovida -> {
                        println("HistoricoViewModel: Recarregando dados devido ao evento")
                        // Recarrega os dados automaticamente
                        carregarHistorico()
                    }
                }
            }
        }
    }

    /**
     * Carrega o histórico completo de partidas
     */
    fun carregarHistorico() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val todasPartidas = partidaRepository.getAllPartidas()
                val equipes = equipeRepository.getAllEquipes().associateBy { it.id }
                
                // Separa partidas finalizadas e em andamento
                val finalizadas = mutableListOf<PartidaComEquipes>()
                val emAndamento = mutableListOf<PartidaComEquipes>()
                
                println("HistoricoViewModel: Carregando ${todasPartidas.size} partidas")
                
                todasPartidas.forEach { partida ->
                    val nomeEquipeA = equipes[partida.idEquipeA]?.nome ?: "Equipe não encontrada"
                    val nomeEquipeB = equipes[partida.idEquipeB]?.nome ?: "Equipe não encontrada"
                    
                    val partidaComEquipes = PartidaComEquipes(
                        partida = partida,
                        nomeEquipeA = nomeEquipeA,
                        nomeEquipeB = nomeEquipeB
                    )
                    
                    val finalizada = partida.isPartidaFinalizada()
                    println("Partida ${partida.id}: ${nomeEquipeA} vs ${nomeEquipeB}, Sets: ${partida.setsVencidosA}x${partida.setsVencidosB}, Finalizada: $finalizada")
                    
                    if (finalizada) {
                        finalizadas.add(partidaComEquipes)
                    } else {
                        emAndamento.add(partidaComEquipes)
                    }
                }
                
                println("HistoricoViewModel: ${finalizadas.size} finalizadas, ${emAndamento.size} em andamento")
                
                // Ordena por data (mais recentes primeiro)
                _partidasFinalizadas.value = finalizadas.sortedByDescending { it.partida.data }
                _partidasEmAndamento.value = emAndamento.sortedByDescending { it.partida.data }
                
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao carregar histórico: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Força uma atualização imediata dos dados
     * Útil quando há mudanças que precisam ser refletidas imediatamente
     */
    fun atualizarDados() {
        carregarHistorico()
    }

    /**
     * Carrega os sets de uma partida específica
     * @param idPartida ID da partida
     */
    fun carregarSetsPartida(idPartida: Long) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val sets = setRepository.getSetsByPartida(idPartida)
                _setsPartida.value = sets
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao carregar sets da partida: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Remove uma partida do histórico (incluindo todos os seus sets)
     * @param idPartida ID da partida a ser removida
     */
    fun removerPartida(idPartida: Long) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                // Remove primeiro todos os sets da partida
                setRepository.deleteSetsByPartida(idPartida)
                
                // Remove a partida
                val sucesso = partidaRepository.deletePartida(idPartida)
                
                if (sucesso) {
                    // Notifica que a partida foi removida
                    EventBus.notificarPartidaRemovida(idPartida)
                } else {
                    _errorMessage.value = "Partida não encontrada"
                }
                
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao remover partida: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Filtra partidas por equipe
     * @param idEquipe ID da equipe para filtrar
     */
    fun filtrarPorEquipe(idEquipe: Long) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val partidasDaEquipe = partidaRepository.getPartidasByEquipe(idEquipe)
                val equipes = equipeRepository.getAllEquipes().associateBy { it.id }
                
                val finalizadas = mutableListOf<PartidaComEquipes>()
                val emAndamento = mutableListOf<PartidaComEquipes>()
                
                partidasDaEquipe.forEach { partida ->
                    val nomeEquipeA = equipes[partida.idEquipeA]?.nome ?: "Equipe não encontrada"
                    val nomeEquipeB = equipes[partida.idEquipeB]?.nome ?: "Equipe não encontrada"
                    
                    val partidaComEquipes = PartidaComEquipes(
                        partida = partida,
                        nomeEquipeA = nomeEquipeA,
                        nomeEquipeB = nomeEquipeB
                    )
                    
                    if (partida.isPartidaFinalizada()) {
                        finalizadas.add(partidaComEquipes)
                    } else {
                        emAndamento.add(partidaComEquipes)
                    }
                }
                
                _partidasFinalizadas.value = finalizadas.sortedByDescending { it.partida.data }
                _partidasEmAndamento.value = emAndamento.sortedByDescending { it.partida.data }
                
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao filtrar partidas: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Obtém estatísticas de uma equipe
     * @param idEquipe ID da equipe
     * @return Map com estatísticas (vitórias, derrotas, etc.)
     */
    fun getEstatisticasEquipe(idEquipe: Long): Map<String, Int> {
        val partidasDaEquipe = partidaRepository.getPartidasByEquipe(idEquipe)
            .filter { it.isPartidaFinalizada() }
        
        var vitorias = 0
        var derrotas = 0
        var setsVencidos = 0
        var setsPerdidos = 0
        
        partidasDaEquipe.forEach { partida ->
            val vencedorPartida = partida.getVencedor()
            if (vencedorPartida == idEquipe) {
                vitorias++
            } else {
                derrotas++
            }
            
            if (partida.idEquipeA == idEquipe) {
                setsVencidos += partida.setsVencidosA
                setsPerdidos += partida.setsVencidosB
            } else {
                setsVencidos += partida.setsVencidosB
                setsPerdidos += partida.setsVencidosA
            }
        }
        
        return mapOf(
            "vitorias" to vitorias,
            "derrotas" to derrotas,
            "setsVencidos" to setsVencidos,
            "setsPerdidos" to setsPerdidos,
            "totalPartidas" to (vitorias + derrotas)
        )
    }

    /**
     * Limpa mensagens de erro
     */
    fun clearErrorMessage() {
        _errorMessage.value = ""
    }
}
