
package com.example.jh_08907_fr.ui.screens

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jh_08907_fr.ui.security.PasswordUtils
import com.example.jh_08907_fr.ui.theme.JH_08907_FRTheme
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onLoginCorrecto: (String, String, String) -> Unit = { _, _, _ -> },
    onIrRegistro: () -> Unit = {}
) {
    val esPreview = LocalInspectionMode.current

    var placa by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var mostrarClave by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    val db = remember {
        if (!esPreview) FirebaseFirestore.getInstance() else null
    }

    val handler = remember {
        Handler(Looper.getMainLooper())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "TaxiControl",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF17447D)
        )

        Text("Control de carreras con GPS")

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    "Iniciar sesión",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = placa,
                    onValueChange = {
                        placa = it.uppercase(Locale.ROOT)
                    },
                    label = { Text("Placa del vehículo") },
                    placeholder = { Text("HAA1234") },
                    singleLine = true,
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters
                    )
                )

                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    visualTransformation = if (mostrarClave)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                mostrarClave = !mostrarClave
                            }
                        ) {
                            Text(
                                if (mostrarClave) "Ocultar" else "Ver"
                            )
                        }
                    }
                )

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !cargando && !esPreview,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFCC00),
                        contentColor = Color(0xFF071E38)
                    ),
                    onClick = {

                        mensaje = ""

                        val placaFinal = placa.trim()
                            .uppercase(Locale.ROOT)

                        if (placaFinal.isBlank() || clave.isBlank()) {
                            mensaje = "Completa todos los campos"
                            return@Button
                        }

                        val firestore = db

                        if (firestore == null) {
                            mensaje = "Firestore no está disponible"
                            return@Button
                        }

                        cargando = true

                        val claveIngresada = clave

                        firestore.collection("usuarios")
                            .document(placaFinal)
                            .get()
                            .addOnSuccessListener { documento ->

                                if (!documento.exists()) {
                                    cargando = false
                                    mensaje = "Placa o contraseña incorrecta"
                                    return@addOnSuccessListener
                                }

                                val activo = documento.getBoolean("activo")
                                    ?: false

                                if (!activo) {
                                    cargando = false
                                    mensaje = "Esta cuenta está desactivada"
                                    return@addOnSuccessListener
                                }

                                val salt = documento.getString("salt")
                                val hashGuardado = documento.getString("clave")

                                if (salt.isNullOrBlank() ||
                                    hashGuardado.isNullOrBlank()
                                ) {
                                    cargando = false
                                    mensaje =
                                        "La cuenta no tiene una contraseña válida"
                                    return@addOnSuccessListener
                                }

                                val nombre = documento.getString("nombre")
                                    ?: "Conductor"

                                val placaRegistrada =
                                    documento.getString("placa")
                                        ?: placaFinal

                                Thread {

                                    val claveCorrecta = try {
                                        PasswordUtils.verificarClave(
                                            claveIngresada,
                                            salt,
                                            hashGuardado
                                        )
                                    } catch (e: Exception) {
                                        false
                                    }

                                    handler.post {

                                        cargando = false

                                        if (claveCorrecta) {
                                            clave = ""

                                            onLoginCorrecto(
                                                documento.id,
                                                nombre,
                                                placaRegistrada
                                            )
                                        } else {
                                            mensaje =
                                                "Placa o contraseña incorrecta"
                                        }
                                    }

                                }.start()
                            }
                            .addOnFailureListener { error ->

                                cargando = false

                                mensaje =
                                    "No se pudo consultar Firestore: ${error.localizedMessage}"
                            }
                    }
                ) {
                    if (cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color(0xFF071E38),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "INICIAR SESIÓN",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (mensaje.isNotEmpty()) {
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                HorizontalDivider()

                Text(
                    "¿No tienes una cuenta?",
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                OutlinedButton(
                    onClick = onIrRegistro,
                    enabled = !cargando && !esPreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("CREAR CUENTA")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Universidad Católica de Honduras - DES",
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )

        Text(
            "Programación Móvil II",
            fontSize = 12.sp
        )

        Text(
            "Versión 1.0.0",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginPreview() {
    JH_08907_FRTheme {
        LoginScreen()
    }
}
