package br.edu.ifal.agorahub.ui.screen

import br.edu.ifal.agorahub.domain.Oportunidade

// O que hoje fica nos remember da MuralScreen
data class MuralUiState(
    val carregando: Boolean = true,
    val falhou: Boolean = false,
    val oportunidades: List<Oportunidade> = emptyList()
)