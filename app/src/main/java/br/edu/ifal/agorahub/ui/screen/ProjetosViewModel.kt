package br.edu.ifal.agorahub.ui.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.agorahub.data.ContaDados
import br.edu.ifal.agorahub.data.InteresseDados
import br.edu.ifal.agorahub.data.PerfilDados
import br.edu.ifal.agorahub.data.ProjetoDados
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// D26: o ViewModel do Hub de Projetos; sem init, porque a tela pede para carregar sempre que a aba abre
class ProjetosViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProjetosUiState())
    val uiState: StateFlow<ProjetosUiState> = _uiState.asStateFlow()

    // O que antes ficava no LaunchedEffect da tela
    fun carregar() {
        // RF15: a lista fixa de interesses do filtro (RN08)
        _uiState.update { it.copy(categorias = InteresseDados().listarCategorias()) }
        viewModelScope.launch {
            try {
                val lista = ProjetoDados().listarHub()
                // O nome de cada responsável
                val encontrados = mutableMapOf<String, String>()
                for (uid in lista.map { it.responsavel }.distinct()) {
                    val nome = PerfilDados().buscarPerfilDe(uid)?.nome
                    if (nome != null) {
                        encontrados[uid] = nome
                    }
                }
                val meuUid = ContaDados().uidAtual()
                val meusInteresses = PerfilDados().buscarPerfil()?.interesses ?: listOf()
                _uiState.update {
                    it.copy(
                        carregando = false,
                        falhou = false,
                        projetos = lista,
                        nomes = encontrados,
                        meuUid = meuUid,
                        meusInteresses = meusInteresses
                    )
                }
            } catch (e: Exception) {
                Log.e("CarregamentoProjetos", "Erro ao carregar projetos", e)
                _uiState.update { it.copy(carregando = false, falhou = true) }
            }
        }
    }
}
