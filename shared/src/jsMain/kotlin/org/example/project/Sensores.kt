package org.example.project

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
actual fun BotonUbicacion(alObtener: (latitud: Double, longitud: Double) -> Unit) {
    Text("En la versión web escribe las coordenadas manualmente.")
}

@Composable
actual fun BotonFoto(alTomar: (fotoBase64: String?) -> Unit) {
    Text("La foto se toma desde la app móvil.")
}