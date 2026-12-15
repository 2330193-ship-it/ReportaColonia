package org.example.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun App() {
    MaterialTheme {
        var sesion by remember { mutableStateOf<LoginResponse?>(null) }
        val sesionActual = sesion
        if (sesionActual == null) {
            PantallaLogin { sesion = it }
        } else {
            PantallaPrincipal(sesionActual) { sesion = null }
        }
    }
}