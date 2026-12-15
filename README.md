# ÁgoraHub

Aplicativo Android que reúne oportunidades acadêmicas (editais, bolsas, hackathons e eventos) e a formação de equipes de projeto entre estudantes do IFAL.

Projeto acadêmico das disciplinas de Projeto Integrador e Programação para Dispositivos Móveis — Sistemas de Informação, IFAL Campus Arapiraca, 2026.2.

## Situação atual

O app abre na tela de abertura, com Entrar, Criar conta e Ver privacidade e dados. A conta usa o e-mail institucional, pelo Firebase Authentication: depois do cadastro, o estudante confirma o e-mail pelo link enviado, e a tela Entrar tem a recuperação de senha. No primeiro acesso, ele completa o perfil com nome, curso e de 3 a 5 interesses.

Depois disso, a barra de navegação tem três abas:

- **Mural:** oportunidades cadastradas pela equipe no Firestore (seção 11 do guia de desenvolvimento). As vencidas não aparecem, a lista é ordenada pelo prazo mais próximo e o prazo fica em vermelho quando faltam 3 dias ou menos. Tocar numa oportunidade abre os detalhes, com o link para o navegador.
- **Projetos:** Hub de Projetos com os projetos abertos e com vagas, filtro por interesse e o botão Novo projeto. Os detalhes mostram o responsável, as vagas e os interesses procurados, com os interesses em comum com o seu perfil. Neles, o estudante pede para participar, depois de um aviso sobre o compartilhamento do e-mail, e o responsável edita o título e a descrição, encerra o projeto ou o reabre, quando ele está fechado e tem vaga.
- **Perfil:** nome, curso e interesses do estudante, com as opções Editar perfil, Solicitações recebidas (aceitar ou recusar, com motivo; nos membros aceitos, o e-mail institucional, o botão Enviar e-mail e o botão Remover), Minhas solicitações, Meus projetos, Calendário acadêmico, Perguntas frequentes, Equipe ÁgoraHub, Privacidade e dados e Sair. Calendário, Perguntas e Equipe leem a API fake do repositório `agorahub-api` e guardam uma cópia no Firestore, mostrada quando a API está fora do ar.

Nas telas sem a barra, uma seta no topo volta para a tela anterior.

## Tecnologias

- Kotlin
- Jetpack Compose
- Android Studio
- Navigation Compose: navegação entre as telas (Aula 06)
- Coil: imagens das oportunidades carregadas da internet (Aula 01)
- Material Icons: ícones das telas (Aula 05)
- Desugaring de bibliotecas do Java: datas com `LocalDate` no Android 7 (seção 8.3 dos requisitos)
- Retrofit com Moshi: lê a API fake do repositório `agorahub-api` nas telas de consulta (Aula 09, D19 e D20)
- Coroutines: chamadas à internet sem travar a tela (Aulas 08 e 09, D19)
- ViewModel e StateFlow: padrão MVVM nas telas Mural, Hub de Projetos, Perfil, Perguntas frequentes, Calendário acadêmico e Equipe ÁgoraHub (D26)
- Firebase Authentication e Cloud Firestore: contas e dados do app (RNF12)

## Documentação

- [Requisitos](docs/requisitos.md): o que o app faz no MVP, o que fica para a versão completa e as decisões do projeto.
- [Iterações](docs/iteracoes.md): o que foi planejado e entregue em cada iteração.
- [Guia de desenvolvimento](docs/guia-desenvolvimento.md): passo a passo para trabalhar numa issue.
- [Padrões de projeto](docs/padroes-de-projeto.md): Singleton, Repository e MVVM no código do app, com diagramas.

## Como rodar o projeto

1. Clone o repositório:
```shell
   git clone https://github.com/frnnd95/agorahub-app.git
```
2. No Android Studio, abra **File › Open** e escolha a pasta `agorahub-app`.
3. Espere a sincronização do Gradle terminar.
4. Conecte um celular com a **Depuração USB** ativada ou inicie um emulador.
5. Clique em **Run ▶**.

**Resultado esperado:** o app abre na tela de abertura. Depois de entrar e completar o perfil, ele abre no Mural de Oportunidades, com a barra de navegação embaixo.

Se aparecer o erro `INSTALL_FAILED_USER_RESTRICTED`, ative **Instalar via USB** nas Opções do desenvolvedor.

### Firebase

O app usa o Firebase, no plano gratuito Spark, com o Authentication (e-mail e senha) e o Cloud Firestore. Para rodar o projeto:

- O arquivo `google-services.json` já está na pasta `app` do repositório. Não é preciso criar nem baixar outro.
- Na primeira sincronização, o Gradle baixa as bibliotecas do Firebase, então o computador precisa estar conectado à internet.
- Para ver ou alterar os dados, entre no [console do Firebase](https://console.firebase.google.com) com o email do AgoraHub.
- As regras do Firestore ficam no console, não no repositório. As regras em uso estão descritas na seção 9.4 do [documento de requisitos](docs/requisitos.md).

## Estrutura de pastas

```
app/src/main/java/br/edu/ifal/agorahub/
├── MainActivity.kt   → abre o app, mostra a barra de navegação e define as rotas das telas
├── data/             → classes que entregam os dados às telas (RNF16), os Repositories com a cópia da API no Firestore (D27), o RetrofitHelper e os dados de exemplo dos Previews
├── domain/           → classes que representam os dados do app, como Oportunidade
└── ui/
    ├── components/   → partes usadas dentro das telas, como o cartão da oportunidade e a barra de navegação
    ├── screen/       → telas do app (uma por arquivo) e, nas telas com MVVM, o ViewModel e o UiState de cada uma (D26)
    └── theme/        → cores, fontes e tema
```

## Equipe

Fernanda Tenório Silva · Jhully Walkyria Oliveira Santos · Jousiclécia Almeida dos Santos · Lucas Correia Costa Cardozo · Samuel Cassiano dos Santos