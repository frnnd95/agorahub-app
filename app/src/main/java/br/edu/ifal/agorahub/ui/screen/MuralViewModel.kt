package br.edu.ifal.agorahub.ui.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.agorahub.data.OportunidadeDados
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MuralViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MuralUiState())
    val uiState get() = _uiState.asStateFlow()

    // Sem init: a tela chama sempre que a aba é aberta
    fun carregar() {
        viewModelScope.launch {
            try {
                val lista = OportunidadeDados().listarMural()
                _uiState.update { it.copy(carregando = false, falhou = false, oportunidades = lista) }
            } catch (e: Exception) {
                Log.e("CarregamentoMural", "Erro ao carregar o mural", e)
                _uiState.update { it.copy(carregando = false, falhou = true, oportunidades = emptyList()) }
            }
        }
    }
}