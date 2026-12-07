package com.example.jh_08907_fr.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.jh_08907_fr.data.model.Carrera
import com.example.jh_08907_fr.data.repository.CarreraRepository
import com.example.jh_08907_fr.domain.model.EstadisticasCarreras
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Timestamp
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

class CarreraViewModel : ViewModel() {

    private val repository = CarreraRepository()

    // Estado de la interfaz
    var cargando by mutableStateOf(false)
        private set

    var mensaje by mutableStateOf("")
        private set

    var error by mutableStateOf("")
        private set

    // Listas de carreras
    var carrerasActivas by mutableStateOf<List<Carrera>>(emptyList())
        private set

    var historialCarreras by mutableStateOf<List<Carrera>>(emptyList())
        private set

    // Estadísticas del Dashboard
    var estadisticas by mutableStateOf(EstadisticasCarreras())
        private set

    // 1. Registrar una nueva carrera
    fun registrarCarrera(carrera: Carrera) {

        if (cargando) return

        cargando = true
        mensaje = ""
        error = ""

        repository.registrarCarrera(carrera)
            .addOnSuccessListener {

                cargando = false
                mensaje = "Carrera registrada correctamente"

                cargarCarrerasActivas(carrera.idUsuario)
            }
            .addOnFailureListener { excepcion ->

                cargando = false
                error = excepcion.message
                    ?: "No se pudo registrar la carrera"
            }
    }

    // 2. Consultar carreras activas
    fun cargarCarrerasActivas(idUsuario: String) {

        if (idUsuario.isBlank()) {
            error = "No se encontró el usuario"
            return
        }

        cargando = true
        error = ""

        repository.obtenerCarrerasActivas(idUsuario)
            .addOnSuccessListener { lista ->

                carrerasActivas = lista
                cargando = false
            }
            .addOnFailureListener { excepcion ->

                cargando = false
                error = excepcion.message
                    ?: "Error al consultar las carreras activas"
            }
    }

    // 3. Consultar historial
    fun cargarHistorial(idUsuario: String) {

        if (idUsuario.isBlank()) {
            error = "No se encontró el usuario"
            return
        }

        cargando = true
        error = ""

        repository.obtenerHistorial(idUsuario)
            .addOnSuccessListener { lista ->

                historialCarreras = lista
                cargando = false
            }
            .addOnFailureListener { excepcion ->

                cargando = false
                error = excepcion.message
                    ?: "Error al consultar el historial"
            }
    }

    // 4. Finalizar una carrera
    fun finalizarCarrera(
        idCarrera: String,
        idUsuario: String,
        latitudDestino: Double,
        longitudDestino: Double,
        barrioDestino: String
    ) {

        if (cargando) return

        if (idCarrera.isBlank()) {
            error = "Identificador de carrera inválido"
            return
        }

        cargando = true
        mensaje = ""
        error = ""

        repository.finalizarCarrera(
            idCarrera = idCarrera,
            latitudDestino = latitudDestino,
            longitudDestino = longitudDestino,
            barrioDestino = barrioDestino
        )
            .addOnSuccessListener { finalizada ->

                cargando = false

                if (finalizada) {
                    mensaje = "Carrera finalizada correctamente"

                    cargarCarrerasActivas(idUsuario)
                    cargarHistorial(idUsuario)
                } else {
                    error = "Esta carrera ya fue finalizada o no existe"
                }
            }
            .addOnFailureListener { excepcion ->

                cargando = false
                error = excepcion.message
                    ?: "No se pudo finalizar la carrera"
            }
    }

    // 5. Limpiar mensajes
    fun limpiarMensajes() {
        mensaje = ""
        error = ""
    }

    // 6. Cargar estadísticas del Dashboard
    fun cargarEstadisticas(
        idUsuario: String,
        fechaSeleccionada: Date
    ) {

        if (idUsuario.isBlank()) {
            error = "No se encontró el usuario"
            return
        }

        cargando = true
        error = ""

        val zonaHoraria = TimeZone.getTimeZone("America/Tegucigalpa")

        // Obtener el inicio del día seleccionado
        val calendario = Calendar.getInstance(zonaHoraria).apply {
            time = fechaSeleccionada
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val inicioDia = calendario.time

        // Obtener el inicio del día siguiente
        calendario.add(Calendar.DAY_OF_MONTH, 1)
        val inicioDiaSiguiente = calendario.time

        val timestampInicio = Timestamp(inicioDia)
        val timestampSiguiente = Timestamp(inicioDiaSiguiente)

        // Consultar carreras iniciadas
        val tareaIniciadas =
            repository.obtenerCarrerasIniciadasEnRango(
                idUsuario,
                timestampInicio,
                timestampSiguiente
            )

        // Consultar carreras finalizadas
        val tareaFinalizadas =
            repository.obtenerCarrerasFinalizadasEnRango(
                idUsuario,
                timestampInicio,
                timestampSiguiente
            )

        // Consultar carreras activas actuales
        val tareaActivas =
            repository.obtenerCarrerasActivas(idUsuario)

        // Esperar a que terminen las tres consultas
        Tasks.whenAllSuccess<List<Carrera>>(
            listOf(
                tareaIniciadas,
                tareaFinalizadas,
                tareaActivas
            )
        ).addOnSuccessListener { resultados ->

            val iniciadas = resultados[0]
            val finalizadas = resultados[1]
            val activas = resultados[2]

            // Agrupar carreras iniciadas por hora
            val carrerasPorHora = iniciadas
                .mapNotNull { carrera ->
                    carrera.fechaInicio?.let { fecha ->

                        Calendar.getInstance(zonaHoraria).apply {
                            time = fecha.toDate()
                        }.get(Calendar.HOUR_OF_DAY)
                    }
                }
                .groupingBy { it }
                .eachCount()

            // Contar barrios o colonias visitados
            val barriosVisitados = finalizadas
                .map { it.barrioDestino.trim() }
                .filter { it.isNotEmpty() }
                .groupingBy { it }
                .eachCount()

            // Sumar distancias de carreras finalizadas
            val distanciaTotal = finalizadas.sumOf {
                it.distanciaKm
            }

            // Actualizar estadísticas
            estadisticas = EstadisticasCarreras(
                totalFinalizadas = finalizadas.size,
                carrerasActivas = activas.size,
                carrerasPorHora = carrerasPorHora,
                distanciaTotalKm = distanciaTotal,
                barriosVisitados = barriosVisitados
            )

            cargando = false

        }.addOnFailureListener { excepcion ->

            error = excepcion.message
                ?: "No se pudieron cargar las estadísticas"

            cargando = false
        }
    }
}
