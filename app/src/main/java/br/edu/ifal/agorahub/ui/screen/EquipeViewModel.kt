package br.edu.ifal.agorahub.ui.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.agorahub.data.EquipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// D26: o ViewModel da Equipe (o ExploreViewModel da aula)
class EquipeViewModel(private val repositorio: EquipeRepository) : ViewModel() {

    // Só o ViewModel muda o estado; a tela só lê
    private val _uiState = MutableStateFlow(EquipeUiState())
    val uiState: StateFlow<EquipeUiState> = _uiState.asStateFlow()

    // Carrega uma vez, quando o ViewModel é criado; ao girar o celular, não carrega de novo
    init {
        carregar()
    }

    // O que antes ficava no LaunchedEffect da tela
    fun carregar() {
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true, falhou = false) }
            try {
                val integrantes = repositorio.listarIntegrantes()
                _uiState.update { it.copy(carregando = false, integrantes = integrantes) }
            } catch (e: Exception) {
                Log.e("CarregamentoEquipe", "Erro ao carregar a equipe", e)
                _uiState.update { it.copy(carregando = false, falhou = true) }
            }
        }
    }
}
