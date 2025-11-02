package com.example.voleiscore.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * EventBus simples para comunicação entre diferentes partes do app
 * Usado para notificar sobre mudanças em partidas
 */
object EventBus {
    
    sealed class Event {
        object PartidaCriada : Event()
        object PartidaAtualizada : Event()
        data class PartidaFinalizada(val partidaId: Long) : Event()
        data class PartidaRemovida(val partidaId: Long) : Event()
    }
    
    private val _events = MutableSharedFlow<Event>(
        replay = 1, // Mantém o último evento para novos observadores
        extraBufferCapacity = 10 // Buffer adicional para evitar perda de eventos
    )
    val events: SharedFlow<Event> = _events.asSharedFlow()
    
    /**
     * Emite um evento para todos os observadores
     */
    suspend fun emitEvent(event: Event) {
        println("EventBus: Emitindo evento: $event")
        _events.emit(event)
    }
    
    /**
     * Notifica que uma nova partida foi criada
     */
    suspend fun notificarPartidaCriada() {
        emitEvent(Event.PartidaCriada)
    }
    
    /**
     * Notifica que uma partida foi atualizada
     */
    suspend fun notificarPartidaAtualizada() {
        emitEvent(Event.PartidaAtualizada)
    }
    
    /**
     * Notifica que uma partida foi finalizada
     */
    suspend fun notificarPartidaFinalizada(partidaId: Long) {
        emitEvent(Event.PartidaFinalizada(partidaId))
    }
    
    /**
     * Notifica que uma partida foi removida
     */
    suspend fun notificarPartidaRemovida(partidaId: Long) {
        emitEvent(Event.PartidaRemovida(partidaId))
    }
    
    /**
     * Método para debug - força emissão de evento de atualização
     */
    suspend fun forcarAtualizacaoHistorico() {
        emitEvent(Event.PartidaAtualizada)
    }
}
