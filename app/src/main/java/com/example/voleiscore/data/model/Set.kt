package com.example.voleiscore.data.model

/**
 * Modelo de dados para representar um set em uma partida de vôlei
 * @param id Identificador único do set
 * @param idPartida Identificador da partida à qual pertence este set
 * @param pontuacaoA Pontuação da equipe A neste set
 * @param pontuacaoB Pontuação da equipe B neste set
 * @param vencedor ID da equipe vencedora (null se o set ainda não terminou)
 */
data class Set(
    val id: Long = 0L,
    val idPartida: Long,
    val pontuacaoA: Int = 0,
    val pontuacaoB: Int = 0,
    val vencedor: Long? = null
) {
    /**
     * Verifica se o set está finalizado
     * Set termina quando uma equipe atinge 25 pontos com diferença mínima de 2
     */
    fun isSetFinalizado(): Boolean {
        val maxPontos = maxOf(pontuacaoA, pontuacaoB)
        val diferenca = kotlin.math.abs(pontuacaoA - pontuacaoB)
        return maxPontos >= com.example.voleiscore.utils.Constants.PONTOS_PARA_VENCER_SET && 
               diferenca >= com.example.voleiscore.utils.Constants.DIFERENCA_MINIMA_PONTOS
    }

    /**
     * Retorna o ID da equipe vencedora do set (se finalizado)
     */
    fun calcularVencedor(idEquipeA: Long, idEquipeB: Long): Long? {
        return if (isSetFinalizado()) {
            if (pontuacaoA > pontuacaoB) idEquipeA else idEquipeB
        } else null
    }

    /**
     * Serializa o set para formato de arquivo de texto
     * Formato: id|idPartida|pontuacaoA|pontuacaoB|vencedor
     */
    fun toFileString(): String {
        return "$id|$idPartida|$pontuacaoA|$pontuacaoB|${vencedor ?: ""}"
    }

    companion object {
        /**
         * Cria uma instância de Set a partir de uma linha do arquivo
         * @param line Linha no formato: id|idPartida|pontuacaoA|pontuacaoB|vencedor
         * @return Instância de Set
         */
        fun fromFileString(line: String): Set {
            val parts = line.split("|")
            if (parts.size < 4) throw IllegalArgumentException("Formato inválido de set: $line")
            
            val id = parts[0].toLongOrNull() ?: 0L
            val idPartida = parts[1].toLongOrNull() ?: 0L
            val pontuacaoA = parts[2].toIntOrNull() ?: 0
            val pontuacaoB = parts[3].toIntOrNull() ?: 0
            val vencedor = if (parts.size > 4 && parts[4].isNotBlank()) parts[4].toLongOrNull() else null
            
            return Set(id, idPartida, pontuacaoA, pontuacaoB, vencedor)
        }
    }
}
