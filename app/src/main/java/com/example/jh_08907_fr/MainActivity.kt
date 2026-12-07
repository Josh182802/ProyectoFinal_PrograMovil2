package com.example.jh_08907_fr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jh_08907_fr.ui.screens.RegistroUsuarioScreen
import com.example.jh_08907_fr.ui.screens.LoginScreen
import com.example.jh_08907_fr.ui.screens.RegistroEquipoScreen
import com.example.jh_08907_fr.ui.screens.DashboardEquiposScreen

import com.example.jh_08907_fr.ui.screens.Carreras.NuevaCarreraScreen
import com.example.jh_08907_fr.ui.screens.Carreras.CarrerasActivasScreen
import com.example.jh_08907_fr.ui.screens.Carreras.HistorialCarrerasScreen
import com.example.jh_08907_fr.ui.screens.Carreras.DashboardCarrerasScreen

import com.example.jh_08907_fr.viewmodel.CarreraViewModel
import com.example.jh_08907_fr.ui.theme.JH_08907_FRTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            JH_08907_FRTheme {
                AplicacionPrincipal()
            }
        }
    }
}


@Composable
fun AplicacionPrincipal() {

    // CONTROL DE NAVEGACION
    var pantallaActual by remember {
        mutableStateOf("LOGIN")
    }

    // DATOS DEL USUARIO
    var idUsuario by remember {
        mutableStateOf("")
    }

    var nombreUsuario by remember {
        mutableStateOf("")
    }

    var placaUsuario by remember {
        mutableStateOf("")
    }

    // VIEWMODEL COMPARTIDO PARA EL MODULO DE CARRERAS
    val carreraViewModel: CarreraViewModel = viewModel()

    // CONTROL DEL BOTON ATRAS
    BackHandler(enabled = pantallaActual != "LOGIN") {

        when (pantallaActual) {

            "REGISTRO_USUARIO" -> {
                pantallaActual = "LOGIN"
            }

            "INICIO" -> {
                // Mantener el menú principal.
            }

            else -> {
                pantallaActual = "INICIO"
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            // BOTON REGRESAR
            if (
                pantallaActual == "REGISTRO" ||
                pantallaActual == "DASHBOARD" ||
                pantallaActual == "NUEVA_CARRERA" ||
                pantallaActual == "CARRERAS_ACTIVAS" ||
                pantallaActual == "HISTORIAL_CARRERAS" ||
                pantallaActual == "DASHBOARD_CARRERAS"
            ) {
                TextButton(
                    onClick = {
                        pantallaActual = "INICIO"
                    }
                ) {
                    Text("← Regresar al menú")
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {

                when (pantallaActual) {

                    // PANTALLA LOGIN
                    "LOGIN" -> {

                        LoginScreen(
                            onLoginCorrecto = { id, nombre, placa ->

                                idUsuario = id
                                nombreUsuario = nombre
                                placaUsuario = placa

                                pantallaActual = "INICIO"
                            },

                            onIrRegistro = {
                                pantallaActual = "REGISTRO_USUARIO"
                            }
                        )
                    }

                    // MENU PRINCIPAL
                    "INICIO" -> {

                        MenuPrincipal(
                            nombre = nombreUsuario,
                            placa = placaUsuario,

                            onRegistrar = {
                                pantallaActual = "REGISTRO"
                            },

                            onDashboard = {
                                pantallaActual = "DASHBOARD"
                            },

                            onRegistrarUsuario = {
                                pantallaActual = "REGISTRO_USUARIO"
                            },

                            onNuevaCarrera = {
                                pantallaActual = "NUEVA_CARRERA"
                            },

                            onCarrerasActivas = {
                                pantallaActual = "CARRERAS_ACTIVAS"
                            },

                            onHistorialCarreras = {
                                pantallaActual = "HISTORIAL_CARRERAS"
                            },

                            onDashboardCarreras = {
                                pantallaActual = "DASHBOARD_CARRERAS"
                            },

                            onCerrarSesion = {

                                // LIMPIAR DATOS
                                idUsuario = ""
                                nombreUsuario = ""
                                placaUsuario = ""

                                carreraViewModel.limpiarMensajes()

                                // REGRESAR AL LOGIN
                                pantallaActual = "LOGIN"
                            }
                        )
                    }

                    // REGISTRO DE EQUIPOS
                    "REGISTRO" -> {

                        RegistroEquipoScreen()
                    }

                    // DASHBOARD DE EQUIPOS
                    "DASHBOARD" -> {

                        DashboardEquiposScreen()
                    }

                    // REGISTRO DE USUARIOS
                    "REGISTRO_USUARIO" -> {

                        RegistroUsuarioScreen(
                            onRegistroExitoso = {
                                pantallaActual = "LOGIN"
                            },

                            onRegresar = {
                                pantallaActual = "LOGIN"
                            }
                        )
                    }

                    // NUEVA CARRERA
                    "NUEVA_CARRERA" -> {

                        NuevaCarreraScreen(
                            idUsuario = idUsuario,
                            placa = placaUsuario,
                            viewModel = carreraViewModel,
                            onRegresar = {
                                pantallaActual = "INICIO"
                            }
                        )
                    }

                    // CARRERAS ACTIVAS
                    "CARRERAS_ACTIVAS" -> {

                        CarrerasActivasScreen(
                            idUsuario = idUsuario,
                            viewModel = carreraViewModel,
                            onRegresar = {
                                pantallaActual = "INICIO"
                            }
                        )
                    }

                    // HISTORIAL DE CARRERAS
                    "HISTORIAL_CARRERAS" -> {

                        HistorialCarrerasScreen(
                            idUsuario = idUsuario,
                            viewModel = carreraViewModel,
                            onRegresar = {
                                pantallaActual = "INICIO"
                            }
                        )
                    }

                    // DASHBOARD DE PRODUCTIVIDAD
                    "DASHBOARD_CARRERAS" -> {

                        DashboardCarrerasScreen(
                            idUsuario = idUsuario,
                            viewModel = carreraViewModel,
                            onRegresar = {
                                pantallaActual = "INICIO"
                            }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun MenuPrincipal(
    nombre: String,
    placa: String,
    onRegistrar: () -> Unit,
    onDashboard: () -> Unit,
    onRegistrarUsuario: () -> Unit,
    onNuevaCarrera: () -> Unit,
    onCarrerasActivas: () -> Unit,
    onHistorialCarreras: () -> Unit,
    onDashboardCarreras: () -> Unit,
    onCerrarSesion: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // CABECERA DEL USUARIO
        Card(
            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(20.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF071E38),
                contentColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp),

                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "TaxiControl",

                    style = MaterialTheme.typography.headlineMedium,

                    color = Color(0xFFFFCC00),

                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.3f)
                )

                Text("Bienvenido, conductor")

                Text(
                    text = nombre,

                    style = MaterialTheme.typography.headlineSmall,

                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Placa: $placa",

                    color = Color(0xFFFFCC00)
                )
            }
        }

        Text(
            text = "Menú principal",

            style = MaterialTheme.typography.titleLarge
        )

        // MODULO DE CARRERAS
        Text(
            text = "Control de carreras",

            style = MaterialTheme.typography.titleMedium,

            color = Color(0xFF17447D),

            fontWeight = FontWeight.Bold
        )

        CardMenu(
            titulo = "Nueva carrera",
            descripcion = "Registrar una nueva carrera con GPS",
            color = Color(0xFF17447D),
            onClick = onNuevaCarrera
        )

        CardMenu(
            titulo = "Carreras activas",
            descripcion = "Consultar y finalizar carreras",
            color = Color(0xFF16805B),
            onClick = onCarrerasActivas
        )

        CardMenu(
            titulo = "Historial de carreras",
            descripcion = "Consultar carreras finalizadas",
            color = Color(0xFF17447D),
            onClick = onHistorialCarreras
        )

        CardMenu(
            titulo = "Dashboard de productividad",
            descripcion = "Consultar estadísticas de carreras",
            color = Color(0xFF16805B),
            onClick = onDashboardCarreras
        )

        HorizontalDivider()

        // MODULO DE EQUIPOS
        Text(
            text = "Control de equipos",

            style = MaterialTheme.typography.titleMedium,

            color = Color(0xFF17447D),

            fontWeight = FontWeight.Bold
        )

        CardMenu(
            titulo = "Registrar equipos",
            descripcion = "Agregar equipos al inventario",
            color = Color(0xFF17447D),
            onClick = onRegistrar
        )

        CardMenu(
            titulo = "Dashboard de equipos",
            descripcion = "Consultar indicadores de equipos",
            color = Color(0xFF16805B),
            onClick = onDashboard
        )

        // REGISTRAR USUARIO
        CardMenu(
            titulo = "Registrar usuario",
            descripcion = "Crear una nueva cuenta de conductor",
            color = Color(0xFF17447D),
            onClick = onRegistrarUsuario
        )

        Spacer(modifier = Modifier.height(16.dp))

        // CERRAR SESION
        OutlinedButton(
            onClick = onCerrarSesion,

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFB91C1C)
            )
        ) {

            Text("Cerrar sesión")
        }

        HorizontalDivider()

        Text(
            text = "UNICAH - DES",

            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = "Programación Móvil II",

            style = MaterialTheme.typography.bodySmall
        )
    }
}


// COMPONENTE REUTILIZABLE
@Composable
fun CardMenu(
    titulo: String,
    descripcion: String,
    color: Color,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = color,
            contentColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(24.dp)
        ) {

            Text(
                text = titulo,

                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(descripcion)
        }
    }
}


// PREVIEW DEL MENU
@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "id:pixel_6",
    name = "Menu principal"
)
@Composable
fun MenuPrincipalPreview() {

    JH_08907_FRTheme {

        MenuPrincipal(
            nombre = "JUAN PEREZ",
            placa = "HCH1234",

            onRegistrar = {},

            onDashboard = {},

            onRegistrarUsuario = {},

            onNuevaCarrera = {},

            onCarrerasActivas = {},

            onHistorialCarreras = {},

            onDashboardCarreras = {},

            onCerrarSesion = {}
        )
    }
}
