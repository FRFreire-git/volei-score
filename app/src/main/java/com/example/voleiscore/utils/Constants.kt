package com.example.voleiscore.utils

/**
 * Constantes utilizadas no aplicativo Vôlei Score
 */
object Constants {
    
    // Constantes do jogo de vôlei
    const val PONTOS_PARA_VENCER_SET = 25
    const val DIFERENCA_MINIMA_PONTOS = 2
    const val SETS_PARA_VENCER_PARTIDA = 3
    const val MAXIMO_SETS_PARTIDA = 5
    
    // Constantes dos arquivos
    const val ARQUIVO_EQUIPES = "equipes.txt"
    const val ARQUIVO_PARTIDAS = "partidas.txt"
    const val ARQUIVO_SETS = "sets.txt"
    
    // Constantes de formatação
    const val FORMATO_DATA_ARQUIVO = "yyyy-MM-dd HH:mm:ss"
    const val FORMATO_DATA_EXIBICAO = "dd/MM/yyyy - HH:mm"
    
    // Constantes de validação
    const val TAMANHO_MINIMO_NOME = 2
    const val TAMANHO_MAXIMO_NOME = 50
    
    // Separadores para arquivos
    const val SEPARADOR_CAMPO = "|"
    const val SEPARADOR_JOGADOR = ","
    
    // Códigos de resultado
    const val RESULTADO_OK = 1
    const val RESULTADO_ERRO = -1
    const val RESULTADO_NAO_ENCONTRADO = 0
}
