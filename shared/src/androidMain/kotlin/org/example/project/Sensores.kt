package org.example.project

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream

private fun obtenerUbicacionActual(
    contexto: Context,
    alObtener: (Double, Double) -> Unit
) {
    val administrador =
        contexto.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val proveedores = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER
    )
    var ultima: Location? = null
    for (proveedor in proveedores) {
        try {
            val ubicacion = administrador.getLastKnownLocation(proveedor)
            if (ubicacion != null &&
                (ultima == null || ubicacion.time > ultima.time)
            ) {
                ultima = ubicacion
            }
        } catch (e: SecurityException) {
        }
    }
    if (ultima != null) {
        alObtener(ultima.latitude, ultima.longitude)
        return
    }
    val escuchador = object : LocationListener {
        override fun onLocationChanged(ubicacion: Location) {
            alObtener(ubicacion.latitude, ubicacion.longitude)
            try {
                administrador.removeUpdates(this)
            } catch (e: SecurityException) {
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(
            proveedor: String?, estado: Int, extras: Bundle?
        ) {
        }

        override fun onProviderEnabled(proveedor: String) {}
        override fun onProviderDisabled(proveedor: String) {}
    }
    for (proveedor in proveedores) {
        try {
            administrador.requestLocationUpdates(
                proveedor, 0L, 0f, escuchador, Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
        } catch (e: IllegalArgumentException) {
        }
    }
}

@Composable
actual fun BotonUbicacion(alObtener: (latitud: Double, longitud: Double) -> Unit) {
    val contexto = LocalContext.current
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) obtenerUbicacionActual(contexto, alObtener)
    }
    OutlinedButton(onClick = {
        val permiso = contexto.checkSelfPermission(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            obtenerUbicacionActual(contexto, alObtener)
        } else {
            lanzadorPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }) {
        Text("Usar mi ubicación GPS")
    }
}

@Composable
actual fun BotonFoto(alTomar: (fotoBase64: String?) -> Unit) {
    val lanzadorCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { foto: Bitmap? ->
        if (foto == null) {
            alTomar(null)
        } else {
            val salida = ByteArrayOutputStream()
            foto.compress(Bitmap.CompressFormat.JPEG, 80, salida)
            val base64 =
                Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
            alTomar(base64)
        }
    }
    OutlinedButton(onClick = { lanzadorCamara.launch(null) }) {
        Text("Tomar foto")
    }
}