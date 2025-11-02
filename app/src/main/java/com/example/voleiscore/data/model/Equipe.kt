package com.example.voleiscore.data.model

/**
 * Modelo de dados para representar uma equipe de vôlei
 * @param id Identificador único da equipe
 * @param nome Nome da equipe
 * @param jogadores Lista opcional de jogadores da equipe
 */
data class Equipe(
    val id: Long = 0L,
    val nome: String,
    val jogadores: List<String> = emptyList()
) {
    /**
     * Serializa a equipe para formato de arquivo de texto
     * Formato: id|nome|jogador1,jogador2,jogador3
     */
    fun toFileString(): String {
        val jogadoresString = jogadores.joinToString(",")
        return "$id|$nome|$jogadoresString"
    }

    companion object {
        /**
         * Cria uma instância de Equipe a partir de uma linha do arquivo
         * @param line Linha no formato: id|nome|jogador1,jogador2,jogador3
         * @return Instância de Equipe
         */
        fun fromFileString(line: String): Equipe {
            val parts = line.split("|")
            if (parts.size < 2) throw IllegalArgumentException("Formato inválido de equipe: $line")
            
            val id = parts[0].toLongOrNull() ?: 0L
            val nome = parts[1]
            val jogadores = if (parts.size > 2 && parts[2].isNotBlank()) {
                parts[2].split(",").filter { it.isNotBlank() }
            } else {
                emptyList()
            }
            
            return Equipe(id, nome, jogadores)
        }
    }
}
