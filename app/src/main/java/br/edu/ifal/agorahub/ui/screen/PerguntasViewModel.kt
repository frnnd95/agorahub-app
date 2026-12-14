package br.edu.ifal.agorahub.ui.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.agorahub.data.PerguntaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerguntasViewModel(
    private val perguntaRepository: PerguntaRepository
) : ViewModel() {

    // Só o ViewModel altera o estado; a tela apenas lê
    private val _uiState = MutableStateFlow(PerguntasUiState())
    val uiState get() = _uiState.asStateFlow()

    // Carrega uma vez, quando o ViewModel é criado
    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            try {
            val lista = pergun  taRepository.listarPerguntas()
                _uiState.update { it.copy(carregando = false, perguntas = lista) }
            } catch (e: Exception) {
                Log.e("Perguntas", "Erro ao carregar perguntas", e)
                _uiState.update { it.copy(carregando = false) }
            }
        }
    }
}