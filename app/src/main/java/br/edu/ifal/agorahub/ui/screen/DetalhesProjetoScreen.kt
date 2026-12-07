package br.edu.ifal.agorahub.ui.screen

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import br.edu.ifal.agorahub.data.ContaDados
import br.edu.ifal.agorahub.data.PerfilDados
import br.edu.ifal.agorahub.data.ProjetoDados
import br.edu.ifal.agorahub.data.SolicitacaoDados
import br.edu.ifal.agorahub.data.projetosExemplo
import br.edu.ifal.agorahub.domain.Projeto
import br.edu.ifal.agorahub.ui.components.ChipInteresse
import br.edu.ifal.agorahub.ui.components.Selo
import br.edu.ifal.agorahub.ui.theme.AgoraHubTheme
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
fun DetalhesProjetoScreen(
    id: String?,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    var carregando by remember { mutableStateOf(true) }
    var falhou by remember { mutableStateOf(false) }
    var projeto by remember { mutableStateOf<Projeto?>(null) }
    var nomeResponsavel by remember { mutableStateOf<String?>(null) }
    var seuProjeto by remember { mutableStateOf(false) }
    var meusInteresses by remember { mutableStateOf(listOf<String>()) }
    var impedimento by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }
    var falhaEnvio by remember { mutableStateOf(false) }
    var reabrindo by remember { mutableStateOf(false) }
    var falhaReabrir by remember { mutableStateOf(false) }
    var encerrando by remember { mutableStateOf(false) }
    var falhaEncerrar by remember { mutableStateOf(false) }
    var encerradoSemReleitura by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Lê o projeto e, depois, o nome do responsável em estudantes (seção 9.3)
    LaunchedEffect(Unit) {
        try {
            val encontrado = ProjetoDados().buscarPorId(id)
            projeto = encontrado
            if (encontrado != null) {
                nomeResponsavel = PerfilDados().buscarPerfilDe(encontrado.responsavel)?.nome
                // O projeto é de quem está logado? (RN17)
                seuProjeto = encontrado.responsavel == ContaDados().uidAtual()
                meusInteresses = PerfilDados().buscarPerfil()?.interesses ?: listOf()
                // RN21: pendente, membro ou removido impedem nova solicitação
                if (!seuProjeto) {
                    val minhas = SolicitacaoDados().listarMinhasDoProjeto(encontrado.id)
                    impedimento = when {
                        minhas.any { it.status == "Pendente" } -> "Pendente"
                        minhas.any { it.status == "Aceita" } -> "Aceita"
                        minhas.any { it.status == "Removida" } -> "Removida"
                        encontrado.status != "Aberto" || encontrado.vagasDisponiveis <= 0 -> "Fechado"
                        else -> null
                    }
                }
            }
        } catch (e: Exception) {
            falhou = true
            Log.e("DetalhesProjeto", "Erro ao carregar o projeto", e)
        }
        carregando = false
    }
    DetalhesProjetoConteudo(
        carregando, falhou, projeto, nomeResponsavel, seuProjeto, meusInteresses, impedimento,
        enviando, falhaEnvio, reabrindo, falhaReabrir,
        aoConfirmar = {
            val atual = projeto
            if (atual != null) {
                scope.launch {
                    enviando = true
                    falhaEnvio = false
                    try {
                        SolicitacaoDados().enviar(atual.id, atual.responsavel)
                        impedimento = "Pendente"
                    } catch (e: Exception) {
                        falhaEnvio = true
                        Log.e("DetalhesProjeto", "Erro ao enviar a solicitação", e)
                    }
                    enviando = false
                }
            }
        },
        aoReabrir = {
            val atual = projeto
            if (atual != null) {
                scope.launch {
                    reabrindo = true
                    falhaReabrir = false
                    try {
                        ProjetoDados().reabrirProjeto(atual.id)
                        Log.d("DetalhesProjeto", "Projeto reaberto")
                        // Recarrega os detalhes: com o status Aberto, o botão Reabrir some
                        projeto = ProjetoDados().buscarPorId(atual.id)
                    } catch (e: Exception) {
                        falhaReabrir = true
                        Log.e("DetalhesProjeto", "Erro ao reabrir o projeto", e)
                    }
                    reabrindo = false
                }
            }
        },
        aoEditar = {
            val atual = projeto
            if (atual != null) {
                navController.navigate("editar-projeto/${atual.id}")
            }
        },
        aoVerMinhas = { navController.navigate("minhas-solicitacoes") },
        aoVerSolicitacoes = {
            val atual = projeto
            if (atual != null) {
                navController.navigate("solicitacoes-recebidas/${atual.id}")
            }
        },
        encerrando = encerrando,
        falhaEncerrar = falhaEncerrar,
        encerradoSemReleitura = encerradoSemReleitura,
        aoEncerrar = {
            val atual = projeto
            if (atual != null) {
                scope.launch {
                    encerrando = true
                    falhaEncerrar = false
                    encerradoSemReleitura = false
                    var encerrou = false
                    try {
                        ProjetoDados().encerrar(atual.id)
                        encerrou = true
                    } catch (e: Exception) {
                        falhaEncerrar = true
                        Log.e("DetalhesProjeto", "Erro ao encerrar o projeto", e)
                    }
                    // #130: a releitura tem o próprio try; a falha dela não é falha do Encerrar
                    if (encerrou) {
                        try {
                            // Recarrega os detalhes: com o status novo, o botão Encerrar some
                            projeto = ProjetoDados().buscarPorId(atual.id)
                        } catch (e: Exception) {
                            encerradoSemReleitura = true
                            Log.e("DetalhesProjeto", "Projeto encerrado, mas a releitura falhou", e)
                        }
                    }
                    encerrando = false
                }
            }
        },
        modifier = modifier
    )
}

@Composable
private fun DetalhesProjetoConteudo(
    carregando: Boolean,
    falhou: Boolean,
    projeto: Projeto?,
    nomeResponsavel: String?,
    seuProjeto: Boolean,
    meusInteresses: List<String>,
    impedimento: String?,
    enviando: Boolean,
    falhaEnvio: Boolean,
    reabrindo: Boolean,
    falhaReabrir: Boolean,
    aoConfirmar: () -> Unit,
    aoReabrir: () -> Unit,
    aoVerMinhas: () -> Unit,
    aoVerSolicitacoes: () -> Unit,
    aoEditar: () -> Unit,
    encerrando: Boolean,
    falhaEncerrar: Boolean,
    encerradoSemReleitura: Boolean,
    aoEncerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarAviso by remember { mutableStateOf(false) }
    var mostrarEncerrar by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (carregando) {
            Text(text = "Carregando projeto...", style = MaterialTheme.typography.bodyLarge)
        } else if (falhou) {
            Text(
                text = "Não foi possível carregar o projeto. Confira a conexão com a internet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        } else if (projeto == null) {
            Text(text = "Projeto não encontrado.", style = MaterialTheme.typography.bodyLarge)
        } else {
            val textoVagas = if (projeto.vagasDisponiveis == 1) {
                "1 vaga disponível"
            } else {
                "${projeto.vagasDisponiveis} vagas disponíveis"
            }
            val dataCriacao = projeto.criadoEm.toDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate().format(formatoData)

            // Cores do selo pelo status: Aberto verde, Fechado vermelho, Encerrado cinza
            val fundoStatus = when (projeto.status) {
                "Aberto" -> MaterialTheme.colorScheme.tertiaryContainer
                "Fechado" -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val corStatus = when (projeto.status) {
                "Aberto" -> MaterialTheme.colorScheme.onTertiaryContainer
                "Fechado" -> MaterialTheme.colorScheme.onErrorContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            // Selos: o status e, se o projeto for de quem está logado, "o Seu projeto"
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Selo(texto = projeto.status, fundo = fundoStatus, cor = corStatus, comPonto = true)
                if (seuProjeto) {
                    Selo(
                        texto = "Seu projeto",
                        fundo = MaterialTheme.colorScheme.primaryContainer,
                        cor = MaterialTheme.colorScheme.onPrimaryContainer,
                        comPonto = false
                    )
                }
            }

            // Título, responsável e data
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = projeto.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Criado por ${nomeResponsavel ?: "nome não disponível"} · $dataCriacao",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(text = projeto.descricao, style = MaterialTheme.typography.bodyLarge)

            // Cartão das vagas (RN18)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vagas",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = textoVagas,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Interesses procurados
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "INTERESSES PROCURADOS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    projeto.interesses.forEach { interesse ->
                        ChipInteresse(interesse = interesse, emComum = interesse in meusInteresses)
                    }
                }
                // RF16: os interesses em comum também em texto, não só pela cor (RNF02)
                val emComum = projeto.interesses.filter { it in meusInteresses }
                if (emComum.isNotEmpty()) {
                    Text(
                        text = "Em comum com você: ${emComum.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // RF25: só o responsável, em projeto Aberto ou Fechado (RN29)
            if (seuProjeto && (projeto.status == "Aberto" || projeto.status == "Fechado")) {
                Button(
                    onClick = aoEditar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Editar")
                }
            }
            // RF27: só o responsável, Fechado e com vaga (RN31); Encerrado nunca (RN30)
            if (seuProjeto && projeto.status == "Fechado" && projeto.vagasDisponiveis > 0) {
                if (falhaReabrir) {
                    Text(
                        text = "Não foi possível reabrir o projeto. Confira a internet e tente de novo.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = aoReabrir,
                    enabled = !reabrindo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Reabrir")
                }
            }
            // RF23: só o responsável vê as solicitações do próprio projeto
            if (seuProjeto) {
                OutlinedButton(
                    onClick = aoVerSolicitacoes,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Ver solicitações")
                }
            }
            // RF17: só para quem não é o responsável (RN20)
            if (!seuProjeto) {
                if (impedimento != null) {
                    val texto = when (impedimento) {
                        "Pendente" -> "Sua solicitação está pendente."
                        "Aceita" -> "Você é membro deste projeto."
                        "Fechado" -> "Este projeto não está recebendo solicitações."
                        else -> "Você foi removido deste projeto."
                    }
                    val fundo = when (impedimento) {
                        "Pendente" -> MaterialTheme.colorScheme.secondaryContainer
                        "Aceita" -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val cor = when (impedimento) {
                        "Pendente" -> MaterialTheme.colorScheme.onSecondaryContainer
                        "Aceita" -> MaterialTheme.colorScheme.onTertiaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = fundo,
                        contentColor = cor
                    ) {
                        Text(
                            text = texto,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    // RF18: com a solicitação pendente, leva às Minhas solicitações
                    if (impedimento == "Pendente") {
                        OutlinedButton(
                            onClick = aoVerMinhas,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Ver minhas solicitações")
                        }
                    }
                } else {
                    if (falhaEnvio) {
                        Text(
                            text = "Não foi possível enviar a solicitação. Confira a internet e tente de novo.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = { mostrarAviso = true },
                        enabled = !enviando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Solicitar participação")
                    }
                    if (mostrarAviso) {
                        AlertDialog(
                            onDismissRequest = { mostrarAviso = false },
                            title = { Text("Antes de enviar") },
                            text = {
                                Text("Se sua solicitação for aceita, seu e-mail institucional será compartilhado com o responsável pelo projeto.")
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    mostrarAviso = false
                                    aoConfirmar()
                                }) { Text("Confirmar") }
                            },
                            dismissButton = {
                                TextButton(onClick = { mostrarAviso = false }) { Text("Cancelar") }
                            }
                        )
                    }
                }
            }
            // RF26: só o responsável, só com o projeto Aberto ou Fechado (RN30)
            if (seuProjeto && (projeto.status == "Aberto" || projeto.status == "Fechado")) {
                if (encerradoSemReleitura) {
                    // #130: gravou, mas não releu; o aviso fica no lugar da falha e do botão
                    Text(
                        text = "Projeto encerrado. Volte e abra de novo para ver a situação atual.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    if (falhaEncerrar) {
                        Text(
                            text = "Não foi possível encerrar o projeto. Confira a internet e tente de novo.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    OutlinedButton(
                        onClick = { mostrarEncerrar = true },
                        enabled = !encerrando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Encerrar")
                    }
                    if (mostrarEncerrar) {
                        AlertDialog(
                            onDismissRequest = { mostrarEncerrar = false },
                            text = {
                                Text("Encerrar este projeto? As solicitações pendentes serão recusadas, e ele não poderá ser reaberto.")
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    mostrarEncerrar = false
                                    aoEncerrar()
                                }) { Text("Encerrar") }
                            },
                            dismissButton = {
                                TextButton(onClick = {
                                    mostrarEncerrar = false
                                }) { Text("Cancelar") }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetalhesProjetoScreenPreview() {
    AgoraHubTheme {
        DetalhesProjetoConteudo(
            carregando = false,
            falhou = false,
            projeto = projetosExemplo[0],
            nomeResponsavel = "Marina Coutinho",
            seuProjeto = false,
            meusInteresses = listOf("Mobile", "UX/UI"),
            impedimento = null,
            enviando = false,
            falhaEnvio = false,
            reabrindo = false,
            falhaReabrir = false,
            aoConfirmar = { },
            aoReabrir = { },
            aoVerMinhas = { },
            aoVerSolicitacoes = { },
            aoEditar = { },
            encerrando = false,
            falhaEncerrar = false,
            encerradoSemReleitura = false,
            aoEncerrar = { }
        )
    }
}