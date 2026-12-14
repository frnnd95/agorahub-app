package br.edu.ifal.agorahub.data

import android.util.Log
import br.edu.ifal.agorahub.domain.Integrante

// D26: o Repository decide de onde vêm os integrantes (o AccommodationRepository da aula)
class EquipeRepository(
    private val remoto: EquipeApi,
    private val local: EquipeFirestoreDataSource
) {
    // Como o findAll da aula: tenta a API e guarda no Firestore; se a API falhar, usa o Firestore
    suspend fun listarIntegrantes(): List<Integrante> {
        val integrantes = try {
            remoto.listarIntegrantes()
        } catch (e: Exception) {
            Log.e("EquipeRepository", "API fora do ar; lendo do Firestore", e)
            val guardados = local.listarTodos()
            // Coleção vazia: não há o que mostrar, e a tela mostra a mensagem de erro
            if (guardados.isEmpty()) {
                throw e
            }
            return guardados
        }
        // A API respondeu: guarda a cópia. Se só a gravação falhar, a tela mostra o que veio da API
        try {
            local.salvarTodos(integrantes)
        } catch (e: Exception) {
            Log.e("EquipeRepository", "Não foi possível guardar a equipe no Firestore", e)
        }
        return integrantes
    }
}
