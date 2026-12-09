package br.edu.ifal.agorahub.ui.screen

import br.edu.ifal.agorahub.domain.Perfil

// D26: o estado da tela do Perfil
data class PerfilUiState(
    val carregando: Boolean = true,
    val perfil: Perfil? = null,
    val pendentes: Int = 0
)
