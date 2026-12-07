package com.example.jh_08907_fr.data.repository

import com.example.jh_08907_fr.data.model.Carrera
import com.google.android.gms.tasks.Task
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class CarreraRepository {

    private val db = FirebaseFirestore.getInstance()

    private val coleccion = db.collection("carreras")

    // 1. Registrar una nueva carrera
    fun registrarCarrera(carrera: Carrera): Task<String> {

        val documento = coleccion.document()

        carrera.id = documento.id
        carrera.estado = Carrera.ESTADO_ACTIVA
        carrera.fechaInicio = Timestamp.now()

        return documento.set(carrera).continueWith { tarea ->

            if (!tarea.isSuccessful) {
                throw tarea.exception
                    ?: Exception("No se pudo registrar la carrera")
            }

            documento.id
        }
    }

    // 2. Consultar carreras activas de un conductor
    fun obtenerCarrerasActivas(
        idUsuario: String
    ): Task<List<Carrera>> {

        return coleccion
            .whereEqualTo("idUsuario", idUsuario)
            .whereEqualTo("estado", Carrera.ESTADO_ACTIVA)
            .orderBy("fechaInicio", Query.Direction.DESCENDING)
            .get()
            .continueWith { tarea ->

                if (!tarea.isSuccessful) {
                    throw tarea.exception
                        ?: Exception("Error al consultar carreras activas")
                }

                tarea.result.documents.mapNotNull { documento ->
                    documento.toObject(Carrera::class.java)?.apply {
                        id = documento.id
                    }
                }
            }
    }

    // 3. Consultar historial de un conductor
    fun obtenerHistorial(
        idUsuario: String
    ): Task<List<Carrera>> {

        return coleccion
            .whereEqualTo("idUsuario", idUsuario)
            .whereEqualTo("estado", Carrera.ESTADO_FINALIZADA)
            .orderBy("fechaFinalizacion", Query.Direction.DESCENDING)
            .get()
            .continueWith { tarea ->

                if (!tarea.isSuccessful) {
                    throw tarea.exception
                        ?: Exception("Error al consultar el historial")
                }

                tarea.result.documents.mapNotNull { documento ->
                    documento.toObject(Carrera::class.java)?.apply {
                        id = documento.id
                    }
                }
            }
    }

    // 4. Finalizar una carrera individual
    fun finalizarCarrera(
        idCarrera: String,
        latitudDestino: Double,
        longitudDestino: Double,
        barrioDestino: String
    ): Task<Boolean> {

        val documento = coleccion.document(idCarrera)

        return db.runTransaction { transaccion ->

            val snapshot = transaccion.get(documento)

            if (!snapshot.exists()) {
                return@runTransaction false
            }

            val estado = snapshot.getString("estado")

            // Evitar finalizar una carrera más de una vez
            if (estado != Carrera.ESTADO_ACTIVA) {
                return@runTransaction false
            }

            val latitudOrigen =
                snapshot.getDouble("latitudOrigen") ?: 0.0

            val longitudOrigen =
                snapshot.getDouble("longitudOrigen") ?: 0.0

            val distancia = calcularDistancia(
                latitudOrigen,
                longitudOrigen,
                latitudDestino,
                longitudDestino
            )

            transaccion.update(
                documento,
                mapOf(
                    "estado" to Carrera.ESTADO_FINALIZADA,
                    "latitudDestino" to latitudDestino,
                    "longitudDestino" to longitudDestino,
                    "barrioDestino" to barrioDestino,
                    "fechaFinalizacion" to Timestamp.now(),
                    "distanciaKm" to distancia
                )
            )

            true
        }
    }

    // Calcular distancia aproximada mediante Haversine
    private fun calcularDistancia(
        latitudOrigen: Double,
        longitudOrigen: Double,
        latitudDestino: Double,
        longitudDestino: Double
    ): Double {

        val radioTierra = 6371.0

        val diferenciaLatitud = Math.toRadians(
            latitudDestino - latitudOrigen
        )

        val diferenciaLongitud = Math.toRadians(
            longitudDestino - longitudOrigen
        )

        val a = Math.sin(diferenciaLatitud / 2).let {
            it * it
        } + Math.cos(Math.toRadians(latitudOrigen)) *
                Math.cos(Math.toRadians(latitudDestino)) *
                Math.sin(diferenciaLongitud / 2).let {
                    it * it
                }

        val c = 2 * Math.atan2(
            Math.sqrt(a),
            Math.sqrt(1 - a)
        )

        return radioTierra * c
    }

    fun obtenerCarrerasIniciadasEnRango(
        idUsuario: String,
        inicioDia: Timestamp,
        inicioDiaSiguiente: Timestamp
    ): Task<List<Carrera>> {
        return coleccion
            .whereEqualTo("idUsuario", idUsuario)
            .whereGreaterThanOrEqualTo("fechaInicio", inicioDia)
            .whereLessThan("fechaInicio", inicioDiaSiguiente)
            .get()
            .continueWith { tarea ->
                tarea.result.documents.mapNotNull { documento ->
                    documento.toObject(Carrera::class.java)?.apply {
                        id = documento.id
                    }
                }
            }
    }

    fun obtenerCarrerasFinalizadasEnRango(
        idUsuario: String,
        inicioDia: Timestamp,
        inicioDiaSiguiente: Timestamp
    ): Task<List<Carrera>> {
        return coleccion
            .whereEqualTo("idUsuario", idUsuario)
            .whereEqualTo("estado", Carrera.ESTADO_FINALIZADA)
            .whereGreaterThanOrEqualTo("fechaFinalizacion", inicioDia)
            .whereLessThan("fechaFinalizacion", inicioDiaSiguiente)
            .get()
            .continueWith { tarea ->
                tarea.result.documents.mapNotNull { documento ->
                    documento.toObject(Carrera::class.java)?.apply {
                        id = documento.id
                    }
                }
            }
    }
}
