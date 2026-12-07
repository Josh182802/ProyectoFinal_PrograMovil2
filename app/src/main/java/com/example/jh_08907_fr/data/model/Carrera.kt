package com.example.jh_08907_fr.data.model

import com.google.firebase.Timestamp

data class Carrera(
    var id: String = "",
    var idUsuario: String = "",
    var placa: String = "",

    var estado: String = ESTADO_ACTIVA,

    var latitudOrigen: Double = 0.0,
    var longitudOrigen: Double = 0.0,
    var barrioOrigen: String = "",

    var latitudDestino: Double? = null,
    var longitudDestino: Double? = null,
    var barrioDestino: String = "",

    var fechaInicio: Timestamp? = null,
    var fechaFinalizacion: Timestamp? = null,

    var distanciaKm: Double = 0.0
) {
    companion object {
        const val ESTADO_ACTIVA = "ACTIVA"
        const val ESTADO_FINALIZADA = "FINALIZADA"
    }
}
