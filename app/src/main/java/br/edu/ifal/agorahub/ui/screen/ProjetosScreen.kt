package br.edu.ifal.agorahub.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import br.edu.ifal.agorahub.data.projetosExemplo
import br.edu.ifal.agorahub.domain.Projeto
import br.edu.ifal.agorahub.ui.components.CardProjeto
import br.edu.ifal.agorahub.ui.theme.AgoraHubTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import br.edu.ifal.agorahub.domain.CategoriaInteresse
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Column


// D26: a tela só lê o estado do ViewModel; quem busca os projetos é o ProjetosViewModel
@Composable
fun ProjetosScreen(navController: NavController, viewModel: ProjetosViewModel, modifier: Modifier = Modifier) {
    val estado by viewModel.uiState.collectAsState()

    // Continua aqui para recarregar sempre que a aba abre; quem busca é o ViewModel
    LaunchedEffect(Unit) {
        viewModel.carregar()
    }
    ProjetosConteudo(
        estado.carregando, estado.falhou, estado.projetos, estado.nomes, estado.meuUid,
        estado.meusInteresses, estado.categorias, navController, modifier
    )
}
@Composable
private fun ProjetosConteudo(
    carregando: Boolean,
    falhou: Boolean,
    projetos: List<Projeto>,
    nomes: Map<String, String>,
    meuUid: String?,
    meusInteresses: List<String>,
    categorias: List<CategoriaInteresse>,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    // RF15: interesse escolhido no filtro; "Todos" mostra a lista inteira
    var escolhido by remember { mutableStateOf("Todos") }
    // RF15: com "Todos", a lista fica igual; senão, só os projetos com o interesse
    val filtrados = if (escolhido == "Todos") {
        projetos
    } else {
        projetos.filter { escolhido in it.interesses }
    }
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Hub de Projetos",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(16.dp)
                .semantics { heading() }
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            item {
                // RF13: abre o formulário de novo projeto
                Button(
                    onClick = { navController.navigate("novo-projeto") },
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Novo projeto")
                }
            }
            item {
                // RF15: filtro por interesse
                FiltroInteresse(
                    meusInteresses = meusInteresses,
                    categorias = categorias,
                    escolhido = escolhido,
                    aoEscolher = { escolhido = it },
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            if (carregando) {
                item {
                    Text(
                        text = "Carregando projetos...",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (falhou) {
                item {
                    Text(
                        text = "Não foi possível carregar os projetos. Confira a conexão com a internet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (projetos.isEmpty()) {
                item {
                    Text(
                        text = "Nenhum projeto com vagas no momento.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (filtrados.isEmpty()) {
                item {
                    Text(
                        text = "Nenhum projeto com esse interesse no momento.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            items(filtrados, key = { it.id }) { projeto ->
                CardProjeto(
                    projeto = projeto,
                    nomeResponsavel = nomes[projeto.responsavel],
                    seuProjeto = projeto.responsavel == meuUid,
                    meusInteresses = meusInteresses,
                    navController = navController
                )
            }
        }
    }
}

// RF15: opções do filtro
@Composable
private fun FiltroInteresse(
    meusInteresses: List<String>,
    categorias: List<CategoriaInteresse>,
    escolhido: String,
    aoEscolher: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // "Todos", os interesses do perfil e depois os outros, na ordem da seção 6.2.7
    var opcoes = listOf("Todos") + meusInteresses
    categorias.forEach { categoria ->
        categoria.interesses.forEach { interesse ->
            if (!meusInteresses.contains(interesse)) {
                opcoes = opcoes + interesse
            }
        }
    }
    // Uma linha só, que rola para o lado (os do perfil logo depois de "Todos")
    LazyRow(
        modifier = modifier.selectableGroup(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(opcoes) { opcao ->
            val marcado = opcao == escolhido
            FilterChip(
                selected = marcado,
                onClick = { aoEscolher(opcao) },
                label = { Text(opcao) },
                leadingIcon = if (marcado) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProjetosScreenPreview() {
    AgoraHubTheme {
        ProjetosConteudo(
            carregando = false,
            falhou = false,
            projetos = projetosExemplo,
            nomes = mapOf("uid-exemplo-1" to "Marina Coutinho", "uid-exemplo-2" to "Pedro Henrique"),
            meuUid = "uid-exemplo-1",
            meusInteresses = listOf("Mobile", "Banco de Dados"),
            // Dados de teste
            categorias = listOf(
                CategoriaInteresse("Desenvolvimento", listOf("Mobile", "Web")),
                CategoriaInteresse("Dados e IA", listOf("Banco de Dados"))
            ),
            navController = rememberNavController()
        )
    }
}