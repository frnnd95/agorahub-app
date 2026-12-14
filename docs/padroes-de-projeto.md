# Padrões de projeto no ÁgoraHub

Este documento mostra os três padrões de projeto usados no código do app: **Singleton**, **Repository** e **MVVM**. Para cada um, explica que problema ele resolve no ÁgoraHub, em quais arquivos ele está e como as partes se ligam, com um diagrama.

Todos os arquivos citados ficam em `app/src/main/java/br/edu/ifal/agorahub/`.

## Singleton

### O problema

Três telas do app leem dados da API fake (D20): Perguntas frequentes, Calendário acadêmico e Equipe ÁgoraHub. Para ler a API, o app usa o Retrofit, uma biblioteca que precisa ser configurada com o endereço da API e com o conversor de JSON. Se cada tela criasse o seu próprio Retrofit, o app teria várias cópias iguais dessa configuração, e trocar o endereço da API exigiria mudar vários arquivos.

### A solução

O Singleton garante que exista **uma única instância** de uma classe no app inteiro. No Kotlin, isso é feito com `object` no lugar de `class`: o próprio Kotlin cria a instância uma vez, na primeira vez que ela é usada.

### Onde está no código

- `data/RetrofitHelper.kt`: o `object RetrofitHelper` cria o Retrofit uma vez, com o endereço da API, e a partir dele cria as três interfaces da API: `perguntaApi`, `calendarioApi` e `equipeApi`.
- `data/PerguntaApi.kt`, `data/CalendarioApi.kt` e `data/EquipeApi.kt`: cada interface tem uma função que lê um arquivo da API (`perguntas.json`, `calendario.json` e `equipe.json`).
- `MainActivity.kt`: ao abrir cada uma das três telas, pega a interface certa do `RetrofitHelper` e a entrega ao Repository da tela.

Para trocar o endereço da API, basta mudar uma linha, no `RetrofitHelper`.

```mermaid
classDiagram
    direction LR
    class RetrofitHelper {
        <<object>>
        -client: Retrofit
        +perguntaApi: PerguntaApi
        +calendarioApi: CalendarioApi
        +equipeApi: EquipeApi
    }
    class PerguntaApi {
        <<interface>>
        +listarPerguntas() List~Pergunta~
    }
    class CalendarioApi {
        <<interface>>
        +listarEventos() List~EventoCalendario~
    }
    class EquipeApi {
        <<interface>>
        +listarIntegrantes() List~Integrante~
    }
    class MainActivity
    RetrofitHelper --> PerguntaApi : cria
    RetrofitHelper --> CalendarioApi : cria
    RetrofitHelper --> EquipeApi : cria
    MainActivity ..> RetrofitHelper : usa as APIs
```

## Repository

### O problema

A API fake é um conjunto de arquivos no GitHub. Se o GitHub ficar fora do ar, ou o endereço mudar, as telas de Perguntas, Calendário e Equipe ficariam vazias. Além disso, se cada tela decidisse sozinha de onde vêm os dados, a regra "tente a API, e se falhar use outra fonte" estaria espalhada pelas telas.

### A solução

O Repository é uma classe que **decide de onde vêm os dados**. A tela pede a lista ao Repository e não sabe se ela veio da API ou de outro lugar. No ÁgoraHub, cada Repository tem duas fontes (D27):

- **remota**: a API fake, lida pelo Retrofit;
- **local**: uma cópia da mesma lista no Firestore, numa coleção com o mesmo nome (`perguntas`, `calendario` e `equipe`).

Quando a tela pede os dados, o Repository:

1. tenta ler a API;
2. se a API responder, grava a lista no Firestore, substituindo a cópia anterior, e devolve a lista da API;
3. se a API falhar, lê a cópia do Firestore e devolve essa lista;
4. se a cópia também estiver vazia, devolve um erro, e a tela mostra a mensagem de falha.

Assim, depois que o app lê a API uma vez com sucesso, as três telas continuam funcionando mesmo com a API fora do ar.

### Onde está no código

| Tela | Repository | Fonte remota | Fonte local |
|---|---|---|---|
| Calendário acadêmico | `data/CalendarioRepository.kt` | `data/CalendarioApi.kt` | `data/CalendarioFirestoreDataSource.kt` |
| Equipe ÁgoraHub | `data/EquipeRepository.kt` | `data/EquipeApi.kt` | `data/EquipeFirestoreDataSource.kt` |
| Perguntas frequentes | `data/PerguntaRepository.kt` | `data/PerguntaApi.kt` | `data/PerguntaFirestoreDataSource.kt` |

Cada `FirestoreDataSource` tem duas funções: uma grava a lista inteira de uma vez, numa gravação em lote, com um documento para cada item e o `id` da API como identificador; a outra lê todos os documentos de volta, na ordem do `id`.

```mermaid
classDiagram
    direction LR
    class CalendarioRepository {
        +listarEventos() List~EventoCalendario~
    }
    class CalendarioApi {
        <<interface>>
        +listarEventos() List~EventoCalendario~
    }
    class CalendarioFirestoreDataSource {
        +salvarTodos(eventos)
        +listarTodos() List~EventoCalendario~
    }
    class EquipeRepository {
        +listarIntegrantes() List~Integrante~
    }
    class EquipeApi {
        <<interface>>
        +listarIntegrantes() List~Integrante~
    }
    class EquipeFirestoreDataSource {
        +salvarTodos(integrantes)
        +listarTodos() List~Integrante~
    }
    class PerguntaRepository {
        +listarPerguntas() List~Pergunta~
    }
    class PerguntaApi {
        <<interface>>
        +listarPerguntas() List~Pergunta~
    }
    class PerguntaFirestoreDataSource {
        +salvarTodas(perguntas)
        +listarTodas() List~Pergunta~
    }
    CalendarioRepository --> CalendarioApi : remoto
    CalendarioRepository --> CalendarioFirestoreDataSource : local
    EquipeRepository --> EquipeApi : remoto
    EquipeRepository --> EquipeFirestoreDataSource : local
    PerguntaRepository --> PerguntaApi : remoto
    PerguntaRepository --> PerguntaFirestoreDataSource : local
```

### A leitura com a API fora do ar

O diagrama abaixo mostra, no Calendário acadêmico, o que acontece em cada caso. A Equipe e as Perguntas funcionam do mesmo jeito.

```mermaid
sequenceDiagram
    participant Tela as CalendarioScreen
    participant VM as CalendarioViewModel
    participant Repo as CalendarioRepository
    participant Api as CalendarioApi
    participant Local as CalendarioFirestoreDataSource

    Tela->>VM: abre a tela (init chama carregar)
    VM->>Repo: listarEventos()
    Repo->>Api: listarEventos()
    alt API responde
        Api-->>Repo: lista de eventos
        Repo->>Local: salvarTodos(eventos)
        Repo-->>VM: lista da API
    else API fora do ar
        Api-->>Repo: erro
        Repo->>Local: listarTodos()
        alt cópia com eventos
            Local-->>Repo: lista guardada
            Repo-->>VM: lista do Firestore
        else cópia vazia
            Local-->>Repo: lista vazia
            Repo-->>VM: erro
        end
    end
    VM-->>Tela: novo uiState (lista ou erro)
```

## MVVM

### O problema

Antes, cada tela fazia tudo sozinha: buscava os dados, tratava os erros, guardava o estado ("carregando", "falhou", a lista) e desenhava o resultado. Isso deixava as telas longas e misturava a aparência com a busca dos dados. Além disso, o estado guardado dentro da tela se perde quando o Android recria a tela, por exemplo ao girar o celular, e a tela buscava tudo de novo.

### A solução

O MVVM (Model, View, ViewModel) divide cada tela em partes com uma tarefa só (D26):

- **View** (a tela, no Compose): só desenha o que está no estado e avisa quando o usuário faz algo.
- **ViewModel**: busca os dados, trata os erros e guarda o estado da tela. Ele sobrevive quando a tela é recriada, por exemplo ao girar o celular.
- **Model** (os dados): o Repository ou as classes da pasta `data`, que leem a API e o Firestore.

O estado da tela fica numa classe `UiState`, com tudo o que a tela precisa mostrar. O ViewModel guarda esse estado num `StateFlow`: só o ViewModel pode mudá-lo, e a tela só lê. Na tela, o `collectAsState()` faz a tela ser desenhada de novo sempre que o estado muda.

### Onde está no código

Cada uma das seis telas tem três arquivos na pasta `ui/screen/`: a tela, o ViewModel e o estado.

| Tela | Tela (View) | ViewModel | Estado | Busca os dados em |
|---|---|---|---|---|
| Calendário acadêmico | `CalendarioScreen.kt` | `CalendarioViewModel.kt` | `CalendarioUiState.kt` | `CalendarioRepository` |
| Equipe ÁgoraHub | `EquipeScreen.kt` | `EquipeViewModel.kt` | `EquipeUiState.kt` | `EquipeRepository` |
| Perguntas frequentes | `PerguntasScreen.kt` | `PerguntasViewModel.kt` | `PerguntasUiState.kt` | `PerguntaRepository` |
| Perfil | `PerfilScreen.kt` | `PerfilViewModel.kt` | `PerfilUiState.kt` | `PerfilDados`, `SolicitacaoDados` e `ContaDados` |
| Hub de Projetos | `ProjetosScreen.kt` | `ProjetosViewModel.kt` | `ProjetosUiState.kt` | `ProjetoDados`, `PerfilDados`, `ContaDados` e `InteresseDados` |
| Mural de Oportunidades | `MuralScreen.kt` | `MuralViewModel.kt` | `MuralUiState.kt` | `OportunidadeDados` |

O `MainActivity.kt` cria o ViewModel de cada tela com `viewModel(initializer = { ... })`, na rota da tela, e o entrega à tela.

As três telas que leem a API (Calendário, Equipe e Perguntas) carregam os dados uma vez, no `init` do ViewModel; ao girar o celular, a lista não é buscada de novo. Perfil, Hub de Projetos e Mural mudam conforme o uso do app (um projeto novo, uma solicitação aceita), por isso a tela pede ao ViewModel para carregar de novo sempre que é aberta. Essas três leem só o Firestore, sem API, e por isso usam as classes da pasta `data` direto, sem um Repository.

```mermaid
flowchart TB
    subgraph tela["Tela (Compose)"]
        T1["CalendarioScreen, EquipeScreen, PerguntasScreen"]
        T2["PerfilScreen, ProjetosScreen, MuralScreen"]
    end
    subgraph vm["ViewModel (guarda o UiState)"]
        V1["CalendarioViewModel, EquipeViewModel, PerguntasViewModel"]
        V2["PerfilViewModel, ProjetosViewModel, MuralViewModel"]
    end
    subgraph dados["Dados"]
        R["CalendarioRepository, EquipeRepository, PerguntaRepository"]
        D["Classes Dados: PerfilDados, ProjetoDados, OportunidadeDados..."]
    end
    API[("API (arquivos JSON)")]
    FS[("Firestore")]

    T1 -->|"pede para carregar"| V1
    T2 -->|"pede para carregar"| V2
    V1 -.->|"uiState (StateFlow)"| T1
    V2 -.->|"uiState (StateFlow)"| T2
    V1 --> R
    V2 --> D
    R -->|"remoto"| API
    R -->|"cópia local"| FS
    D --> FS
```
