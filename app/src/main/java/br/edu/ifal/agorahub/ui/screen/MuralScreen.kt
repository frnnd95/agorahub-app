package br.edu.ifal.agorahub.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import br.edu.ifal.agorahub.ui.theme.AgoraHubTheme
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import br.edu.ifal.agorahub.ui.components.CardOportunidade
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import br.edu.ifal.agorahub.data.oportunidadesExemplo
import br.edu.ifal.agorahub.domain.Oportunidade
import java.time.LocalDate
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

@Composable
fun MuralScreen(
    navController: NavController,
    viewModel: MuralViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    // Relê o Mural sempre que a tela entra
    LaunchedEffect(Unit) {
        viewModel.carregar()
    }
    MuralConteudo(
        uiState.carregando,
        uiState.falhou,
        uiState.oportunidades,
        navController,
        modifier
    )
}

@Composable
private fun MuralConteudo(
    carregando: Boolean,
    falhou: Boolean,
    oportunidades: List<Oportunidade>,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Mural de Oportunidades",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(16.dp)
                .semantics { heading() }
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            if (carregando) {
                item {
                    Text(
                        text = "Carregando oportunidades...",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (falhou) {
                item {
                    Text(
                        text = "Não foi possível carregar as oportunidades. Confira a conexão com a internet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (oportunidades.isEmpty()) {
                item {
                    Text(
                        text = "Nenhuma oportunidade aberta no momento.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            items(oportunidades) { oportunidade ->
                CardOportunidade(oportunidade, navController)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MuralScreenPreview() {
    AgoraHubTheme {
        MuralConteudo(
            carregando = false,
            falhou = false,
            oportunidades = oportunidadesExemplo.filter { it.prazo >= LocalDate.now() },
            navController = rememberNavController()
        )
    }
}
