package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun PantallaLogin(alIngresar: (LoginResponse) -> Unit) {
    val api = remember { ApiReportaColonia() }
    val alcance = rememberCoroutineScope()
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun intentarLogin(correoLogin: String, contrasenaLogin: String) {
        cargando = true
        error = null
        alcance.launch {
            try {
                val respuesta = api.login(correoLogin.trim(), contrasenaLogin)
                alIngresar(respuesta)
            } catch (e: Exception) {
                error = "No se pudo iniciar sesión. Revisa tu correo, tu contraseña y tu conexión a internet."
            } finally {
                cargando = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ReportaColonia", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("Reporta problemas de tu colonia y sigue su atención")
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) {
            Spacer(Modifier.height(16.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { intentarLogin(correo, contrasena) },
            enabled = !cargando && correo.isNotBlank() && contrasena.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (cargando) CircularProgressIndicator() else Text("Ingresar")
        }
        Spacer(Modifier.height(32.dp))
        Text("Acceso rápido para la demostración")
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { intentarLogin("ciudadano@reportacolonia.mx", "demo1234") },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Entrar como ciudadano") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { intentarLogin("municipal@reportacolonia.mx", "demo1234") },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Entrar como personal municipal") }
    }
}