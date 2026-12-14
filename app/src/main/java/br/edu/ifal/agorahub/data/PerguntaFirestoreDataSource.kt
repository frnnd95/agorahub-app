package br.edu.ifal.agorahub.data

import br.edu.ifal.agorahub.domain.Pergunta
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// Fonte local das Perguntas: cópia da API no Firestore (D27)
class PerguntaFirestoreDataSource {

    // Faz o papel do upsertAll do DAO da Aula 10
    suspend fun salvarTodas(perguntas: List<Pergunta>) {
        val banco = FirebaseFirestore.getInstance()
        val lote = banco.batch()
        for (item in perguntas) {
            // O id da API vira o identificador do documento (seção 9.8)
            lote.set(
                banco.collection("perguntas").document(item.id),
                mapOf("pergunta" to item.pergunta, "resposta" to item.resposta)
            )
        }
        // Ou grava tudo, ou nada; se falhar, lança uma exceção
        lote.commit().await()
    }

    suspend fun listarTodas(): List<Pergunta> {
        val resultado = FirebaseFirestore.getInstance()
            .collection("perguntas")
            .get()
            .await()
        // Documentos incompletos ficam de fora; a ordem segue o id da API
        return resultado.documents
            .mapNotNull { converter(it) }
            .sortedBy { it.id.toInt() }
    }

    // Documento do Firestore -> Pergunta
    private fun converter(doc: DocumentSnapshot): Pergunta? {
        return Pergunta(
            id = doc.id,
            pergunta = doc.getString("pergunta") ?: return null,
            resposta = doc.getString("resposta") ?: return null,
        )
    }
}