package com.tarragona.registroencendido

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class RegistroRequest(
    val id_equipo: String,
    val nombre_equipo: String,
    val fecha_hora_equipo: String
)

interface RegistroApi {
    @POST("registro")
    suspend fun enviarRegistro(@Body registro: RegistroRequest): Response<Unit>
}