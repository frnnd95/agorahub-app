# Padrões de projeto no ÁgoraHub

Este documento mostra os padrões de projeto usados no código do app. Para cada um, explica que problema ele resolve no ÁgoraHub, em quais arquivos ele está e como as partes se ligam, com um diagrama.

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
