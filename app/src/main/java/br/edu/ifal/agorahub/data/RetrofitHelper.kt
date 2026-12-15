package br.edu.ifal.agorahub.data

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

// object: uma única instância para o app inteiro (Singleton)
object RetrofitHelper {

    private val client = Retrofit.Builder()
        .baseUrl("https://fake-db-pi.vercel.app/dbfake/@l2s5L8npE64S/frnnd95/agorahub-api/")
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val perguntaApi: PerguntaApi = client.create(PerguntaApi::class.java)

    val calendarioApi: CalendarioApi = client.create(CalendarioApi::class.java)

    val equipeApi: EquipeApi = client.create(EquipeApi::class.java)
}