package br.edu.ifal.agorahub.data

import br.edu.ifal.agorahub.domain.EventoCalendario
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// D27: fonte local do Calendário, a cópia da API na coleção "calendario" do Firestore
class CalendarioFirestoreDataSource {

    // Grava todos os eventos de uma vez (o upsertAll do DAO da aula)
    suspend fun salvarTodos(eventos: List<EventoCalendario>) {
        val banco = FirebaseFirestore.getInstance()
        val lote = banco.batch()
        for (evento in eventos) {
            // Um documento por evento, com o id da API como identificador
            val documento = banco.collection("calendario").document(evento.id)
            lote.set(documento, mapOf("data" to evento.data, "evento" to evento.evento))
        }
        // Ou grava tudo, ou nada (D25)
        lote.commit().await()
    }

    // Lê todos os eventos guardados, na ordem da API
    suspend fun listarTodos(): List<EventoCalendario> {
        val resultado = FirebaseFirestore.getInstance()
            .collection("calendario")
            .get()
            .await()
        // O Firestore devolve em ordem de texto ("1", "10", "11"...); o toInt() volta à ordem da API
        return resultado.documents
            .mapNotNull { converter(it) }
            .sortedBy { it.id.toInt() }
    }

    // Documento do Firestore para EventoCalendario; incompleto vira null
    private fun converter(doc: DocumentSnapshot): EventoCalendario? {
        return EventoCalendario(
            id = doc.id,
            data = doc.getString("data") ?: return null,
            evento = doc.getString("evento") ?: return null
        )
    }
}
