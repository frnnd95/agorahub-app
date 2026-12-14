package br.edu.ifal.agorahub.ui.screen

import br.edu.ifal.agorahub.domain.CategoriaInteresse
import br.edu.ifal.agorahub.domain.Projeto

// D26: o estado do Hub de Projetos (o ExploreUiState da aula)
// O interesse escolhido no filtro não entra aqui: ele é só da tela
data class ProjetosUiState(
    val carregando: Boolean = true,
    val falhou: Boolean = false,
    val projetos: List<Projeto> = listOf(),
    val nomes: Map<String, String> = mapOf(),
    val meuUid: String? = null,
    val meusInteresses: List<String> = listOf(),
    val categorias: List<CategoriaInteresse> = listOf()
)
