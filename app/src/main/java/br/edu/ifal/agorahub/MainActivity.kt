package br.edu.ifal.agorahub

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.edu.ifal.agorahub.data.ContaDados
import br.edu.ifal.agorahub.data.OportunidadeDados
import br.edu.ifal.agorahub.domain.Oportunidade
import br.edu.ifal.agorahub.ui.components.BarraNavegacao
import br.edu.ifal.agorahub.ui.screen.AberturaScreen
import br.edu.ifal.agorahub.ui.screen.CadastroScreen
import br.edu.ifal.agorahub.ui.screen.CalendarioScreen
import br.edu.ifal.agorahub.ui.screen.CompletarPerfilScreen
import br.edu.ifal.agorahub.ui.screen.DetalhesOportunidadeScreen
import br.edu.ifal.agorahub.ui.screen.DetalhesProjetoScreen
import br.edu.ifal.agorahub.ui.screen.EntrarScreen
import br.edu.ifal.agorahub.ui.screen.EquipeScreen
import br.edu.ifal.agorahub.ui.screen.RecusarSolicitacaoScreen
import br.edu.ifal.agorahub.ui.screen.InicioScreen
import br.edu.ifal.agorahub.ui.screen.MeusProjetosScreen
import br.edu.ifal.agorahub.ui.screen.MinhasSolicitacoesScreen
import br.edu.ifal.agorahub.ui.screen.MuralScreen
import br.edu.ifal.agorahub.ui.screen.NovoProjetoScreen
import br.edu.ifal.agorahub.ui.screen.PerfilScreen
import br.edu.ifal.agorahub.ui.screen.PerguntasScreen
import br.edu.ifal.agorahub.ui.screen.PrivacidadeScreen
import br.edu.ifal.agorahub.ui.screen.ProjetosScreen
import br.edu.ifal.agorahub.ui.screen.RecuperarSenhaScreen
import br.edu.ifal.agorahub.ui.screen.SolicitacoesRecebidasScreen
import br.edu.ifal.agorahub.ui.screen.VerificacaoScreen
import br.edu.ifal.agorahub.ui.theme.AgoraHubTheme
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifal.agorahub.data.CalendarioFirestoreDataSource
import br.edu.ifal.agorahub.data.CalendarioRepository
import br.edu.ifal.agorahub.data.PerguntaFirestoreDataSource
import br.edu.ifal.agorahub.data.PerguntaRepository
import br.edu.ifal.agorahub.data.EquipeFirestoreDataSource
import br.edu.ifal.agorahub.data.EquipeRepository
import br.edu.ifal.agorahub.ui.screen.EquipeViewModel
import br.edu.ifal.agorahub.ui.screen.ProjetosViewModel
import br.edu.ifal.agorahub.data.RetrofitHelper
import br.edu.ifal.agorahub.ui.screen.CalendarioViewModel
import br.edu.ifal.agorahub.ui.screen.MuralViewModel
import br.edu.ifal.agorahub.ui.screen.PerfilViewModel
import br.edu.ifal.agorahub.ui.screen.PerguntasViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgoraHubTheme {
                val navController = rememberNavController()
                val telaInicial = remember {
                    if (!ContaDados().estaLogado()) "abertura"
                    else if (ContaDados().emailConfirmado()) "inicio"
                    else "verificacao"
                }
                val entradaAtual by navController.currentBackStackEntryAsState()
                val rotaAtual = entradaAtual?.destination?.route
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    // #105: seta de voltar nas telas sem barra inferior
                    topBar = {
                        // Com barra inferior, ou sem tela para onde voltar, não há seta
                        val semSeta = listOf(
                            "mural", "projetos", "perfil", "detalhes/{id}",
                            "abertura", "inicio", "completar-perfil"
                        )
                        if (rotaAtual !in semSeta && navController.previousBackStackEntry != null) {
                            IconButton(
                                onClick = {
                                    // Só volta se ainda houver tela anterior (dois toques rápidos)
                                    if (navController.previousBackStackEntry != null) {
                                        navController.popBackStack()
                                    }
                                },
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(start = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar"
                                )
                            }
                        }
                    },
                    bottomBar = {
                        if (rotaAtual in listOf("mural", "projetos", "perfil", "detalhes/{id}")) {
                            BarraNavegacao(navController)
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = telaInicial,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("abertura") { AberturaScreen(navController) }
                        composable("privacidade") { PrivacidadeScreen() }
                        composable("perguntas") {
                            // Dura enquanto a tela estiver na pilha de navegação
                            val perguntasViewModel: PerguntasViewModel = viewModel(initializer = {
                                PerguntasViewModel(PerguntaRepository(RetrofitHelper.perguntaApi, PerguntaFirestoreDataSource()))
                            })
                            PerguntasScreen(perguntasViewModel)
                        }
                        // D26: o ViewModel nasce aqui e dura enquanto a tela estiver na pilha
                        composable("calendario") {
                            val calendarioViewModel: CalendarioViewModel = viewModel(initializer = {
                                CalendarioViewModel(
                                    CalendarioRepository(
                                        RetrofitHelper.calendarioApi,
                                        CalendarioFirestoreDataSource()
                                    )
                                )
                            })
                            CalendarioScreen(calendarioViewModel)
                        }
                        composable("equipe") {
                            val equipeViewModel: EquipeViewModel = viewModel(initializer = {
                                EquipeViewModel(
                                    EquipeRepository(
                                        RetrofitHelper.equipeApi,
                                        EquipeFirestoreDataSource()
                                    )
                                )
                            })
                            EquipeScreen(equipeViewModel)
                        }
                        composable("cadastro") { CadastroScreen(navController) }
                        composable("entrar") { EntrarScreen(navController) }
                        composable("recuperar-senha") { RecuperarSenhaScreen() }
                        composable("verificacao") { VerificacaoScreen(navController) }
                        composable("inicio") { InicioScreen(navController) }
                        composable("completar-perfil") { CompletarPerfilScreen(navController) }
                        composable("editar-perfil") { CompletarPerfilScreen(navController, editar = true) }
                        composable("mural") {
                            val muralViewModel: MuralViewModel = viewModel(initializer = { MuralViewModel() })
                            MuralScreen(navController, muralViewModel)
                        }
                        // D26: sem Repository, como o do Perfil
                        composable("projetos") {
                            val projetosViewModel: ProjetosViewModel = viewModel(initializer = { ProjetosViewModel() })
                            ProjetosScreen(navController, projetosViewModel)
                        }
                        composable("novo-projeto") { NovoProjetoScreen(navController) }
                        // RF25: reaproveita o formulário do RF13 no modo editar
                        composable("editar-projeto/{id}") { backStackEntry ->
                            NovoProjetoScreen(
                                navController,
                                editar = true,
                                id = backStackEntry.arguments?.getString("id")
                            )
                        }
                        composable("projeto/{id}") { backStackEntry ->
                            DetalhesProjetoScreen(backStackEntry.arguments?.getString("id"), navController)
                        }
                        // D26: o ViewModel do Perfil, criado do mesmo jeito
                        composable("perfil") {
                            val perfilViewModel: PerfilViewModel = viewModel(initializer = { PerfilViewModel() })
                            PerfilScreen(navController, perfilViewModel)
                        }
                        composable("solicitacoes-recebidas") { SolicitacoesRecebidasScreen(navController) }
                        // RF23: as mesmas Solicitações recebidas, filtradas por um projeto
                        composable("solicitacoes-recebidas/{projeto}") { backStackEntry ->
                            SolicitacoesRecebidasScreen(navController, backStackEntry.arguments?.getString("projeto"))
                        }
                        composable("minhas-solicitacoes") { MinhasSolicitacoesScreen() }
                        composable("recusar/{id}") { backStackEntry ->
                            RecusarSolicitacaoScreen(backStackEntry.arguments?.getString("id"), navController)
                        }
                        composable("meus-projetos") { MeusProjetosScreen(navController) }
                        composable("detalhes/{id}") { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id")
                            var carregando by remember { mutableStateOf(true) }
                            var oportunidade by remember { mutableStateOf<Oportunidade?>(null) }
                            var falhou by remember { mutableStateOf(false) }

                            LaunchedEffect(Unit) {
                                try {
                                    oportunidade = OportunidadeDados().buscarPorId(id)
                                } catch (e: Exception) {
                                    falhou = true
                                    Log.e("DetalhesOportunidade", "Erro ao carregar oportunidade", e)
                                }
                                carregando = false
                            }

                            val atual = oportunidade
                            if (carregando) {
                                Text(
                                    text = "Carregando oportunidade...",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else if (falhou) {
                                Text(
                                    text = "Não foi possível carregar a oportunidade. Confira a conexão com a internet.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else if (atual != null) {
                                DetalhesOportunidadeScreen(oportunidade = atual)
                            } else {
                                Text(
                                    text = "Oportunidade não encontrada.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}