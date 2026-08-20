package com.tarragona.registroencendido  // ajustá a tu paquete real

import android.content.Context
import android.provider.Settings
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegistroWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // ID único del dispositivo (persistente entre encendidos)
            val idEquipo = Settings.Secure.getString(
                applicationContext.contentResolver,
                Settings.Secure.ANDROID_ID
            )

            // Nombre del kiosko guardado localmente (lo configuramos en el próximo paso)
            val prefs = applicationContext.getSharedPreferences("config", Context.MODE_PRIVATE)
            val nombreEquipo = prefs.getString("nombre_equipo", "SIN-CONFIGURAR") ?: "SIN-CONFIGURAR"

            // Fecha y hora actual del dispositivo, en formato ISO
            val formato = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val fechaHora = formato.format(Date())

            val registro = RegistroRequest(
                id_equipo = idEquipo,
                nombre_equipo = nombreEquipo,
                fecha_hora_equipo = fechaHora
            )

            val respuesta = RetrofitClient.api.enviarRegistro(registro)

            if (respuesta.isSuccessful) {
                Result.success()
            } else {
                Result.retry()  // WorkManager reintenta automáticamente más tarde
            }
        } catch (e: Exception) {
            Result.retry()  // por ejemplo, si no hay red todavía al bootear
        }
    }
}