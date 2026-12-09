package br.edu.ifal.agorahub.ui.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.agorahub.data.CalendarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// D26: o ViewModel do Calendário (o ExploreViewModel da aula)
class CalendarioViewModel(private val repositorio: CalendarioRepository) : ViewModel() {

    // Só o ViewModel muda o estado; a tela só lê
    private val _uiState = MutableStateFlow(CalendarioUiState())
    val uiState: StateFlow<CalendarioUiState> = _uiState.asStateFlow()

    // Carrega uma vez, quando o ViewModel é criado; ao girar o celular, não carrega de novo
    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true) }
            try {
                val eventos = repositorio.listarEventos()
                _uiState.update { it.copy(carregando = false, eventos = eventos) }
            } catch (e: Exception) {
                Log.e("CarregamentoCalendario", "Erro ao carregar o calendário", e)
                _uiState.update { it.copy(carregando = false, eventos = null) }
            }
        }
    }
}

