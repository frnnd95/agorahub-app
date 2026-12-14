package br.edu.ifal.agorahub.data

import br.edu.ifal.agorahub.domain.Pergunta

// Repository com duas fontes, como o AccommodationRepository da Aula 10 (D27)
class PerguntaRepository(
    private val remoto: PerguntaApi,
    private val local: PerguntaFirestoreDataSource
) {
    suspend fun listarPerguntas(): List<Pergunta> {
        var perguntas: List<Pergunta>
        try {
            // API primeiro; a lista recebida vira a cópia no Firestore
            perguntas = remoto.listarPerguntas()
            local.salvarTodas(perguntas)
        } catch (e: Exception) {
            // API falhou: usa a cópia do Firestore
            perguntas = local.listarTodas()
            if (perguntas.isEmpty()) {
                // Sem cópia: a tela mostra a mensagem de erro
                throw IllegalStateException("Sem cópia das perguntas no Firestore")
            }
        }
        return perguntas
    }
}