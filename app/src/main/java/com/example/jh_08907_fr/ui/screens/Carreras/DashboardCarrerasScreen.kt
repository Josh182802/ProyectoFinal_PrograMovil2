package com.example.jh_08907_fr.ui.screens.Carreras

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jh_08907_fr.viewmodel.CarreraViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val AzulTaxi = Color(0xFF17447D)
private val AmarilloTaxi = Color(0xFFFFCC00)
private val VerdeTaxi = Color(0xFF16805B)
private val FondoTarjeta = Color(0xFFF3F6FA)
private val TextoOscuro = Color(0xFF172B45)

@Composable
fun DashboardCarrerasScreen(
    idUsuario: String,
    viewModel: CarreraViewModel,
    onRegresar: () -> Unit
) {
    val contexto = LocalContext.current

    var fechaSeleccionada by remember {
        mutableStateOf(Date())
    }

    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale("es", "HN"))
    }

    // Cargar estadísticas cuando cambia el usuario o la fecha
    LaunchedEffect(idUsuario, fechaSeleccionada) {
        viewModel.cargarEstadisticas(
            idUsuario = idUsuario,
            fechaSeleccionada = fechaSeleccionada
        )
    }

    val estadisticas = viewModel.estadisticas

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {
            Text(
                text = "Dashboard de carreras",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = AzulTaxi
            )

            Text(
                text = "Indicadores de productividad del conductor",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = FondoTarjeta
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Fecha de consulta",
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatoFecha.format(fechaSeleccionada),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulTaxi
                        )

                        Button(
                            onClick = {
                                val calendario = Calendar.getInstance().apply {
                                    time = fechaSeleccionada
                                }

                                DatePickerDialog(
                                    contexto,
                                    { _, anio, mes, dia ->
                                        val nuevaFecha = Calendar.getInstance().apply {
                                            time = fechaSeleccionada
                                            set(Calendar.YEAR, anio)
                                            set(Calendar.MONTH, mes)
                                            set(Calendar.DAY_OF_MONTH, dia)
                                        }

                                        fechaSeleccionada = nuevaFecha.time
                                    },
                                    calendario.get(Calendar.YEAR),
                                    calendario.get(Calendar.MONTH),
                                    calendario.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzulTaxi
                            )
                        ) {
                            Text("Cambiar fecha")
                        }
                    }
                }
            }
        }

        item {
            if (viewModel.cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AzulTaxi)
                }
            }

            if (viewModel.error.isNotEmpty()) {
                Text(
                    text = viewModel.error,
                    color = Color.Red,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        item {
            Text(
                text = "Resumen general",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IndicadorCard(
                    titulo = "Finalizadas",
                    valor = estadisticas.totalFinalizadas.toString(),
                    color = VerdeTaxi,
                    modifier = Modifier.weight(1f)
                )

                IndicadorCard(
                    titulo = "Activas",
                    valor = estadisticas.carrerasActivas.toString(),
                    color = AzulTaxi,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IndicadorCard(
                    titulo = "Distancia total",
                    valor = String.format(
                        Locale.US,
                        "%.2f km",
                        estadisticas.distanciaTotalKm
                    ),
                    color = Color(0xFF7B4BB7),
                    modifier = Modifier.weight(1f)
                )

                IndicadorCard(
                    titulo = "Barrios visitados",
                    valor = estadisticas.barriosVisitados.size.toString(),
                    color = Color(0xFFE58A16),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Carreras iniciadas por hora",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulTaxi
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (estadisticas.carrerasPorHora.isEmpty()) {
                        Text(
                            text = "No hay carreras iniciadas en esta fecha.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    } else {
                        val cantidadMaxima =
                            estadisticas.carrerasPorHora.values.maxOrNull() ?: 1

                        estadisticas.carrerasPorHora
                            .toSortedMap()
                            .forEach { (hora, cantidad) ->

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "%02d:00",
                                            hora
                                        ),
                                        modifier = Modifier.width(55.dp),
                                        color = TextoOscuro,
                                        fontSize = 13.sp
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(18.dp)
                                            .background(
                                                FondoTarjeta,
                                                RoundedCornerShape(8.dp)
                                            )
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(
                                                    cantidad.toFloat() /
                                                            cantidadMaxima.toFloat()
                                                )
                                                .height(18.dp)
                                                .background(
                                                    AzulTaxi,
                                                    RoundedCornerShape(8.dp)
                                                )
                                        )
                                    }

                                    Text(
                                        text = cantidad.toString(),
                                        modifier = Modifier.width(30.dp),
                                        color = TextoOscuro,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                                    )
                                }
                            }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Barrios y colonias visitados",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulTaxi
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (estadisticas.barriosVisitados.isEmpty()) {
                        Text(
                            text = "Todavía no hay destinos registrados para esta fecha.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    } else {
                        estadisticas.barriosVisitados
                            .toList()
                            .sortedByDescending { it.second }
                            .forEach { (barrio, cantidad) ->

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = barrio,
                                        color = TextoOscuro,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Text(
                                        text = "$cantidad carreras",
                                        color = VerdeTaxi,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onRegresar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulTaxi
                )
            ) {
                Text(
                    text = "Regresar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun IndicadorCard(
    titulo: String,
    valor: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = titulo,
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = valor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
