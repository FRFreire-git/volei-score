package com.example.voleiscore.data.repository

import android.content.Context
import com.example.voleiscore.data.model.Set
import com.example.voleiscore.data.storage.FileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

/**
 * Repositório responsável pelo gerenciamento de dados dos sets
 * Implementa operações CRUD usando arquivos de texto como persistência
 */
class SetRepository(context: Context) {
    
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
        val sets = getAllSets()
        val maxId = sets.maxOfOrNull { it.id } ?: 0L
        nextId.set(maxId + 1)
    }

    /**
     * Obtém todos os sets cadastrados
     * @return Lista de sets
     */
    fun getAllSets(): List<Set> {
        val lines = fileManager.readLines(FileManager.SETS_FILE)
        return lines.mapNotNull { line ->
            try {
                Set.fromFileString(line)
            } catch (e: Exception) {
                null // Ignora linhas inválidas
            }
        }
    }

    /**
     * Busca um set pelo ID
     * @param id ID do set
     * @return Set encontrado ou null
     */
    fun getSetById(id: Long): Set? {
        return getAllSets().find { it.id == id }
    }

    /**
     * Obtém todos os sets de uma partida específica
     * @param idPartida ID da partida
     * @return Lista de sets da partida ordenados por ID
     */
    fun getSetsByPartida(idPartida: Long): List<Set> {
        return getAllSets()
            .filter { it.idPartida == idPartida }
            .sortedBy { it.id }
    }

    /**
     * Salva um novo set
     * @param set Set para salvar (ID será gerado automaticamente)
     * @return Set salvo com ID gerado
     */
    suspend fun saveSet(set: Set): Set = withContext(Dispatchers.IO) {
        val setComId = set.copy(id = nextId.getAndIncrement())
        val sets = getAllSets().toMutableList()
        sets.add(setComId)
        
        val lines = sets.map { it.toFileString() }
        fileManager.writeLines(FileManager.SETS_FILE, lines)
        
        setComId
    }

    /**
     * Atualiza um set existente
     * @param set Set com dados atualizados
     * @return true se o set foi atualizado, false se não foi encontrado
     */
    suspend fun updateSet(set: Set): Boolean = withContext(Dispatchers.IO) {
        val sets = getAllSets().toMutableList()
        val index = sets.indexOfFirst { it.id == set.id }
        
        if (index != -1) {
            sets[index] = set
            val lines = sets.map { it.toFileString() }
            fileManager.writeLines(FileManager.SETS_FILE, lines)
            true
        } else {
            false
        }
    }

    /**
     * Remove um set pelo ID
     * @param id ID do set a ser removido
     * @return true se o set foi removido, false se não foi encontrado
     */
    suspend fun deleteSet(id: Long): Boolean = withContext(Dispatchers.IO) {
        val sets = getAllSets().toMutableList()
        val removido = sets.removeIf { it.id == id }
        
        if (removido) {
            val lines = sets.map { it.toFileString() }
            fileManager.writeLines(FileManager.SETS_FILE, lines)
        }
        
        removido
    }

    /**
     * Remove todos os sets de uma partida
     * @param idPartida ID da partida
     * @return Número de sets removidos
     */
    suspend fun deleteSetsByPartida(idPartida: Long): Int = withContext(Dispatchers.IO) {
        val sets = getAllSets().toMutableList()
        val setsToRemove = sets.filter { it.idPartida == idPartida }
        val removidos = sets.removeAll(setsToRemove)
        
        if (removidos) {
            val lines = sets.map { it.toFileString() }
            fileManager.writeLines(FileManager.SETS_FILE, lines)
        }
        
        setsToRemove.size
    }

    /**
     * Obtém o set atual (em andamento) de uma partida
     * @param idPartida ID da partida
     * @return Set atual ou null se todos os sets estão finalizados
     */
    fun getSetAtual(idPartida: Long): Set? {
        return getSetsByPartida(idPartida)
            .lastOrNull { !it.isSetFinalizado() }
    }

    /**
     * Cria um novo set para uma partida
     * @param idPartida ID da partida
     * @return Novo set criado
     */
    suspend fun criarNovoSet(idPartida: Long): Set {
        val novoSet = Set(
            idPartida = idPartida,
            pontuacaoA = 0,
            pontuacaoB = 0
        )
        return saveSet(novoSet)
    }

    /**
     * Atualiza a pontuação de um set
     * @param setId ID do set
     * @param pontuacaoA Nova pontuação da equipe A
     * @param pontuacaoB Nova pontuação da equipe B
     * @param vencedor ID da equipe vencedora (se o set finalizou)
     * @return true se o set foi atualizado
     */
    suspend fun atualizarPontuacao(
        setId: Long,
        pontuacaoA: Int,
        pontuacaoB: Int,
        vencedor: Long? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val set = getSetById(setId) ?: return@withContext false
        val setAtualizado = set.copy(
            pontuacaoA = pontuacaoA,
            pontuacaoB = pontuacaoB,
            vencedor = vencedor
        )
        updateSet(setAtualizado)
    }

    /**
     * Conta quantos sets uma equipe venceu em uma partida
     * @param idPartida ID da partida
     * @param idEquipe ID da equipe
     * @return Número de sets vencidos
     */
    fun contarSetsVencidos(idPartida: Long, idEquipe: Long): Int {
        return getSetsByPartida(idPartida)
            .count { it.vencedor == idEquipe }
    }
}
