package br.edu.ifal.agorahub.ui.screen

import br.edu.ifal.agorahub.domain.Integrante

// D26: o estado da tela da Equipe (o ExploreUiState da aula)
data class EquipeUiState(
    val carregando: Boolean = true,
    val falhou: Boolean = false,
    val integrantes: List<Integrante> = listOf()
)
