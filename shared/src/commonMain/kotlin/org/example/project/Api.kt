package org.example.project

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Dirección pública de tu backend en Railway.
const val BASE_URL = "https://backend-reportacolonia-production.up.railway.app"

// Modelos que coinciden con el JSON que devuelve tu API.
@Serializable
data class LoginRequest(val correo: String, val contrasena: String)

@Serializable
data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    val telefono: String? = null
)

@Serializable
data class LoginResponse(val token: String, val usuario: Usuario)

@Serializable
data class Categoria(
    val id: Int,
    val nombre: String,
    val descripcion: String? = null
)

@Serializable
data class Reporte(
    val id: Int,
    val usuario_id: Int,
    val ciudadano_nombre: String? = null,
    val categoria_id: Int,
    val categoria_nombre: String? = null,
    val titulo: String,
    val descripcion: String? = null,
    val foto_url: String? = null,
    val latitud: String,
    val longitud: String,
    val estado: String,
    val fecha_creacion: String? = null
)

@Serializable
data class CrearReporteRequest(
    val titulo: String,
    val descripcion: String? = null,
    val categoria_id: Int,
    val latitud: Double,
    val longitud: Double,
    val foto_base64: String? = null
)

@Serializable
data class CambiarEstadoRequest(val estado: String)

@Serializable
data class Notificacion(
    val id: Int,
    val reporte_id: Int,
    val mensaje: String,
    val leida: Int,
    val fecha: String? = null
)

@Serializable
data class NotificacionesResponse(
    val notificaciones: List<Notificacion>,
    val no_leidas: Int
)

// Cliente que consume los servicios de tu backend.
class ApiReportaColonia {

    private val cliente = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun login(correo: String, contrasena: String): LoginResponse {
        return cliente.post("$BASE_URL/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(correo, contrasena))
        }.body()
    }

    suspend fun categorias(token: String): List<Categoria> {
        return cliente.get("$BASE_URL/categorias") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun crearReporte(token: String, datos: CrearReporteRequest): Reporte {
        return cliente.post("$BASE_URL/reportes") {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(datos)
        }.body()
    }

    suspend fun misReportes(token: String): List<Reporte> {
        return cliente.get("$BASE_URL/reportes/mis-reportes") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun reportes(token: String): List<Reporte> {
        return cliente.get("$BASE_URL/reportes") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun cambiarEstado(token: String, reporteId: Int, estado: String): Reporte {
        return cliente.patch("$BASE_URL/reportes/$reporteId/estado") {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(CambiarEstadoRequest(estado))
        }.body()
    }

    suspend fun notificaciones(token: String): NotificacionesResponse {
        return cliente.get("$BASE_URL/notificaciones") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun marcarLeida(token: String, notificacionId: Int) {
        cliente.patch("$BASE_URL/notificaciones/$notificacionId/leer") {
            header("Authorization", "Bearer $token")
        }
    }
}