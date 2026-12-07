package com.example.jh_08907_fr.domain.model

data class EstadisticasCarreras(

    // Total de carreras finalizadas durante el día
    val totalFinalizadas: Int = 0,

    // Carreras que actualmente siguen activas
    val carrerasActivas: Int = 0,

    // Cantidad de carreras iniciadas por cada hora
    // Ejemplo: 8 = 3 carreras iniciadas a las 8:00 a. m.
    val carrerasPorHora: Map<Int, Int> = emptyMap(),

    // Suma de las distancias aproximadas del día
    val distanciaTotalKm: Double = 0.0,

    // Cantidad de visitas por barrio o colonia
    val barriosVisitados: Map<String, Int> = emptyMap()
)
