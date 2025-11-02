package com.example.voleiscore.data.repository

import android.content.Context
import com.example.voleiscore.data.model.Equipe
import com.example.voleiscore.data.storage.FileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

/**
 * Repositório responsável pelo gerenciamento de dados das equipes
 * Implementa operações CRUD usando arquivos de texto como persistência
 */
class EquipeRepository(context: Context) {
    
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
        val equipes = getAllEquipes()
        val maxId = equipes.maxOfOrNull { it.id } ?: 0L
        nextId.set(maxId + 1)
    }

    /**
     * Obtém todas as equipes cadastradas
     * @return Lista de equipes
     */
    fun getAllEquipes(): List<Equipe> {
        val lines = fileManager.readLines(FileManager.EQUIPES_FILE)
        return lines.mapNotNull { line ->
            try {
                Equipe.fromFileString(line)
            } catch (e: Exception) {
                null // Ignora linhas inválidas
            }
        }
    }

    /**
     * Busca uma equipe pelo ID
     * @param id ID da equipe
     * @return Equipe encontrada ou null
     */
    fun getEquipeById(id: Long): Equipe? {
        return getAllEquipes().find { it.id == id }
    }

    /**
     * Salva uma nova equipe
     * @param equipe Equipe para salvar (ID será gerado automaticamente)
     * @return Equipe salva com ID gerado
     */
    suspend fun saveEquipe(equipe: Equipe): Equipe = withContext(Dispatchers.IO) {
        val equipeComId = equipe.copy(id = nextId.getAndIncrement())
        val equipes = getAllEquipes().toMutableList()
        equipes.add(equipeComId)
        
        val lines = equipes.map { it.toFileString() }
        fileManager.writeLines(FileManager.EQUIPES_FILE, lines)
        
        equipeComId
    }

    /**
     * Atualiza uma equipe existente
     * @param equipe Equipe com dados atualizados
     * @return true se a equipe foi atualizada, false se não foi encontrada
     */
    suspend fun updateEquipe(equipe: Equipe): Boolean = withContext(Dispatchers.IO) {
        val equipes = getAllEquipes().toMutableList()
        val index = equipes.indexOfFirst { it.id == equipe.id }
        
        if (index != -1) {
            equipes[index] = equipe
            val lines = equipes.map { it.toFileString() }
            fileManager.writeLines(FileManager.EQUIPES_FILE, lines)
            true
        } else {
            false
        }
    }

    /**
     * Remove uma equipe pelo ID
     * @param id ID da equipe a ser removida
     * @return true se a equipe foi removida, false se não foi encontrada
     */
    suspend fun deleteEquipe(id: Long): Boolean = withContext(Dispatchers.IO) {
        val equipes = getAllEquipes().toMutableList()
        val removida = equipes.removeIf { it.id == id }
        
        if (removida) {
            val lines = equipes.map { it.toFileString() }
            fileManager.writeLines(FileManager.EQUIPES_FILE, lines)
        }
        
        removida
    }

    /**
     * Busca equipes pelo nome (busca parcial, case-insensitive)
     * @param nome Nome ou parte do nome para buscar
     * @return Lista de equipes que correspondem à busca
     */
    fun searchEquipesByNome(nome: String): List<Equipe> {
        return getAllEquipes().filter { 
            it.nome.contains(nome, ignoreCase = true) 
        }
    }

    /**
     * Verifica se uma equipe com o nome especificado já existe
     * @param nome Nome da equipe
     * @param excludeId ID a ser excluído da verificação (para updates)
     * @return true se já existe uma equipe com esse nome
     */
    fun existsEquipeWithNome(nome: String, excludeId: Long? = null): Boolean {
        return getAllEquipes().any { 
            it.nome.equals(nome, ignoreCase = true) && it.id != excludeId 
        }
    }
}
