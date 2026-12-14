package br.edu.ifal.agorahub.ui.screen

import br.edu.ifal.agorahub.domain.Pergunta

// O que hoje fica nos remember da PerguntasScreen
data class PerguntasUiState(
    val carregando: Boolean = true,
    // null quando a leitura falha
    val perguntas: List<Pergunta>? = null
)