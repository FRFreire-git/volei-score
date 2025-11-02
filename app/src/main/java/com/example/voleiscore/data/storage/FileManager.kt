package com.example.voleiscore.data.storage

import android.content.Context
import java.io.File
import java.io.IOException

/**
 * Classe responsável pelo gerenciamento de arquivos de texto para persistência de dados
 * Fornece métodos básicos para leitura e escrita de arquivos no armazenamento interno
 */
class FileManager(private val context: Context) {
    
    companion object {
        const val EQUIPES_FILE = "equipes.txt"
        const val PARTIDAS_FILE = "partidas.txt"
        const val SETS_FILE = "sets.txt"
    }

    /**
     * Lê todas as linhas de um arquivo
     * @param fileName Nome do arquivo
     * @return Lista de linhas do arquivo
     */
    fun readLines(fileName: String): List<String> {
        return try {
            val file = File(context.filesDir, fileName)
            if (file.exists()) {
                file.bufferedReader().use { reader ->
                    reader.readLines()
                }
            } else {
                emptyList()
            }
        } catch (e: IOException) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Escreve linhas em um arquivo (sobrescreve o conteúdo existente)
     * @param fileName Nome do arquivo
     * @param lines Lista de linhas para escrever
     */
    fun writeLines(fileName: String, lines: List<String>) {
        try {
            val file = File(context.filesDir, fileName)
            file.bufferedWriter().use { writer ->
                lines.forEach { line ->
                    writer.write(line)
                    writer.newLine()
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    /**
     * Adiciona uma linha ao final de um arquivo
     * @param fileName Nome do arquivo
     * @param line Linha para adicionar
     */
    fun appendLine(fileName: String, line: String) {
        try {
            val file = File(context.filesDir, fileName)
            file.appendText(line + System.lineSeparator())
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
    
    /**
     * Cria um backup dos dados
     * @return true se o backup foi criado com sucesso
     */
    fun createBackup(): Boolean {
        return try {
            val timestamp = System.currentTimeMillis()
            copyFile(EQUIPES_FILE, "backup_${timestamp}_$EQUIPES_FILE")
            copyFile(PARTIDAS_FILE, "backup_${timestamp}_$PARTIDAS_FILE")
            copyFile(SETS_FILE, "backup_${timestamp}_$SETS_FILE")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Copia um arquivo
     */
    private fun copyFile(sourceFileName: String, destFileName: String) {
        val sourceFile = File(context.filesDir, sourceFileName)
        val destFile = File(context.filesDir, destFileName)
        
        if (sourceFile.exists()) {
            sourceFile.copyTo(destFile, overwrite = true)
        }
    }

    /**
     * Verifica se um arquivo existe
     * @param fileName Nome do arquivo
     * @return true se o arquivo existe, false caso contrário
     */
    fun fileExists(fileName: String): Boolean {
        val file = File(context.filesDir, fileName)
        return file.exists()
    }

    /**
     * Deleta um arquivo
     * @param fileName Nome do arquivo
     * @return true se o arquivo foi deletado com sucesso, false caso contrário
     */
    fun deleteFile(fileName: String): Boolean {
        return try {
            val file = File(context.filesDir, fileName)
            file.delete()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Obtém o caminho completo de um arquivo
     * @param fileName Nome do arquivo
     * @return Caminho completo do arquivo
     */
    fun getFilePath(fileName: String): String {
        return File(context.filesDir, fileName).absolutePath
    }
}
