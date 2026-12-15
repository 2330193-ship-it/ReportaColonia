package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

fun etiquetaEstado(estado: String): String = when (estado) {
    "recibido" -> "Recibido"
    "en_proceso" -> "En proceso"
    "resuelto" -> "Resuelto"
    else -> estado
}

fun colorEstado(estado: String): Color = when (estado) {
    "recibido" -> Color(0xFFB26A00)
    "en_proceso" -> Color(0xFF1565C0)
    "resuelto" -> Color(0xFF2E7D32)
    else -> Color.Gray
}

@Composable
fun TarjetaReporte(reporte: Reporte, contenidoExtra: @Composable () -> Unit = {}) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    reporte.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    etiquetaEstado(reporte.estado),
                    color = colorEstado(reporte.estado),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(Modifier.height(4.dp))
            Text("Categoría: ${reporte.categoria_nombre ?: reporte.categoria_id}")
            if (!reporte.descripcion.isNullOrBlank()) Text(reporte.descripcion)
            if (!reporte.ciudadano_nombre.isNullOrBlank()) {
                Text("Ciudadano: ${reporte.ciudadano_nombre}")
            }
            Text(
                "Ubicación: ${reporte.latitud}, ${reporte.longitud}",
                style = MaterialTheme.typography.bodySmall
            )
            contenidoExtra()
        }
    }
}

@Composable
fun PantallaPrincipal(sesion: LoginResponse, alCerrarSesion: () -> Unit) {
    val api = remember { ApiReportaColonia() }
    val alcance = rememberCoroutineScope()
    var reportes by remember { mutableStateOf<List<Reporte>>(emptyList()) }
    var notificaciones by remember { mutableStateOf<List<Notificacion>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val esMunicipal = sesion.usuario.rol == "municipal"
    var mostrarFormulario by remember { mutableStateOf(false) }

    fun recargar() {
        cargando = true
        error = null
        alcance.launch {
            try {
                reportes = if (esMunicipal) {
                    api.reportes(sesion.token)
                } else {
                    api.misReportes(sesion.token)
                }
                if (!esMunicipal) {
                    notificaciones = api.notificaciones(sesion.token).notificaciones
                }
            } catch (e: Exception) {
                error = "No se pudieron cargar los datos. Revisa tu conexión."
            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(Unit) { recargar() }
    if (mostrarFormulario) {
        PantallaNuevoReporte(
            sesion = sesion,
            alCancelar = { mostrarFormulario = false },
            alCrear = {
                mostrarFormulario = false
                recargar()
            }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Hola, ${sesion.usuario.nombre}",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    if (esMunicipal) "Personal municipal" else "Ciudadano",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            OutlinedButton(onClick = alCerrarSesion) { Text("Salir") }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (esMunicipal) "Reportes recibidos" else "Mis reportes",
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = { recargar() }) { Text("Actualizar") }
            if (!esMunicipal) {
                Button(
                    onClick = { mostrarFormulario = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Nuevo reporte") }
                Spacer(Modifier.height(8.dp))
            }
        }
        if (cargando) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        }
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
        if (!cargando && reportes.isEmpty() && error == null) {
            Text(
                if (esMunicipal) "Todavía no hay reportes."
                else "Todavía no tienes reportes."
            )
        }
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(reportes) { reporte ->
                TarjetaReporte(reporte) {
                    if (esMunicipal && reporte.estado != "resuelto") {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (reporte.estado == "recibido") {
                                Button(onClick = {
                                    alcance.launch {
                                        try {
                                            api.cambiarEstado(
                                                sesion.token, reporte.id, "en_proceso"
                                            )
                                            recargar()
                                        } catch (e: Exception) {
                                            error = "No se pudo cambiar el estado."
                                        }
                                    }
                                }) { Text("En proceso") }
                            }
                            OutlinedButton(onClick = {
                                alcance.launch {
                                    try {
                                        api.cambiarEstado(
                                            sesion.token, reporte.id, "resuelto"
                                        )
                                        recargar()
                                    } catch (e: Exception) {
                                        error = "No se pudo cambiar el estado."
                                    }
                                }
                            }) { Text("Resuelto") }
                        }
                    }
                }
            }
            if (!esMunicipal && notificaciones.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(16.dp))
                    Text("Avisos", style = MaterialTheme.typography.titleMedium)
                }
                items(notificaciones) { aviso ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(aviso.mensaje)
                            if (aviso.leida == 0) {
                                TextButton(onClick = {
                                    alcance.launch {
                                        try {
                                            api.marcarLeida(sesion.token, aviso.id)
                                            recargar()
                                        } catch (e: Exception) {
                                        }
                                    }
                                }) { Text("Marcar como leído") }
                            }
                        }
                    }
                }
            }
        }
    }
}