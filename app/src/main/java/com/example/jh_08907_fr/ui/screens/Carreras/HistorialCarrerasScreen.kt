package com.example.jh_08907_fr.ui.screens.Carreras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jh_08907_fr.data.model.Carrera
import com.example.jh_08907_fr.viewmodel.CarreraViewModel
import java.text.SimpleDateFormat
import java.util.Locale

private val AzulHistorial = Color(0xFF17447D)
private val VerdeHistorial = Color(0xFF16805B)
private val AmarilloHistorial = Color(0xFFFFCC00)

@Composable
fun HistorialCarrerasScreen(
    idUsuario: String,
    viewModel: CarreraViewModel,
    onRegresar: () -> Unit
) {

    LaunchedEffect(idUsuario) {
        viewModel.cargarHistorial(idUsuario)
    }

    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale("es", "HN"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Historial de carreras",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AzulHistorial
        )

        Text(
            text = "Consulta tus carreras finalizadas",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.cargando && viewModel.historialCarreras.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = AzulHistorial)
                Text("Consultando historial...")
            }

        } else if (viewModel.historialCarreras.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF3F6FA)
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No hay carreras finalizadas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Text(
                        text = "Las carreras que finalices aparecerán aquí.",
                        color = Color.Gray
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = viewModel.historialCarreras,
                    key = { it.id }
                ) { carrera ->

                    CarreraHistorialCard(
                        carrera = carrera,
                        formatoFecha = formatoFecha
                    )
                }
            }
        }

        if (viewModel.error.isNotBlank()) {
            Text(
                text = viewModel.error,
                color = Color.Red,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Button(
                onClick = {
                    viewModel.cargarHistorial(idUsuario)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulHistorial
                )
            ) {
                Text("Actualizar")
            }

            Button(
                onClick = onRegresar,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmarilloHistorial,
                    contentColor = Color.Black
                )
            ) {
                Text("Regresar")
            }
        }
    }
}

@Composable
private fun CarreraHistorialCard(
    carrera: Carrera,
    formatoFecha: SimpleDateFormat
) {

    val fechaInicio = carrera.fechaInicio?.toDate()
    val fechaFinalizacion = carrera.fechaFinalizacion?.toDate()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3F6FA)
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Carrera ${carrera.id.take(8)}",
                    fontWeight = FontWeight.Bold,
                    color = AzulHistorial
                )

                Text(
                    text = "FINALIZADA",
                    color = VerdeHistorial,
                    fontWeight = FontWeight.Bold
                )
            }

            Text("Placa: ${carrera.placa}")

            Text(
                text = "Origen: ${carrera.barrioOrigen}",
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "Destino: ${carrera.barrioDestino}",
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "Inicio: ${
                    fechaInicio?.let {
                        formatoFecha.format(it)
                    } ?: "Sin fecha"
                }",
                fontSize = 13.sp,
                color = Color.DarkGray
            )

            Text(
                text = "Finalización: ${
                    fechaFinalizacion?.let {
                        formatoFecha.format(it)
                    } ?: "Sin fecha"
                }",
                fontSize = 13.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Distancia aproximada: ${
                    String.format(Locale.US, "%.2f", carrera.distanciaKm)
                } km",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeHistorial
            )
        }
    }
}
