
package com.example.jh_08907_fr.ui.screens

import android.os.Handler
import android.os.Looper
import android.util.Patterns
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

@Composable
fun RegistroUsuarioScreen(
    onRegistroExitoso: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val esPreview = LocalInspectionMode.current

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var placa by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }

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
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "TaxiControl",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF17447D)
        )

        Text("Registro de nuevos conductores")

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Text(
                    "Crear cuenta",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !cargando
                )

                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    placeholder = { Text("ejemplo@gmail.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !cargando,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                OutlinedTextField(
                    value = placa,
                    onValueChange = {
                        placa = it.uppercase(Locale.ROOT)
                    },
                    label = { Text("Placa del vehículo") },
                    placeholder = { Text("HAA1234") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !cargando,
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

                OutlinedTextField(
                    value = confirmarClave,
                    onValueChange = { confirmarClave = it },
                    label = { Text("Confirmar contraseña") },
                    singleLine = true,
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation()
                )

                Button(
                    onClick = {
                        mensaje = ""

                        val placaFinal = placa.trim()
                            .uppercase(Locale.ROOT)

                        val nombreFinal = nombre.trim()
                        val correoFinal = correo.trim()

                        when {
                            nombreFinal.isBlank() ||
                                    correoFinal.isBlank() ||
                                    placaFinal.isBlank() ||
                                    clave.isBlank() ||
                                    confirmarClave.isBlank() -> {
                                mensaje = "Completa todos los campos"
                            }

                            !Patterns.EMAIL_ADDRESS
                                .matcher(correoFinal).matches() -> {
                                mensaje = "Ingresa un correo válido"
                            }

                            placaFinal.length < 5 ||
                                    placaFinal.none { it.isLetter() } ||
                                    placaFinal.none { it.isDigit() } -> {
                                mensaje = "Ingresa una placa válida"
                            }

                            clave.length < 6 -> {
                                mensaje =
                                    "La contraseña debe tener al menos 6 caracteres"
                            }

                            clave != confirmarClave -> {
                                mensaje = "Las contraseñas no coinciden"
                            }

                            else -> {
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

                                        if (documento.exists()) {
                                            cargando = false
                                            mensaje =
                                                "Esta placa ya está registrada"
                                        } else {

                                            Thread {
                                                try {
                                                    val salt =
                                                        PasswordUtils.generarSalt()

                                                    val hash =
                                                        PasswordUtils.generarHash(
                                                            claveIngresada,
                                                            salt
                                                        )

                                                    val datosUsuario =
                                                        hashMapOf<String, Any>(
                                                            "activo" to true,
                                                            "clave" to hash,
                                                            "salt" to salt,
                                                            "correo" to correoFinal,
                                                            "fechaRegistro" to
                                                                    FieldValue.serverTimestamp(),
                                                            "nombre" to nombreFinal,
                                                            "numeroTaxi" to 0,
                                                            "placa" to placaFinal,
                                                            "rol" to "conductor",
                                                            "usuario" to placaFinal
                                                        )

                                                    handler.post {
                                                        firestore.collection("usuarios")
                                                            .document(placaFinal)
                                                            .set(datosUsuario)
                                                            .addOnSuccessListener {

                                                                cargando = false

                                                                nombre = ""
                                                                correo = ""
                                                                placa = ""
                                                                clave = ""
                                                                confirmarClave = ""

                                                                mensaje = ""

                                                                onRegistroExitoso()
                                                            }
                                                            .addOnFailureListener { error ->
                                                                cargando = false
                                                                mensaje =
                                                                    "Error al guardar: ${error.localizedMessage}"
                                                            }
                                                    }

                                                } catch (e: Exception) {
                                                    handler.post {
                                                        cargando = false
                                                        mensaje =
                                                            "Error al proteger la contraseña: ${e.localizedMessage}"
                                                    }
                                                }
                                            }.start()
                                        }
                                    }
                                    .addOnFailureListener { error ->
                                        cargando = false
                                        mensaje =
                                            "Error al consultar Firestore: ${error.localizedMessage}"
                                    }
                            }
                        }
                    },
                    enabled = !cargando && !esPreview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFCC00),
                        contentColor = Color(0xFF071E38)
                    )
                ) {
                    if (cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color(0xFF071E38)
                        )
                    } else {
                        Text(
                            "REGISTRAR USUARIO",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (mensaje.isNotEmpty()) {
                    Text(
                        mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                TextButton(
                    onClick = onRegresar,
                    enabled = !cargando && !esPreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ya tengo una cuenta - Iniciar sesión")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Universidad Católica de Honduras - DES",
            fontSize = 13.sp
        )

        Text(
            "Programación Móvil II",
            fontSize = 12.sp
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegistroUsuarioPreview() {
    JH_08907_FRTheme {
        RegistroUsuarioScreen()
    }
}
