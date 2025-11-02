package com.example.voleiscore.utils

import java.text.SimpleDateFormat
import java.util.*

/**
 * Utilitários para formatação de dados no aplicativo
 */
object DateUtils {
    
    private val formatoArquivo = SimpleDateFormat(Constants.FORMATO_DATA_ARQUIVO, Locale.getDefault())
    private val formatoExibicao = SimpleDateFormat(Constants.FORMATO_DATA_EXIBICAO, Locale.getDefault())
    
    /**
     * Converte uma data para string no formato de arquivo
     */
    fun dateToFileString(date: Date): String {
        return formatoArquivo.format(date)
    }
    
    /**
     * Converte uma string do arquivo para Date
     */
    fun fileStringToDate(dateString: String): Date {
        return try {
            formatoArquivo.parse(dateString) ?: Date()
        } catch (e: Exception) {
            Date()
        }
    }
    
    /**
     * Converte uma data para string de exibição
     */
    fun dateToDisplayString(date: Date): String {
        return formatoExibicao.format(date)
    }
    
    /**
     * Obtém a data atual
     */
    fun getCurrentDate(): Date = Date()
    
    /**
     * Verifica se uma data é de hoje
     */
    fun isToday(date: Date): Boolean {
        val hoje = Calendar.getInstance()
        val dataCheck = Calendar.getInstance().apply { time = date }
        
        return hoje.get(Calendar.YEAR) == dataCheck.get(Calendar.YEAR) &&
                hoje.get(Calendar.DAY_OF_YEAR) == dataCheck.get(Calendar.DAY_OF_YEAR)
    }
    
    /**
     * Obtém o tempo relativo (ex: "há 2 horas")
     */
    fun getRelativeTime(date: Date): String {
        val agora = System.currentTimeMillis()
        val tempo = date.time
        val diferenca = agora - tempo
        
        return when {
            diferenca < 60_000 -> "Agora mesmo"
            diferenca < 3600_000 -> "${diferenca / 60_000} min atrás"
            diferenca < 86400_000 -> "${diferenca / 3600_000}h atrás"
            diferenca < 604800_000 -> "${diferenca / 86400_000} dias atrás"
            else -> dateToDisplayString(date)
        }
    }
}
