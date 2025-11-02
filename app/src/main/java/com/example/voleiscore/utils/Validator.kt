package com.example.voleiscore.utils

import com.example.voleiscore.data.model.Equipe
import com.example.voleiscore.data.model.Partida
import com.example.voleiscore.data.model.Set

/**
 * Classe utilitária para validação de dados
 */
object Validator {
    
    /**
     * Valida uma equipe
     */
    fun validateEquipe(equipe: Equipe): ValidationResult {
        return when {
            equipe.nome.isBlank() -> ValidationResult.Error("Nome da equipe não pode estar vazio")
            equipe.nome.length < Constants.TAMANHO_MINIMO_NOME -> ValidationResult.Error("Nome deve ter pelo menos ${Constants.TAMANHO_MINIMO_NOME} caracteres")
            equipe.nome.length > Constants.TAMANHO_MAXIMO_NOME -> ValidationResult.Error("Nome deve ter no máximo ${Constants.TAMANHO_MAXIMO_NOME} caracteres")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Valida uma partida
     */
    fun validatePartida(partida: Partida): ValidationResult {
        return when {
            partida.idEquipeA == partida.idEquipeB -> ValidationResult.Error("Não é possível criar uma partida com a mesma equipe")
            partida.idEquipeA <= 0 -> ValidationResult.Error("Equipe A inválida")
            partida.idEquipeB <= 0 -> ValidationResult.Error("Equipe B inválida")
            partida.setsVencidosA < 0 -> ValidationResult.Error("Sets vencidos pela equipe A não pode ser negativo")
            partida.setsVencidosB < 0 -> ValidationResult.Error("Sets vencidos pela equipe B não pode ser negativo")
            partida.setsVencidosA > Constants.SETS_PARA_VENCER_PARTIDA -> ValidationResult.Error("Sets vencidos pela equipe A não pode ser maior que ${Constants.SETS_PARA_VENCER_PARTIDA}")
            partida.setsVencidosB > Constants.SETS_PARA_VENCER_PARTIDA -> ValidationResult.Error("Sets vencidos pela equipe B não pode ser maior que ${Constants.SETS_PARA_VENCER_PARTIDA}")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Valida um set
     */
    fun validateSet(set: Set): ValidationResult {
        return when {
            set.idPartida <= 0 -> ValidationResult.Error("ID da partida inválido")
            set.pontuacaoA < 0 -> ValidationResult.Error("Pontuação da equipe A não pode ser negativa")
            set.pontuacaoB < 0 -> ValidationResult.Error("Pontuação da equipe B não pode ser negativa")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Valida se um set pode ser finalizado
     */
    fun validateSetFinalization(pontuacaoA: Int, pontuacaoB: Int): ValidationResult {
        val maxPontos = maxOf(pontuacaoA, pontuacaoB)
        val diferenca = kotlin.math.abs(pontuacaoA - pontuacaoB)
        
        return when {
            maxPontos < Constants.PONTOS_PARA_VENCER_SET -> ValidationResult.Error("Nenhuma equipe atingiu ${Constants.PONTOS_PARA_VENCER_SET} pontos")
            diferenca < Constants.DIFERENCA_MINIMA_PONTOS -> ValidationResult.Error("Diferença mínima de ${Constants.DIFERENCA_MINIMA_PONTOS} pontos não atingida")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Valida nome de jogador
     */
    fun validatePlayerName(nome: String): ValidationResult {
        return when {
            nome.isBlank() -> ValidationResult.Error("Nome do jogador não pode estar vazio")
            nome.length < Constants.TAMANHO_MINIMO_NOME -> ValidationResult.Error("Nome deve ter pelo menos ${Constants.TAMANHO_MINIMO_NOME} caracteres")
            nome.length > Constants.TAMANHO_MAXIMO_NOME -> ValidationResult.Error("Nome deve ter no máximo ${Constants.TAMANHO_MAXIMO_NOME} caracteres")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Resultado de uma validação
     */
    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Error(val message: String) : ValidationResult()
        
        val isSuccess: Boolean get() = this is Success
        val isError: Boolean get() = this is Error
    }
}
