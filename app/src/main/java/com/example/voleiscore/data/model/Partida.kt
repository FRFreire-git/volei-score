package com.example.voleiscore.data.model

import java.text.SimpleDateFormat
import java.util.*

/**
 * Modelo de dados para representar uma partida de vôlei
 * @param id Identificador único da partida
 * @param idEquipeA ID da primeira equipe
 * @param idEquipeB ID da segunda equipe
 * @param data Data e hora da partida
 * @param setsVencidosA Número de sets vencidos pela equipe A
 * @param setsVencidosB Número de sets vencidos pela equipe B
 */
data class Partida(
    val id: Long = 0L,
    val idEquipeA: Long,
    val idEquipeB: Long,
    val data: Date = Date(),
    val setsVencidosA: Int = 0,
    val setsVencidosB: Int = 0
) {
    /**
     * Verifica se a partida está finalizada
     * Partida termina quando uma equipe vence 3 sets (melhor de 5)
     */
    fun isPartidaFinalizada(): Boolean {
        return setsVencidosA == com.example.voleiscore.utils.Constants.SETS_PARA_VENCER_PARTIDA || 
               setsVencidosB == com.example.voleiscore.utils.Constants.SETS_PARA_VENCER_PARTIDA
    }

    /**
     * Retorna o ID da equipe vencedora da partida (se finalizada)
     */
    fun getVencedor(): Long? {
        return if (isPartidaFinalizada()) {
            if (setsVencidosA > setsVencidosB) idEquipeA else idEquipeB
        } else null
    }

    /**
     * Serializa a partida para formato de arquivo de texto
     * Formato: id|idEquipeA|idEquipeB|data|setsVencidosA|setsVencidosB
     */
    fun toFileString(): String {
        val dataString = com.example.voleiscore.utils.DateUtils.dateToFileString(data)
        return "$id|$idEquipeA|$idEquipeB|$dataString|$setsVencidosA|$setsVencidosB"
    }

    companion object {
        /**
         * Cria uma instância de Partida a partir de uma linha do arquivo
         * @param line Linha no formato: id|idEquipeA|idEquipeB|data|setsVencidosA|setsVencidosB
         * @return Instância de Partida
         */
        fun fromFileString(line: String): Partida {
            val parts = line.split("|")
            if (parts.size < 6) throw IllegalArgumentException("Formato inválido de partida: $line")
            
            val id = parts[0].toLongOrNull() ?: 0L
            val idEquipeA = parts[1].toLongOrNull() ?: 0L
            val idEquipeB = parts[2].toLongOrNull() ?: 0L
            
            val data = com.example.voleiscore.utils.DateUtils.fileStringToDate(parts[3])
            
            val setsVencidosA = parts[4].toIntOrNull() ?: 0
            val setsVencidosB = parts[5].toIntOrNull() ?: 0
            
            return Partida(id, idEquipeA, idEquipeB, data, setsVencidosA, setsVencidosB)
        }
    }
}
