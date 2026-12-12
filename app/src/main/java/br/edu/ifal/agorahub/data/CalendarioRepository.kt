package br.edu.ifal.agorahub.data

import android.util.Log
import br.edu.ifal.agorahub.domain.EventoCalendario

// D26: o Repository decide de onde vêm os eventos (o AccommodationRepository da aula)
class CalendarioRepository(
    private val remoto: CalendarioApi,
    private val local: CalendarioFirestoreDataSource
) {
    // Como o findAll da aula: tenta a API e guarda no Firestore; se a API falhar, usa o Firestore
    suspend fun listarEventos(): List<EventoCalendario> {
        val eventos = try {
            remoto.listarEventos()
        } catch (e: Exception) {
            Log.e("CalendarioRepository", "API fora do ar; lendo do Firestore", e)
            val guardados = local.listarTodos()
            // Coleção vazia: não há o que mostrar, e a tela mostra a mensagem de erro
            if (guardados.isEmpty()) {
                throw e
            }
            return guardados
        }
        // A API respondeu: guarda a cópia. Se só a gravação falhar, a tela mostra o que veio da API
        try {
            local.salvarTodos(eventos)
        } catch (e: Exception) {
            Log.e("CalendarioRepository", "Não foi possível guardar o calendário no Firestore", e)
        }
        return eventos
    }
}
