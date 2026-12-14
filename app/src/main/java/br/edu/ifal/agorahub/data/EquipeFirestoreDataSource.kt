package br.edu.ifal.agorahub.data

import br.edu.ifal.agorahub.domain.Integrante
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// D27: fonte local da Equipe, a cópia da API na coleção "equipe" do Firestore
class EquipeFirestoreDataSource {

    // Grava todos os integrantes de uma vez (o upsertAll do DAO da aula)
    suspend fun salvarTodos(integrantes: List<Integrante>) {
        val banco = FirebaseFirestore.getInstance()
        val lote = banco.batch()
        for (integrante in integrantes) {
            // Um documento por integrante, com o id da API como identificador
            val documento = banco.collection("equipe").document(integrante.id)
            lote.set(documento, mapOf(
                "nome" to integrante.nome,
                "foto" to integrante.foto,
                "papel" to integrante.papel
            ))
        }
        lote.commit().await()
    }

    // Lê todos os integrantes guardados, na ordem da API
    suspend fun listarTodos(): List<Integrante> {
        val resultado = FirebaseFirestore.getInstance()
            .collection("equipe")
            .get()
            .await()
        return resultado.documents
            .mapNotNull { converter(it) }
            .sortedBy { it.id.toInt() }
    }

    // Documento incompleto vira null; a foto é opcional
    private fun converter(doc: DocumentSnapshot): Integrante? {
        return Integrante(
            id = doc.id,
            nome = doc.getString("nome") ?: return null,
            foto = doc.getString("foto"),
            papel = doc.getString("papel") ?: return null
        )
    }
}
