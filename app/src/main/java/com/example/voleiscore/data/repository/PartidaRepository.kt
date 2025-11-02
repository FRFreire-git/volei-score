package com.example.voleiscore.data.repository

import android.content.Context
import com.example.voleiscore.data.model.Partida
import com.example.voleiscore.data.storage.FileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

/**
 * Repositório responsável pelo gerenciamento de dados das partidas
 * Implementa operações CRUD usando arquivos de texto como persistência
 */
class PartidaRepository(context: Context) {
    
    private val fileManager = FileManager(context)
    private val nextId = AtomicLong(1)

    init {
        // Inicializa o próximo ID baseado nos dados existentes
        initializeNextId()
    }

    /**
     * Inicializa o contador de IDs baseado nos dados existentes
     */
    private fun initializeNextId() {
        val partidas = getAllPartidas()
        val maxId = partidas.maxOfOrNull { it.id } ?: 0L
        nextId.set(maxId + 1)
    }

    /**
     * Obtém todas as partidas cadastradas
     * @return Lista de partidas
     */
    fun getAllPartidas(): List<Partida> {
        val lines = fileManager.readLines(FileManager.PARTIDAS_FILE)
        return lines.mapNotNull { line ->
            try {
                Partida.fromFileString(line)
            } catch (e: Exception) {
                null // Ignora linhas inválidas
            }
        }
    }

    /**
     * Busca uma partida pelo ID
     * @param id ID da partida
     * @return Partida encontrada ou null
     */
    fun getPartidaById(id: Long): Partida? {
        return getAllPartidas().find { it.id == id }
    }

    /**
     * Salva uma nova partida
     * @param partida Partida para salvar (ID será gerado automaticamente)
     * @return Partida salva com ID gerado
     */
    suspend fun savePartida(partida: Partida): Partida = withContext(Dispatchers.IO) {
        val partidaComId = partida.copy(id = nextId.getAndIncrement())
        val partidas = getAllPartidas().toMutableList()
        partidas.add(partidaComId)
        
        val lines = partidas.map { it.toFileString() }
        fileManager.writeLines(FileManager.PARTIDAS_FILE, lines)
        
        partidaComId
    }

    /**
     * Atualiza uma partida existente
     * @param partida Partida com dados atualizados
     * @return true se a partida foi atualizada, false se não foi encontrada
     */
    suspend fun updatePartida(partida: Partida): Boolean = withContext(Dispatchers.IO) {
        val partidas = getAllPartidas().toMutableList()
        val index = partidas.indexOfFirst { it.id == partida.id }
        
        if (index != -1) {
            partidas[index] = partida
            val lines = partidas.map { it.toFileString() }
            fileManager.writeLines(FileManager.PARTIDAS_FILE, lines)
            true
        } else {
            false
        }
    }

    /**
     * Remove uma partida pelo ID
     * @param id ID da partida a ser removida
     * @return true se a partida foi removida, false se não foi encontrada
     */
    suspend fun deletePartida(id: Long): Boolean = withContext(Dispatchers.IO) {
        val partidas = getAllPartidas().toMutableList()
        val removida = partidas.removeIf { it.id == id }
        
        if (removida) {
            val lines = partidas.map { it.toFileString() }
            fileManager.writeLines(FileManager.PARTIDAS_FILE, lines)
        }
        
        removida
    }

    /**
     * Obtém partidas por equipe
     * @param idEquipe ID da equipe
     * @return Lista de partidas onde a equipe participou
     */
    fun getPartidasByEquipe(idEquipe: Long): List<Partida> {
        return getAllPartidas().filter { 
            it.idEquipeA == idEquipe || it.idEquipeB == idEquipe 
        }
    }

    /**
     * Obtém partidas finalizadas ordenadas por data (mais recentes primeiro)
     * @return Lista de partidas finalizadas
     */
    fun getPartidasFinalizadas(): List<Partida> {
        return getAllPartidas()
            .filter { it.isPartidaFinalizada() }
            .sortedByDescending { it.data }
    }

    /**
     * Obtém partidas em andamento
     * @return Lista de partidas não finalizadas
     */
    fun getPartidasEmAndamento(): List<Partida> {
        return getAllPartidas()
            .filter { !it.isPartidaFinalizada() }
            .sortedByDescending { it.data }
    }

    /**
     * Atualiza o resultado de sets de uma partida
     * @param partidaId ID da partida
     * @param setsVencidosA Sets vencidos pela equipe A
     * @param setsVencidosB Sets vencidos pela equipe B
     * @return true se a partida foi atualizada
     */
    suspend fun updateResultadoSets(
        partidaId: Long, 
        setsVencidosA: Int, 
        setsVencidosB: Int
    ): Boolean = withContext(Dispatchers.IO) {
        val partida = getPartidaById(partidaId) ?: return@withContext false
        val partidaAtualizada = partida.copy(
            setsVencidosA = setsVencidosA,
            setsVencidosB = setsVencidosB
        )
        updatePartida(partidaAtualizada)
    }
}
