package br.edu.ifal.agorahub.ui.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.agorahub.data.ContaDados
import br.edu.ifal.agorahub.data.PerfilDados
import br.edu.ifal.agorahub.data.SolicitacaoDados
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// D26: o ViewModel do Perfil; sem init, porque a tela pede para carregar sempre que aparece
class PerfilViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    // O que antes ficava no LaunchedEffect da tela
    fun carregar() {
        viewModelScope.launch {
            try {
                val perfil = PerfilDados().buscarPerfil()
                _uiState.update { it.copy(perfil = perfil) }
            } catch (e: Exception) {
                Log.e("CarregamentoPerfil", "Erro ao carregar perfil", e)
            }
            _uiState.update { it.copy(carregando = false) }
            // RF20: quantas solicitações recebidas estão pendentes
            try {
                val pendentes = SolicitacaoDados().listarRecebidas().count { it.status == "Pendente" }
                _uiState.update { it.copy(pendentes = pendentes) }
            } catch (e: Exception) {
                Log.e("CarregamentoPerfil", "Erro ao contar as solicitações pendentes", e)
            }
        }
    }

    // Sai da conta; quem navega para a abertura é a tela
    fun sair() {
        ContaDados().sair()
    }
}
