package com.example.jh_08907_fr.ui.screens.Carreras

import android.Manifest
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.jh_08907_fr.data.model.Carrera
import com.example.jh_08907_fr.location.UbicacionService
import com.example.jh_08907_fr.viewmodel.CarreraViewModel
import java.text.SimpleDateFormat
import java.util.Locale

private val AzulTaxiActivas = Color(0xFF17447D)
private val VerdeTaxiActivas = Color(0xFF16805B)
private val AmarilloTaxiActivas = Color(0xFFFFCC00)

@Composable
fun CarrerasActivasScreen(
    idUsuario: String,
    viewModel: CarreraViewModel,
    onRegresar: () -> Unit
) {

    val context = LocalContext.current

    val ubicacionService = remember {
        UbicacionService(context)
    }

    var carreraSeleccionada by remember {
        mutableStateOf<Carrera?>(null)
    }

    var barrioDestino by remember {
        mutableStateOf("")
    }

    var obteniendoUbicacion by remember {
        mutableStateOf(false)
    }

    var mensajeLocal by remember {
        mutableStateOf("")
    }

    LaunchedEffect(idUsuario) {
        viewModel.limpiarMensajes()
        viewModel.cargarCarrerasActivas(idUsuario)
    }

    // Solicitar permisos GPS
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->

        val concedido =
            permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (concedido) {
            carreraSeleccionada?.let { carrera ->
                obtenerUbicacionYFinalizar(
                    carrera,
                    barrioDestino,
                    ubicacionService,
                    viewModel,
                    idUsuario,
                    { obteniendoUbicacion = it },
                    { mensajeLocal = it }
                )
            }
        } else {
            mensajeLocal = "Necesitas conceder el permiso de ubicación."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Carreras activas",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AzulTaxiActivas
        )

        Text(
            text = "Carreras pendientes de finalización",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.cargando && viewModel.carrerasActivas.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = AzulTaxiActivas)
                Text("Consultando carreras...")
            }

        } else if (viewModel.carrerasActivas.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF3F6FA)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No tienes carreras activas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Text(
                        text = "Cuando registres una nueva carrera aparecerá aquí.",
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
                    items = viewModel.carrerasActivas,
                    key = { it.id }
                ) { carrera ->

                    CarreraActivaCard(
                        carrera = carrera,
                        seleccionada = carreraSeleccionada?.id == carrera.id,
                        barrioDestino = barrioDestino,
                        cargando = obteniendoUbicacion || viewModel.cargando,
                        onSeleccionar = {
                            carreraSeleccionada = carrera
                            barrioDestino = ""
                            mensajeLocal = ""
                        },
                        onBarrioChange = {
                            barrioDestino = it
                        },
                        onFinalizar = {

                            if (barrioDestino.isBlank()) {
                                mensajeLocal =
                                    "Escribe el barrio o colonia de destino."
                                return@CarreraActivaCard
                            }

                            mensajeLocal = ""

                            if (ubicacionService.tienePermisoUbicacion()) {

                                obtenerUbicacionYFinalizar(
                                    carrera,
                                    barrioDestino,
                                    ubicacionService,
                                    viewModel,
                                    idUsuario,
                                    { obteniendoUbicacion = it },
                                    { mensajeLocal = it }
                                )

                            } else {

                                carreraSeleccionada = carrera

                                permisoLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                    )
                }
            }
        }

        if (mensajeLocal.isNotBlank()) {
            Text(
                text = mensajeLocal,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        if (viewModel.error.isNotBlank()) {
            Text(
                text = viewModel.error,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (viewModel.mensaje.isNotBlank()) {
            Text(
                text = viewModel.mensaje,
                color = VerdeTaxiActivas,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Button(
                onClick = {
                    viewModel.cargarCarrerasActivas(idUsuario)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulTaxiActivas
                )
            ) {
                Text("Actualizar")
            }

            Button(
                onClick = onRegresar,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmarilloTaxiActivas,
                    contentColor = Color.Black
                )
            ) {
                Text("Regresar")
            }
        }
    }
}

@Composable
private fun CarreraActivaCard(
    carrera: Carrera,
    seleccionada: Boolean,
    barrioDestino: String,
    cargando: Boolean,
    onSeleccionar: () -> Unit,
    onBarrioChange: (String) -> Unit,
    onFinalizar: () -> Unit
) {

    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale("es", "HN"))
    }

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
                    color = AzulTaxiActivas
                )

                Text(
                    text = "ACTIVA",
                    color = VerdeTaxiActivas,
                    fontWeight = FontWeight.Bold
                )
            }

            Text("Placa: ${carrera.placa}")
            Text("Origen: ${carrera.barrioOrigen}")

            val fecha = carrera.fechaInicio?.toDate()

            Text(
                text = "Inicio: ${
                    fecha?.let { formatoFecha.format(it) } ?: "Sin fecha"
                }",
                color = Color.DarkGray
            )

            Button(
                onClick = onSeleccionar,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulTaxiActivas
                )
            ) {
                Text(
                    if (seleccionada) "Cancelar selección"
                    else "Seleccionar carrera"
                )
            }

            if (seleccionada) {

                OutlinedTextField(
                    value = barrioDestino,
                    onValueChange = onBarrioChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Barrio o colonia de destino")
                    },
                    placeholder = {
                        Text("Ej. Colonia Miraflores")
                    },
                    singleLine = true,
                    enabled = !cargando
                )

                Button(
                    onClick = onFinalizar,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !cargando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeTaxiActivas
                    )
                ) {

                    if (cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            color = Color.White
                        )
                    } else {
                        Text(
                            "FINALIZAR CARRERA",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// Obtener ubicación y finalizar la carrera seleccionada
private fun obtenerUbicacionYFinalizar(
    carrera: Carrera,
    barrioDestino: String,
    ubicacionService: UbicacionService,
    viewModel: CarreraViewModel,
    idUsuario: String,
    cambiarCargando: (Boolean) -> Unit,
    cambiarMensaje: (String) -> Unit
) {

    if (barrioDestino.isBlank()) {
        cambiarMensaje("Escribe el barrio o colonia de destino.")
        return
    }

    cambiarCargando(true)
    cambiarMensaje("")

    try {

        ubicacionService.obtenerUbicacionActual()
            .addOnSuccessListener { location: Location? ->

                cambiarCargando(false)

                if (location == null) {
                    cambiarMensaje("No se pudo obtener la ubicación GPS.")
                    return@addOnSuccessListener
                }

                viewModel.finalizarCarrera(
                    idCarrera = carrera.id,
                    idUsuario = idUsuario,
                    latitudDestino = location.latitude,
                    longitudDestino = location.longitude,
                    barrioDestino = barrioDestino.trim()
                )
            }
            .addOnFailureListener { excepcion ->

                cambiarCargando(false)

                cambiarMensaje(
                    excepcion.message ?: "Error al obtener ubicación."
                )
            }

    } catch (e: SecurityException) {

        cambiarCargando(false)
        cambiarMensaje("No tienes permiso para acceder al GPS.")
    }
}
