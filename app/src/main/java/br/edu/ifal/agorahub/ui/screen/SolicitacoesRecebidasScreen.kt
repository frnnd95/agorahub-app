package br.edu.ifal.agorahub.ui.screen

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import br.edu.ifal.agorahub.data.PerfilDados
import br.edu.ifal.agorahub.data.ProjetoDados
import br.edu.ifal.agorahub.data.SolicitacaoDados
import br.edu.ifal.agorahub.data.projetosExemplo
import br.edu.ifal.agorahub.data.solicitacoesExemplo
import br.edu.ifal.agorahub.data.solicitantesExemplo
import br.edu.ifal.agorahub.domain.Perfil
import br.edu.ifal.agorahub.domain.Solicitacao
import br.edu.ifal.agorahub.ui.components.CartaoPerfil
import br.edu.ifal.agorahub.ui.components.Selo
import br.edu.ifal.agorahub.ui.theme.AgoraHubTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton


// RF23: com o projeto, a tela abre filtrada por ele
@Composable
fun SolicitacoesRecebidasScreen(
    navController: NavController,
    projeto: String? = null,
    modifier: Modifier = Modifier
) {
    var carregando by remember { mutableStateOf(true) }
    var falhou by remember { mutableStateOf(false) }
    var solicitacoes by remember { mutableStateOf(listOf<Solicitacao>()) }
    var perfis by remember { mutableStateOf(mapOf<String, Perfil>()) }
    var titulos by remember { mutableStateOf(mapOf<String, String>()) }
    var emails by remember { mutableStateOf(mapOf<String, String>()) }
    var falhasEmail by remember { mutableStateOf(setOf<String>()) }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var recarregar by remember { mutableStateOf(0) }
    var filtro by remember { mutableStateOf(projeto) }
    val escopo = rememberCoroutineScope()
    // #128: true enquanto o aceite grava; desliga o Aceitar
    var aceitando by remember { mutableStateOf(false) }

    // Roda ao abrir e de novo sempre que "recarregar" muda
    LaunchedEffect(recarregar) {
        try {
            val lista = SolicitacaoDados().listarRecebidas()
            val perfisEncontrados = mutableMapOf<String, Perfil>()
            for (uid in lista.map { it.solicitante }.distinct()) {
                val perfil = PerfilDados().buscarPerfilDe(uid)
                if (perfil != null) {
                    perfisEncontrados[uid] = perfil
                }
            }
            val titulosEncontrados = mutableMapOf<String, String>()
            for (id in lista.map { it.projeto }.distinct()) {
                val projeto = ProjetoDados().buscarPorId(id)
                if (projeto != null) {
                    titulosEncontrados[id] = projeto.titulo
                }
            }
            // RF23: só as Aceitas têm o e-mail liberado pela regra (RN05)
            val emailsEncontrados = mutableMapOf<String, String>()
            val falhas = mutableSetOf<String>()
            for (solicitacao in lista.filter { it.status == "Aceita" }) {
                try {
                    val email = SolicitacaoDados().buscarEmail(solicitacao.id)
                    if (email != null) {
                        emailsEncontrados[solicitacao.id] = email
                    }
                } catch (e: Exception) {
                    Log.e("SolicitacoesRecebidas", "Erro ao ler o e-mail", e)
                    falhas.add(solicitacao.id)
                }
            }
            emails = emailsEncontrados
            falhasEmail = falhas
            perfis = perfisEncontrados
            titulos = titulosEncontrados
            solicitacoes = lista
        } catch (e: Exception) {
            Log.e("SolicitacoesRecebidas", "Erro ao carregar as solicitações recebidas", e)
            falhou = true
        }
        carregando = false
    }
    SolicitacoesRecebidasConteudo(
        carregando, falhou, solicitacoes, perfis, titulos, emails, falhasEmail, mensagem,
        aceitando = aceitando,
        aoAceitar = { solicitacao ->
            // Ignora o segundo toque enquanto o primeiro grava
            if (!aceitando) {
                aceitando = true
                escopo.launch {
                    try {
                        val projeto = ProjetoDados().buscarPorId(solicitacao.projeto)
                        if (projeto == null) {
                            mensagem = "Projeto não encontrado."
                        } else if (projeto.vagasDisponiveis <= 0) {
                            // RN25: sem vaga, não grava
                            mensagem = "O projeto não tem vagas disponíveis."
                        } else {
                            val fechou = SolicitacaoDados().aceitar(solicitacao, projeto)
                            mensagem = if (fechou) {
                                "Vagas preenchidas: o projeto foi fechado e as demais solicitações foram recusadas automaticamente."
                            } else {
                                null
                            }
                            recarregar++
                        }
                    } catch (e: Exception) {
                        Log.e("SolicitacoesRecebidas", "Erro ao aceitar a solicitação", e)
                        mensagem = "Não foi possível aceitar a solicitação. Confira a conexão com a internet."
                    }
                    // Sucesso ou falha: religa o botão
                    aceitando = false
                }
            }
        },
        aoRecusar = { id -> navController.navigate("recusar/$id") },
        aoRemover = { solicitacao ->
            escopo.launch {
                try {
                    val projeto = ProjetoDados().buscarPorId(solicitacao.projeto)
                    if (projeto == null) {
                        mensagem = "Projeto não encontrado."
                    } else {
                        SolicitacaoDados().remover(solicitacao, projeto)
                        // RN28: o status não muda; o Fechado precisa ser reaberto (RN31)
                        mensagem = if (projeto.status == "Fechado") {
                            "Vaga liberada. Para voltar a receber solicitações, reabra o projeto."
                        } else {
                            "Vaga liberada."
                        }
                        recarregar++
                    }
                } catch (e: Exception) {
                    Log.e("SolicitacoesRecebidas", "Erro ao remover o membro", e)
                    mensagem = "Não foi possível remover o membro. Confira a conexão com a internet."
                }
            }
        },
        filtro = filtro,
        aoLimparFiltro = { filtro = null },
        modifier = modifier
    )
}

// Ordem dos grupos: as pendentes primeiro (RF20)
private val grupos = listOf(
    "Pendente" to "Pendentes",
    "Aceita" to "Aceitas",
    "Recusada" to "Recusadas",
    "Removida" to "Removidas",
)

@Composable
private fun SolicitacoesRecebidasConteudo(
    carregando: Boolean,
    falhou: Boolean,
    solicitacoes: List<Solicitacao>,
    perfis: Map<String, Perfil>,
    titulos: Map<String, String>,
    emails: Map<String, String>,
    falhasEmail: Set<String>,
    mensagem: String?,
    aceitando: Boolean,
    aoAceitar: (Solicitacao) -> Unit,
    aoRecusar: (String) -> Unit,
    aoRemover: (Solicitacao) -> Unit,
    filtro: String?,
    aoLimparFiltro: () -> Unit,
    modifier: Modifier = Modifier
) {
    // RF23: com filtro, só as solicitações daquele projeto, sem nova leitura
    val visiveis = if (filtro == null) {
        solicitacoes
    } else {
        solicitacoes.filter { it.projeto == filtro }
    }
    // RF24: a solicitação que espera a confirmação; null = sem confirmação aberta
    var paraRemover by remember { mutableStateOf<Solicitacao?>(null) }
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Solicitações recebidas",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                .semantics { heading() }
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtro != null && !carregando && !falhou) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Projeto: ${titulos[filtro] ?: "não encontrado"}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedButton(
                            onClick = aoLimparFiltro,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Limpar filtro")
                        }
                    }
                }
            }
            if (carregando) {
                item {
                    Text(
                        text = "Carregando as solicitações...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else if (falhou) {
                item {
                    Text(
                        text = "Não foi possível carregar as solicitações. Confira a conexão com a internet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else if (visiveis.isEmpty()) {
                item {
                    Text(
                        text = if (filtro == null) {
                            "Você ainda não recebeu solicitações."
                        } else {
                            "Este projeto ainda não recebeu solicitações."
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                for ((status, tituloGrupo) in grupos) {
                    val doGrupo = visiveis.filter { it.status == status }
                    if (doGrupo.isNotEmpty()) {
                        item(key = status) {
                            Text(
                                text = tituloGrupo,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .semantics { heading() }
                            )
                        }
                        items(doGrupo, key = { it.id }) { solicitacao ->
                            // RN05: só as Aceitas mostram o e-mail
                            val email = if (solicitacao.status == "Aceita") emails[solicitacao.id] else null
                            val avisoEmail = when {
                                solicitacao.status != "Aceita" -> null
                                solicitacao.id in falhasEmail -> "Não foi possível carregar o e-mail. Confira a conexão com a internet."
                                email == null -> "E-mail indisponível."
                                else -> null
                            }
                            ItemSolicitacao(
                                solicitacao = solicitacao,
                                perfil = perfis[solicitacao.solicitante],
                                tituloProjeto = titulos[solicitacao.projeto],
                                email = email,
                                avisoEmail = avisoEmail,
                                falhaEmail = solicitacao.id in falhasEmail,
                                aceitando = aceitando,
                                aoAceitar = { aoAceitar(solicitacao) },
                                aoRecusar = { aoRecusar(solicitacao.id) },
                                aoRemover = { paraRemover = solicitacao }
                            )
                        }
                    }
                }
            }
        }
        if (mensagem != null) {
            Text(
                text = mensagem,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .padding(16.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        val escolhida = paraRemover
        if (escolhida != null) {
            val nome = perfis[escolhida.solicitante]?.nome ?: "estudante sem perfil"
            AlertDialog(
                onDismissRequest = { paraRemover = null },
                title = { Text("Remover membro") },
                text = {
                    Text("Remover $nome do projeto? A vaga será liberada, e ele não poderá pedir para participar de novo.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        paraRemover = null
                        aoRemover(escolhida)
                    }) { Text("Remover") }
                },
                dismissButton = {
                    TextButton(onClick = { paraRemover = null }) { Text("Cancelar") }
                }
            )
        }
    }
}

@Composable
private fun ItemSolicitacao(
    solicitacao: Solicitacao,
    perfil: Perfil?,
    tituloProjeto: String?,
    email: String?,
    avisoEmail: String?,
    falhaEmail: Boolean,
    aceitando: Boolean,
    aoAceitar: () -> Unit,
    aoRecusar: () -> Unit,
    aoRemover: () -> Unit
) {
    // Cores do selo pelo status, do tema
    val fundo = when (solicitacao.status) {
        "Pendente" -> MaterialTheme.colorScheme.secondaryContainer
        "Aceita" -> MaterialTheme.colorScheme.tertiaryContainer
        "Recusada" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val cor = when (solicitacao.status) {
        "Pendente" -> MaterialTheme.colorScheme.onSecondaryContainer
        "Aceita" -> MaterialTheme.colorScheme.onTertiaryContainer
        "Recusada" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // O TalkBack lê o status, o projeto e o cartão de uma vez
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Selo(texto = solicitacao.status, fundo = fundo, cor = cor, comPonto = true)
            Text(
                text = "Projeto: ${tituloProjeto ?: "não encontrado"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (perfil != null) {
                // O mesmo cartão da prévia do Completar perfil (RN05), com o e-mail no fim
                CartaoPerfil(
                    nome = perfil.nome,
                    curso = perfil.curso,
                    interesses = perfil.interesses
                ) {
                    EmailDoMembro(perfil.nome, email, avisoEmail, falhaEmail)
                }
            } else {
                Text(
                    text = "Estudante sem perfil",
                    style = MaterialTheme.typography.bodyLarge
                )
                EmailDoMembro("estudante sem perfil", email, avisoEmail, falhaEmail)
            }
        }
        // RF21 e RF22: só a Pendente pode ser aceita ou recusada (RN24)
        if (solicitacao.status == "Pendente") {
            val nome = perfil?.nome ?: "estudante sem perfil"
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = aoAceitar,
                    enabled = !aceitando,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Aceitar a solicitação de $nome" }
                ) {
                    Text("Aceitar")
                }
                OutlinedButton(
                    onClick = aoRecusar,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Recusar a solicitação de $nome" }
                ) {
                    Text("Recusar")
                }
            }
        }
        // RF24: só a Aceita pode ser removida (RN24)
        if (solicitacao.status == "Aceita") {
            val nome = perfil?.nome ?: "estudante sem perfil"
            OutlinedButton(
                onClick = aoRemover,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Remover $nome do projeto" }
            ) {
                Text("Remover")
            }
        }
    }
}

// RF23: o e-mail do membro, ou o aviso quando não há e-mail
@Composable
private fun EmailDoMembro(nome: String, email: String?, avisoEmail: String?, falhaEmail: Boolean) {
    // O mesmo recurso do "Abrir no navegador" (RF12): entrega o link ao Android
    val uriHandler = LocalUriHandler.current
    var semApp by remember { mutableStateOf(false) }
    if (email != null) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // O ícone informa o que é o texto: o TalkBack lê "E-mail"
                Icon(Icons.Default.Email, contentDescription = "E-mail")
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        // #106: abre o app de e-mail com o endereço do membro no "Para"
        OutlinedButton(
            onClick = {
                try {
                    uriHandler.openUri("mailto:$email")
                    semApp = false
                } catch (e: Exception) {
                    semApp = true
                    Log.e("SolicitacoesRecebidas", "Nenhum app abriu o mailto", e)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { contentDescription = "Enviar e-mail para $nome" }
        ) {
            Text("Enviar e-mail")
        }
        if (semApp) {
            Text(
                text = "Nenhum app de e-mail encontrado no celular.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
    if (avisoEmail != null) {
        Text(
            text = avisoEmail,
            style = MaterialTheme.typography.bodyLarge,
            // Falha em vermelho; "E-mail indisponível." na cor normal
            color = if (falhaEmail) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SolicitacoesRecebidasScreenPreview() {
    AgoraHubTheme {
        SolicitacoesRecebidasConteudo(
            carregando = false,
            falhou = false,
            solicitacoes = solicitacoesExemplo,
            perfis = solicitantesExemplo,
            titulos = projetosExemplo.associate { it.id to it.titulo },
            // Dados de teste: e-mail da solicitação Aceita do exemplo
            emails = mapOf("2" to "bruno.teste@exemplo.com"),
            falhasEmail = setOf(),
            mensagem = null,
            aceitando = false,
            aoAceitar = {},
            aoRecusar = {},
            aoRemover = {},
            filtro = null,
            aoLimparFiltro = {}
        )
    }
}