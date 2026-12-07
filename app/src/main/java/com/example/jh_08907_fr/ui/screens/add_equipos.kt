package com.example.jh_08907_fr.ui.screens

import androidx.compose.ui.tooling.preview.Preview
import com.example.jh_08907_fr.ui.theme.JH_08907_FRTheme
import androidx.compose.ui.platform.LocalInspectionMode
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.data.JoinedKey
import androidx.compose.ui.unit.dp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroEquipoScreen(
    modifier: Modifier = Modifier
) {
    val esPreview = LocalInspectionMode.current

    val db = remember(esPreview) {
        if (esPreview) null
        else FirebaseFirestore.getInstance()
    }

    var nombre by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var serie by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("Bueno") }
    var aniosUso by remember { mutableFloatStateOf(0f) }
    var asignado by remember { mutableStateOf(false) }

    var expandirMarca by remember { mutableStateOf(false) }
    var expandirModelo by remember { mutableStateOf(false) }

    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    val marcasModelos = mapOf(
        "Dell" to listOf(
            "Latitude 5420",
            "Inspiron 15",
            "OptiPlex 7090"
        ),
        "HP" to listOf(
            "ProBook 450",
            "EliteBook 840",
            "Pavilion 15"
        ),
        "Lenovo" to listOf(
            "ThinkPad E14",
            "ThinkCentre M70",
            "IdeaPad 3"
        )
    )

    val modelosDisponibles =
        marcasModelos[marca] ?: emptyList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Registro de equipos",
            style = MaterialTheme.typography.headlineSmall
        )

        // NOMBRE
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del equipo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // COMBOBOX MARCA
        ExposedDropdownMenuBox(
            expanded = expandirMarca,
            onExpandedChange = { expandirMarca = it }
        ) {
            OutlinedTextField(
                value = marca,
                onValueChange = {},
                readOnly = true,
                label = { Text("Marca") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expandirMarca
                    )
                },
                modifier = Modifier
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandirMarca,
                onDismissRequest = {
                    expandirMarca = false
                }
            ) {
                marcasModelos.keys.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            marca = opcion
                            modelo = ""
                            expandirMarca = false
                            expandirModelo = false
                        }
                    )
                }
            }
        }

        // COMBOBOX MODELO DEPENDIENTE
        ExposedDropdownMenuBox(
            expanded = expandirModelo,
            onExpandedChange = {
                if (marca.isNotEmpty()) {
                    expandirModelo = it
                }
            }
        ) {
            OutlinedTextField(
                value = modelo,
                onValueChange = {},
                readOnly = true,
                enabled = marca.isNotEmpty(),
                label = { Text("Modelo") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expandirModelo
                    )
                },
                modifier = Modifier
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandirModelo,
                onDismissRequest = {
                    expandirModelo = false
                }
            ) {
                modelosDisponibles.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            modelo = opcion
                            expandirModelo = false
                        }
                    )
                }
            }
        }

        // NÚMERO DE SERIE
        OutlinedTextField(
            value = serie,
            onValueChange = { serie = it },
            label = { Text("Número de serie") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // ESTADO
        Text(
            text = "Estado del equipo",
            style = MaterialTheme.typography.titleMedium
        )

        listOf("Bueno", "Regular", "Dañado")
            .forEach { opcion ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { estado = opcion },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = estado == opcion,
                        onClick = { estado = opcion }
                    )

                    Text(opcion)
                }
            }

        // SLIDER
        Text("Años de uso: ${aniosUso.toInt()}")

        Slider(
            value = aniosUso,
            onValueChange = { aniosUso = it },
            valueRange = 0f..10f,
            steps = 9
        )

        // SWITCH
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Equipo asignado")

            Switch(
                checked = asignado,
                onCheckedChange = {
                    asignado = it
                }
            )
        }

        // GUARDAR EN FIREBASE
        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !guardando,
            onClick = {

                if (
                    nombre.isBlank() ||
                    marca.isBlank() ||
                    modelo.isBlank() ||
                    serie.isBlank()
                ) {
                    mensaje =
                        "Complete todos los campos obligatorios"
                } else {

                    guardando = true
                    mensaje = "Guardando equipo..."

                    val equipo = hashMapOf(
                        "nombre" to nombre.trim(),
                        "marca" to marca,
                        "modelo" to modelo,
                        "serie" to serie.trim(),
                        "estado" to estado,
                        "aniosUso" to aniosUso.toInt(),
                        "asignado" to asignado,
                        "fechaRegistro" to Timestamp.now()
                    )

                    db!!.collection("equipos")
                        .add(equipo)
                        .addOnSuccessListener { documento ->

                            Log.d(
                                "FIREBASE_EQUIPOS",
                                "Equipo guardado: ${documento.id}"
                            )

                            mensaje =
                                "Equipo guardado correctamente"

                            nombre = ""
                            marca = ""
                            modelo = ""
                            serie = ""
                            estado = "Bueno"
                            aniosUso = 0f
                            asignado = false
                            guardando = false
                        }
                        .addOnFailureListener { error ->

                            Log.e(
                                "FIREBASE_EQUIPOS",
                                "Error al guardar",
                                error
                            )

                            mensaje =
                                "Error: ${error.message}"

                            guardando = false
                        }
                }
            }
        ) {
            Text(
                if (guardando)
                    "Guardando..."
                else
                    "Guardar equipo"
            )
        }

        if (mensaje.isNotEmpty()) {
            Text(
                text = mensaje,
                color =
                    if (mensaje.startsWith("Error"))
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary
            )
        }
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Registro de Equipos",
    device = "id:pixel_6"
)
@Composable
fun RegistroEquipoPreview() {
     JH_08907_FRTheme() {
        RegistroEquipoScreen()
    }
}