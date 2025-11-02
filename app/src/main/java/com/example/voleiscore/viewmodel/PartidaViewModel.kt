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
import java.util.*

/**
 * ViewModel responsável por gerenciar os dados das partidas na interface do usuário
 * Controla o fluxo de uma partida de vôlei, incluindo sets e pontuações
 */
class PartidaViewModel(application: Application) : AndroidViewModel(application) {
    
    private val partidaRepository = PartidaRepository(application)
    private val setRepository = SetRepository(application)
    private val equipeRepository = EquipeRepository(application)
    
    // LiveData para partida atual
    private val _partidaAtual = MutableLiveData<Partida?>()
    val partidaAtual: LiveData<Partida?> = _partidaAtual
    
    // LiveData para set atual
    private val _setAtual = MutableLiveData<Set?>()
    val setAtual: LiveData<Set?> = _setAtual
    
    // LiveData para equipes da partida
    private val _equipeA = MutableLiveData<Equipe?>()
    val equipeA: LiveData<Equipe?> = _equipeA
    
    private val _equipeB = MutableLiveData<Equipe?>()
    val equipeB: LiveData<Equipe?> = _equipeB
    
    // LiveData para sets da partida
    private val _setsPartida = MutableLiveData<List<Set>>()
    val setsPartida: LiveData<List<Set>> = _setsPartida
    
    // LiveData para estado de carregamento
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // LiveData para mensagens
    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message
    
    // LiveData para indicar fim da partida
    private val _partidaFinalizada = MutableLiveData<Boolean>()
    val partidaFinalizada: LiveData<Boolean> = _partidaFinalizada
    
    // LiveData para indicar se há partida em andamento
    private val _temPartidaEmAndamento = MutableLiveData<Boolean>()
    val temPartidaEmAndamento: LiveData<Boolean> = _temPartidaEmAndamento

    /**
     * Inicia uma nova partida entre duas equipes
     * @param idEquipeA ID da primeira equipe
     * @param idEquipeB ID da segunda equipe
     */
    fun iniciarPartida(idEquipeA: Long, idEquipeB: Long) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                // Validações
                if (idEquipeA == idEquipeB) {
                    _message.value = "Não é possível criar uma partida com a mesma equipe"
                    return@launch
                }
                
                val equipeA = equipeRepository.getEquipeById(idEquipeA)
                val equipeB = equipeRepository.getEquipeById(idEquipeB)
                
                if (equipeA == null || equipeB == null) {
                    _message.value = "Uma ou ambas as equipes não foram encontradas"
                    return@launch
                }
                
                // Cria a nova partida
                val novaPartida = Partida(
                    idEquipeA = idEquipeA,
                    idEquipeB = idEquipeB,
                    data = Date()
                )
                
                val partidaSalva = partidaRepository.savePartida(novaPartida)
                
                // Cria o primeiro set
                val primeiroSet = setRepository.criarNovoSet(partidaSalva.id)
                
                // Atualiza os LiveData
                _partidaAtual.value = partidaSalva
                _equipeA.value = equipeA
                _equipeB.value = equipeB
                _setAtual.value = primeiroSet
                _setsPartida.value = listOf(primeiroSet)
                _partidaFinalizada.value = false
                
                // Aguarda um momento para garantir que todas as operações sejam concluídas
                kotlinx.coroutines.delay(200)
                
                // Notifica que uma nova partida foi criada
                EventBus.notificarPartidaCriada()
                
                // Força uma segunda notificação após mais um delay para garantir
                kotlinx.coroutines.delay(200)
                EventBus.forcarAtualizacaoHistorico()
                
                _message.value = "Partida iniciada!"
                
            } catch (e: Exception) {
                _message.value = "Erro ao iniciar partida: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Carrega uma partida existente
     * @param idPartida ID da partida a ser carregada
     */
    fun carregarPartida(idPartida: Long) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val partida = partidaRepository.getPartidaById(idPartida)
                if (partida == null) {
                    _message.value = "Partida não encontrada"
                    return@launch
                }
                
                val equipeA = equipeRepository.getEquipeById(partida.idEquipeA)
                val equipeB = equipeRepository.getEquipeById(partida.idEquipeB)
                val sets = setRepository.getSetsByPartida(idPartida)
                val setAtual = setRepository.getSetAtual(idPartida)
                
                _partidaAtual.value = partida
                _equipeA.value = equipeA
                _equipeB.value = equipeB
                _setsPartida.value = sets
                _setAtual.value = setAtual
                _partidaFinalizada.value = partida.isPartidaFinalizada()
                
            } catch (e: Exception) {
                _message.value = "Erro ao carregar partida: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Adiciona um ponto para a equipe A
     */
    fun adicionarPontoEquipeA() {
        adicionarPonto(true)
    }

    /**
     * Adiciona um ponto para a equipe B
     */
    fun adicionarPontoEquipeB() {
        adicionarPonto(false)
    }

    /**
     * Remove um ponto da equipe A
     */
    fun removerPontoEquipeA() {
        removerPonto(true)
    }

    /**
     * Remove um ponto da equipe B
     */
    fun removerPontoEquipeB() {
        removerPonto(false)
    }

    /**
     * Adiciona um ponto para uma equipe
     * @param isEquipeA true para equipe A, false para equipe B
     */
    private fun adicionarPonto(isEquipeA: Boolean) {
        viewModelScope.launch {
            try {
                val set = _setAtual.value ?: return@launch
                val partida = _partidaAtual.value ?: return@launch
                
                if (set.isSetFinalizado()) {
                    _message.value = "Este set já foi finalizado"
                    return@launch
                }
                
                val novaPontuacaoA = if (isEquipeA) set.pontuacaoA + 1 else set.pontuacaoA
                val novaPontuacaoB = if (isEquipeA) set.pontuacaoB else set.pontuacaoB + 1
                
                val setAtualizado = set.copy(
                    pontuacaoA = novaPontuacaoA,
                    pontuacaoB = novaPontuacaoB
                )
                
                // Verifica se o set terminou
                if (setAtualizado.isSetFinalizado()) {
                    val vencedor = setAtualizado.calcularVencedor(partida.idEquipeA, partida.idEquipeB)
                    val setFinalizado = setAtualizado.copy(vencedor = vencedor)
                    
                    setRepository.updateSet(setFinalizado)
                    _setAtual.value = setFinalizado
                    
                    // Atualiza contadores de sets na partida
                    atualizarResultadoPartida(partida)
                    
                } else {
                    setRepository.updateSet(setAtualizado)
                    _setAtual.value = setAtualizado
                }
                
                // Atualiza lista de sets
                _setsPartida.value = setRepository.getSetsByPartida(partida.id)
                
                // Notifica que a partida foi atualizada
                EventBus.notificarPartidaAtualizada()
                
            } catch (e: Exception) {
                _message.value = "Erro ao adicionar ponto: ${e.message}"
            }
        }
    }

    /**
     * Remove um ponto de uma equipe
     * @param isEquipeA true para equipe A, false para equipe B
     */
    private fun removerPonto(isEquipeA: Boolean) {
        viewModelScope.launch {
            try {
                val set = _setAtual.value ?: return@launch
                
                if (set.isSetFinalizado()) {
                    _message.value = "Não é possível alterar pontos de um set finalizado"
                    return@launch
                }
                
                val novaPontuacaoA = if (isEquipeA && set.pontuacaoA > 0) set.pontuacaoA - 1 else set.pontuacaoA
                val novaPontuacaoB = if (!isEquipeA && set.pontuacaoB > 0) set.pontuacaoB - 1 else set.pontuacaoB
                
                val setAtualizado = set.copy(
                    pontuacaoA = novaPontuacaoA,
                    pontuacaoB = novaPontuacaoB
                )
                
                setRepository.updateSet(setAtualizado)
                _setAtual.value = setAtualizado
                
                // Atualiza lista de sets
                val partida = _partidaAtual.value ?: return@launch
                _setsPartida.value = setRepository.getSetsByPartida(partida.id)
                
                // Notifica que a partida foi atualizada
                EventBus.notificarPartidaAtualizada()
                
            } catch (e: Exception) {
                _message.value = "Erro ao remover ponto: ${e.message}"
            }
        }
    }

    /**
     * Atualiza o resultado da partida baseado nos sets finalizados
     * @param partida Partida atual
     */
    private suspend fun atualizarResultadoPartida(partida: Partida) {
        val setsVencidosA = setRepository.contarSetsVencidos(partida.id, partida.idEquipeA)
        val setsVencidosB = setRepository.contarSetsVencidos(partida.id, partida.idEquipeB)
        
        val partidaAtualizada = partida.copy(
            setsVencidosA = setsVencidosA,
            setsVencidosB = setsVencidosB
        )
        
        partidaRepository.updatePartida(partidaAtualizada)
        _partidaAtual.value = partidaAtualizada
        
        // Verifica se a partida terminou
        if (partidaAtualizada.isPartidaFinalizada()) {
            _partidaFinalizada.value = true
            
            val nomeVencedor = if (partidaAtualizada.getVencedor() == partida.idEquipeA) {
                _equipeA.value?.nome
            } else {
                _equipeB.value?.nome
            }
            _message.value = "Partida finalizada! Vencedor: $nomeVencedor"
            
            // Aguarda um momento para garantir que todas as operações sejam concluídas
            kotlinx.coroutines.delay(100)
            
            // Notifica que a partida foi finalizada (após todas as atualizações)
            EventBus.notificarPartidaFinalizada(partida.id)
        } else {
            // Se a partida não terminou, cria um novo set
            val novoSet = setRepository.criarNovoSet(partida.id)
            _setAtual.value = novoSet
        }
    }

    /**
     * Limpa as mensagens
     */
    fun clearMessages() {
        _message.value = ""
    }
    
    /**
     * Limpa todos os dados da partida atual
     */
    fun limparPartida() {
        _partidaAtual.value = null
        _equipeA.value = null
        _equipeB.value = null
        _setAtual.value = null
        _setsPartida.value = emptyList()
        _partidaFinalizada.value = false
        _temPartidaEmAndamento.value = false
        _message.value = ""
    }

    /**
     * Verifica se há uma partida em andamento e carrega automaticamente
     */
    fun verificarPartidaEmAndamento() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val partidasEmAndamento = partidaRepository.getPartidasEmAndamento()
                
                if (partidasEmAndamento.isNotEmpty()) {
                    // Carrega a partida mais recente em andamento
                    val partidaMaisRecente = partidasEmAndamento.first()
                    _temPartidaEmAndamento.value = true
                    carregarPartida(partidaMaisRecente.id)
                } else {
                    _temPartidaEmAndamento.value = false
                    // Limpa dados da partida
                    _partidaAtual.value = null
                    _equipeA.value = null
                    _equipeB.value = null
                    _setAtual.value = null
                    _setsPartida.value = emptyList()
                    _partidaFinalizada.value = false
                }
                
            } catch (e: Exception) {
                _message.value = "Erro ao verificar partidas: ${e.message}"
                _temPartidaEmAndamento.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }
}
