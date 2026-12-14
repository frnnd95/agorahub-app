package br.edu.ifal.agorahub.data

import br.edu.ifal.agorahub.domain.EventoCalendario
import retrofit2.http.GET

interface CalendarioApi {
    @GET("calendario")
    suspend fun listarEventos(): List<EventoCalendario>
}