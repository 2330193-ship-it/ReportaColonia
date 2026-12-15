package org.example.project

import androidx.compose.runtime.Composable

// Botón que obtiene la ubicación GPS del dispositivo.
@Composable
expect fun BotonUbicacion(alObtener: (latitud: Double, longitud: Double) -> Unit)

// Botón que toma una foto con la cámara y la entrega en base64.
@Composable
expect fun BotonFoto(alTomar: (fotoBase64: String?) -> Unit)