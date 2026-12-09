package br.edu.ifal.agorahub.ui.screen

import br.edu.ifal.agorahub.domain.EventoCalendario

// D26: o estado da tela do Calendário (o ExploreUiState da aula)
// eventos fica null quando a leitura falha, como antes
data class CalendarioUiState(
    val carregando: Boolean = true,
    val eventos: List<EventoCalendario>? = null
)
