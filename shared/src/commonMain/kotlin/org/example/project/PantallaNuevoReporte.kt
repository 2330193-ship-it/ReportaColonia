package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaNuevoReporte(
    sesion: LoginResponse,
    alCancelar: () -> Unit,
    alCrear: () -> Unit
) {
    val api = remember { ApiReportaColonia() }
    val alcance = rememberCoroutineScope()
    var categorias by remember { mutableStateOf<List<Categoria>>(emptyList()) }
    var categoriaSeleccionada by remember { mutableStateOf<Categoria?>(null) }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var latitud by remember { mutableStateOf("20.0841") }
    var longitud by remember { mutableStateOf("-98.3699") }
    var fotoBase64 by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            categorias = api.categorias(sesion.token)
            categoriaSeleccionada = categorias.firstOrNull()
        } catch (e: Exception) {
            error = "No se pudieron cargar las categorías."
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Nuevo reporte", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título del problema") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Text("Categoría", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categorias.forEach { categoria ->
                FilterChip(
                    selected = categoriaSeleccionada?.id == categoria.id,
                    onClick = { categoriaSeleccionada = categoria },
                    label = { Text(categoria.nombre) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Ubicación", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = latitud,
            onValueChange = { latitud = it },
            label = { Text("Latitud") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = longitud,
            onValueChange = { longitud = it },
            label = { Text("Longitud") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        BotonUbicacion { lat, lon ->
            latitud = lat.toString()
            longitud = lon.toString()
        }
        Spacer(Modifier.height(16.dp))
        Text("Foto del problema", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        BotonFoto { fotoBase64 = it }
        if (fotoBase64 != null) {
            Spacer(Modifier.height(8.dp))
            Text("Foto lista para enviar.")
        }
        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                val categoria = categoriaSeleccionada
                val lat = latitud.toDoubleOrNull()
                val lon = longitud.toDoubleOrNull()
                if (categoria == null || lat == null || lon == null) {
                    error = "Revisa la categoría y las coordenadas."
                } else {
                    enviando = true
                    error = null
                    alcance.launch {
                        try {
                            api.crearReporte(
                                sesion.token,
                                CrearReporteRequest(
                                    titulo = titulo.trim(),
                                    descripcion = descripcion.trim().ifBlank { null },
                                    categoria_id = categoria.id,
                                    latitud = lat,
                                    longitud = lon,
                                    foto_base64 = fotoBase64
                                )
                            )
                            alCrear()
                        } catch (e: Exception) {
                            error = "No se pudo enviar el reporte. Revisa tu conexión."
                        } finally {
                            enviando = false
                        }
                    }
                }
            },
            enabled = !enviando && titulo.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (enviando) CircularProgressIndicator() else Text("Enviar reporte")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = alCancelar, modifier = Modifier.fillMaxWidth()) {
            Text("Cancelar")
        }
    }
}