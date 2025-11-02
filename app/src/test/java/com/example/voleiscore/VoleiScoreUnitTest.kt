package com.example.voleiscore

import com.example.voleiscore.data.model.Equipe
import com.example.voleiscore.data.model.Partida
import com.example.voleiscore.data.model.Set
import com.example.voleiscore.utils.Constants
import com.example.voleiscore.utils.Validator
import org.junit.Test
import org.junit.Assert.*
import java.util.*

/**
 * Testes unitários para as funcionalidades principais do Vôlei Score
 */
class VoleiScoreUnitTest {

    @Test
    fun equipe_criacao_correta() {
        val equipe = Equipe(
            id = 1L,
            nome = "Seleção Brasileira",
            jogadores = listOf("Giba", "Serginho", "Ricardo")
        )
        
        assertEquals(1L, equipe.id)
        assertEquals("Seleção Brasileira", equipe.nome)
        assertEquals(3, equipe.jogadores.size)
        assertTrue(equipe.jogadores.contains("Giba"))
    }

    @Test
    fun equipe_serialization_deserialization() {
        val equipe = Equipe(
            id = 1L,
            nome = "Test Team",
            jogadores = listOf("Player1", "Player2")
        )
        
        val serialized = equipe.toFileString()
        val deserialized = Equipe.fromFileString(serialized)
        
        assertEquals(equipe.id, deserialized.id)
        assertEquals(equipe.nome, deserialized.nome)
        assertEquals(equipe.jogadores, deserialized.jogadores)
    }

    @Test
    fun set_finalizacao_correta() {
        // Set não finalizado
        val setEmAndamento = Set(
            id = 1L,
            idPartida = 1L,
            pontuacaoA = 20,
            pontuacaoB = 18
        )
        assertFalse(setEmAndamento.isSetFinalizado())
        
        // Set finalizado com 25x20
        val setFinalizado1 = Set(
            id = 2L,
            idPartida = 1L,
            pontuacaoA = 25,
            pontuacaoB = 20
        )
        assertTrue(setFinalizado1.isSetFinalizado())
        
        // Set não finalizado (25x24 - diferença < 2)
        val setNaoFinalizado = Set(
            id = 3L,
            idPartida = 1L,
            pontuacaoA = 25,
            pontuacaoB = 24
        )
        assertFalse(setNaoFinalizado.isSetFinalizado())
        
        // Set finalizado com vantagem (26x24)
        val setFinalizado2 = Set(
            id = 4L,
            idPartida = 1L,
            pontuacaoA = 26,
            pontuacaoB = 24
        )
        assertTrue(setFinalizado2.isSetFinalizado())
    }

    @Test
    fun partida_finalizacao_correta() {
        // Partida em andamento
        val partidaEmAndamento = Partida(
            id = 1L,
            idEquipeA = 1L,
            idEquipeB = 2L,
            setsVencidosA = 2,
            setsVencidosB = 1
        )
        assertFalse(partidaEmAndamento.isPartidaFinalizada())
        
        // Partida finalizada - Equipe A venceu
        val partidaFinalizadaA = Partida(
            id = 2L,
            idEquipeA = 1L,
            idEquipeB = 2L,
            setsVencidosA = 3,
            setsVencidosB = 1
        )
        assertTrue(partidaFinalizadaA.isPartidaFinalizada())
        assertEquals(1L, partidaFinalizadaA.getVencedor())
        
        // Partida finalizada - Equipe B venceu
        val partidaFinalizadaB = Partida(
            id = 3L,
            idEquipeA = 1L,
            idEquipeB = 2L,
            setsVencidosA = 2,
            setsVencidosB = 3
        )
        assertTrue(partidaFinalizadaB.isPartidaFinalizada())
        assertEquals(2L, partidaFinalizadaB.getVencedor())
    }

    @Test
    fun validator_equipe_validation() {
        // Equipe válida
        val equipeValida = Equipe(id = 1L, nome = "Test Team")
        val resultadoValido = Validator.validateEquipe(equipeValida)
        assertTrue(resultadoValido.isSuccess)
        
        // Equipe com nome vazio
        val equipeNomeVazio = Equipe(id = 1L, nome = "")
        val resultadoNomeVazio = Validator.validateEquipe(equipeNomeVazio)
        assertTrue(resultadoNomeVazio.isError)
        
        // Equipe com nome muito curto
        val equipeNomeCurto = Equipe(id = 1L, nome = "A")
        val resultadoNomeCurto = Validator.validateEquipe(equipeNomeCurto)
        assertTrue(resultadoNomeCurto.isError)
    }

    @Test
    fun validator_set_finalization() {
        // Set válido para finalização
        val resultadoValido = Validator.validateSetFinalization(25, 20)
        assertTrue(resultadoValido.isSuccess)
        
        // Set inválido - pontuação insuficiente
        val resultadoPontuacaoInsuficiente = Validator.validateSetFinalization(20, 18)
        assertTrue(resultadoPontuacaoInsuficiente.isError)
        
        // Set inválido - diferença insuficiente
        val resultadoDiferencaInsuficiente = Validator.validateSetFinalization(25, 24)
        assertTrue(resultadoDiferencaInsuficiente.isError)
    }

    @Test
    fun constants_consistency() {
        assertEquals(25, Constants.PONTOS_PARA_VENCER_SET)
        assertEquals(2, Constants.DIFERENCA_MINIMA_PONTOS)
        assertEquals(3, Constants.SETS_PARA_VENCER_PARTIDA)
        assertEquals(5, Constants.MAXIMO_SETS_PARTIDA)
    }
}
