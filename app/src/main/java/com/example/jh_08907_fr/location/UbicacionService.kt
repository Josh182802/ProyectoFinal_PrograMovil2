package com.example.jh_08907_fr.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task

class UbicacionService(
    private val context: Context
) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    // 1. Comprobar si el dispositivo tiene permisos GPS
    fun tienePermisoUbicacion(): Boolean {

        val permisoPreciso = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val permisoAproximado = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return permisoPreciso || permisoAproximado
    }

    // 2. Obtener la ubicación actual del dispositivo
    @SuppressLint("MissingPermission")
    fun obtenerUbicacionActual(): Task<Location> {

        if (!tienePermisoUbicacion()) {
            throw SecurityException(
                "No se han concedido los permisos de ubicación"
            )
        }

        val cancellationTokenSource = CancellationTokenSource()

        return fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        )
    }
}
