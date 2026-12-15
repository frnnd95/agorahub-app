package br.edu.ifal.agorahub.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.edu.ifal.agorahub.ui.theme.AgoraHubTheme
import br.edu.ifal.agorahub.domain.Pergunta
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics


@Composable
fun PerguntasScreen(viewModel: PerguntasViewModel, modifier: Modifier = Modifier) {
    // A tela só lê o estado; quem carrega é o ViewModel
    val uiState by viewModel.uiState.collectAsState()
    PerguntasConteudo(uiState.carregando, uiState.perguntas, modifier)
}

@Composable
private fun PerguntasConteudo(
    carregando: Boolean,
    perguntas: List<Pergunta>?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Perguntas frequentes",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }
        )
        val lista = perguntas
        if (carregando) {
            Text(text = "Carregando perguntas...", style = MaterialTheme.typography.bodyLarge)
        } else if (lista == null) {
            Text(
                text = "Não foi possível carregar as perguntas. Confira a conexão com a internet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        } else if (lista.isEmpty()) {
            Text(text = "Ainda não há perguntas frequentes.", style = MaterialTheme.typography.bodyLarge)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(lista) { item ->
                    // Pergunta antes da resposta: o TalkBack lê nesta ordem
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = item.pergunta, style = MaterialTheme.typography.titleMedium)
                        Text(text = item.resposta, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PerguntasScreenPreview() {
    AgoraHubTheme {
        PerguntasConteudo(carregando = true, perguntas = null)
    }
}