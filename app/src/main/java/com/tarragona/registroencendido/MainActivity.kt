package com.tarragona.registroencendido

import android.content.Context
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tarragona.registroencendido.ui.theme.APKEncendidoTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            APKEncendidoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantallaConfiguracion(
                        modifier = Modifier.padding(innerPadding),
                        context = this
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaConfiguracion(modifier: Modifier = Modifier, context: Context) {
    val prefs = context.getSharedPreferences("config", Context.MODE_PRIVATE)
    var nombreEquipo by remember { mutableStateOf(prefs.getString("nombre_equipo", "") ?: "") }
    var estado by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(modifier = modifier.fillMaxSize().padding(24.dp)) {
        Text(
            text = "Configuración inicial del equipo",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = nombreEquipo,
            onValueChange = { nombreEquipo = it },
            label = { Text("Ej: KIOSKO-01") },
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
        )

        Button(
            onClick = {
                val nombre = nombreEquipo.trim()
                if (nombre.isEmpty()) {
                    estado = "Por favor ingresá un nombre para el equipo"
                    return@Button
                }

                prefs.edit().putString("nombre_equipo", nombre).apply()
                estado = "Guardado. Enviando registro de prueba..."

                scope.launch {
                    try {
                        val idEquipo = Settings.Secure.getString(
                            context.contentResolver,
                            Settings.Secure.ANDROID_ID
                        )
                        val formato = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                        val fechaHora = formato.format(Date())

                        val registro = RegistroRequest(
                            id_equipo = idEquipo,
                            nombre_equipo = nombre,
                            fecha_hora_equipo = fechaHora
                        )

                        val respuesta = RetrofitClient.api.enviarRegistro(registro)

                        estado = if (respuesta.isSuccessful) {
                            "✅ Registro enviado correctamente"
                        } else {
                            "⚠️ Error del servidor: código ${respuesta.code()}"
                        }
                    } catch (e: Exception) {
                        estado = "❌ Error de conexión: ${e.message}"
                    }
                }
            },
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Guardar y probar envío")
        }

        Text(
            text = estado,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}