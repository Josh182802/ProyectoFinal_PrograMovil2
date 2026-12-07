package com.example.jh_08907_fr.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jh_08907_fr.ui.theme.JH_08907_FRTheme
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun DashboardEquiposScreen(
    modifier: Modifier = Modifier
) {

    val esPreview = LocalInspectionMode.current

    var totalEquipos by remember {
        mutableStateOf(if (esPreview) 12 else 0)
    }

    var cargando by remember {
        mutableStateOf(!esPreview)
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    // CONSULTA A FIREBASE
    LaunchedEffect(Unit) {

        if (!esPreview) {

            val db = FirebaseFirestore.getInstance()

            db.collection("equipos")
                .get()
                .addOnSuccessListener { documentos ->

                    totalEquipos = documentos.size()
                    cargando = false

                }
                .addOnFailureListener { error ->

                    mensaje = "Error: ${error.message}"
                    cargando = false

                }
        }
    }

    // DISEÑO DE LA PANTALLA
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Dashboard de inventario",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Control de equipos informáticos"
        )

        // CARD TOTAL DE EQUIPOS
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF17447D),
                contentColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 6.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "Total de equipos registrados",
                    fontSize = 18.sp
                )

                if (cargando) {

                    CircularProgressIndicator(
                        color = Color.White
                    )

                } else {

                    Text(
                        text = if (mensaje.isEmpty())
                            totalEquipos.toString()
                        else "—",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Equipos almacenados en Firebase",
                    fontSize = 14.sp
                )
            }
        }

        if (mensaje.isNotEmpty()) {

            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// PREVIEW
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Dashboard de equipos",
    device = "id:pixel_6"
)
@Composable
fun DashboardEquiposPreview() {

    JH_08907_FRTheme() {
        DashboardEquiposScreen()
    }
}