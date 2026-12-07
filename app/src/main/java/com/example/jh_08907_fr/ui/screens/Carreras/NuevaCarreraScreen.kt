package com.example.jh_08907_fr.ui.screens.Carreras

import android.Manifest
import android.content.Context
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jh_08907_fr.data.model.Carrera
import com.example.jh_08907_fr.location.UbicacionService
import com.example.jh_08907_fr.viewmodel.CarreraViewModel

private val AzulTaxi = Color(0xFF17447D)
private val AmarilloTaxi = Color(0xFFFFCC00)

@Composable
fun NuevaCarreraScreen(
    idUsuario: String,
    placa: String,
    viewModel: CarreraViewModel,
    onRegresar: () -> Unit
) {

    val context = LocalContext.current
    val ubicacionService = remember {
        UbicacionService(context)
    }

    var barrioOrigen by remember {
        mutableStateOf("")
    }

    var obteniendoUbicacion by remember {
        mutableStateOf(false)
    }

    var mensajeLocal by remember {
        mutableStateOf("")
    }

    var ubicacionPendiente by remember {
        mutableStateOf(false)
    }

    var carreraRegistrada by remember {
        mutableStateOf(false)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.limpiarMensajes()
        }
    }

    fun obtenerUbicacion(contexto: Context) {

        if (!ubicacionService.tienePermisoUbicacion()) {
            mensajeLocal = "Debes conceder el permiso de ubicación."
            return
        }

        obteniendoUbicacion = true
        mensajeLocal = ""

        try {
            ubicacionService.obtenerUbicacionActual()
                .addOnSuccessListener { location: Location? ->

                    obteniendoUbicacion = false

                    if (location == null) {
                        mensajeLocal =
                            "No se pudo obtener la ubicación. Comprueba que el GPS esté activado."
                        return@addOnSuccessListener
                    }

                    if (barrioOrigen.isBlank()) {
                        mensajeLocal =
                            "Escribe el barrio o colonia de origen."
                        return@addOnSuccessListener
                    }

                    val carrera = Carrera(
                        idUsuario = idUsuario,
                        placa = placa,
                        estado = Carrera.ESTADO_ACTIVA,
                        latitudOrigen = location.latitude,
                        longitudOrigen = location.longitude,
                        barrioOrigen = barrioOrigen.trim()
                    )

                    viewModel.registrarCarrera(carrera)
                    mensajeLocal = ""
                }
                .addOnFailureListener { excepcion ->

                    obteniendoUbicacion = false

                    mensajeLocal = excepcion.message
                        ?: "Error al obtener la ubicación."
                }

        } catch (e: SecurityException) {

            obteniendoUbicacion = false
            mensajeLocal = "No tienes permisos de ubicación."
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->

        val concedido =
            permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (concedido) {
            obtenerUbicacion(context)
        } else {
            ubicacionPendiente = false
            mensajeLocal = "Debes conceder el permiso para registrar una carrera."
        }
    }

    // Mostrar los mensajes del ViewModel
    LaunchedEffect(viewModel.mensaje, viewModel.error) {
        if (viewModel.mensaje == "Carrera registrada correctamente") {
            carreraRegistrada = true
            mensajeLocal = viewModel.mensaje
        } else if (viewModel.mensaje.isNotBlank()) {
            carreraRegistrada = false
            mensajeLocal = viewModel.mensaje
        }

        if (viewModel.error.isNotBlank()) {
            carreraRegistrada = false
            mensajeLocal = viewModel.error
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "TaxiControl",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = AzulTaxi
        )

        Text(
            text = "REGISTRO DE NUEVA CARRERA",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF3F6FA)
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Text(
                    text = "Información del conductor",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulTaxi
                )

                Text(
                    text = "Placa del taxi: $placa",
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Lugar de origen",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulTaxi
                )

                OutlinedTextField(
                    value = barrioOrigen,
                    onValueChange = {
                        barrioOrigen = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Barrio o colonia de origen")
                    },
                    placeholder = {
                        Text("Ej. Colonia Kennedy")
                    },
                    singleLine = true,
                    enabled = !viewModel.cargando && !obteniendoUbicacion
                )

                Text(
                    text = "La ubicación GPS se capturará automáticamente al registrar la carrera.",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )

                Button(
                    onClick = {

                        if (idUsuario.isBlank() || placa.isBlank()) {
                            mensajeLocal =
                                "No se encontró la información del conductor."
                            return@Button
                        }

                        if (barrioOrigen.isBlank()) {
                            mensajeLocal =
                                "Escribe el barrio o colonia de origen."
                            return@Button
                        }

                        mensajeLocal = ""
                        viewModel.limpiarMensajes()

                        if (ubicacionService.tienePermisoUbicacion()) {
                            obtenerUbicacion(context)
                        } else {
                            ubicacionPendiente = true

                            permisoLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !viewModel.cargando && !obteniendoUbicacion,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulTaxi,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    if (obteniendoUbicacion || viewModel.cargando) {

                        CircularProgressIndicator(
                            modifier = Modifier.height(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                        Text(
                            text = "  Registrando carrera..."
                        )

                    } else {

                        Text(
                            text = "REGISTRAR CARRERA",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (mensajeLocal.isNotBlank()) {
                    Text(
                        text = mensajeLocal,
                        color = if (viewModel.error.isNotBlank()) {
                            MaterialTheme.colorScheme.error
                        } else {
                            AzulTaxi
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (carreraRegistrada) {
                    Text(
                        text = "Estado: carrera registrada como ACTIVA",
                        color = Color(0xFF16805B),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onRegresar,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmarilloTaxi,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "REGRESAR",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
