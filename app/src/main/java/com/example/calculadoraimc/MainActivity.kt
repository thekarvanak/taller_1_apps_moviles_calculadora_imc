package com.example.calculadoraimc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calculadoraimc.ui.theme.CalculadoraIMCTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraIMCTheme {
                ImcScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImcScreen() {
    var nombre by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Calculadora de IMC") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ResultadoImc(
                nombre = nombre,
                peso = peso,
                altura = altura,
                snackbarHostState = snackbarHostState,
                onCalcular = { resultado = it }
            )
        }
    ) { innerPadding ->
        FormularioImc(
            innerPadding = innerPadding,
            nombre = nombre,
            peso = peso,
            altura = altura,
            resultado = resultado,
            onNombreChange = { nombre = it },
            onPesoChange = { peso = it },
            onAlturaChange = { altura = it }
        )
    }
}

@Composable
fun ResultadoImc(
    nombre: String,
    peso: String,
    altura: String,
    snackbarHostState: SnackbarHostState,
    onCalcular: (String) -> Unit
) {
    val scope = rememberCoroutineScope()

    FloatingActionButton(
        onClick = {
            val resultado = calcularResultadoImc(nombre, peso, altura)
            onCalcular(resultado)

            val esValido = nombre.isNotBlank() && peso.isNotBlank() && altura.isNotBlank() &&
                peso.toFloatOrNull() != null && altura.toFloatOrNull() != null &&
                altura.toFloatOrNull()!! > 0

            val mensaje = if (esValido) {
                "Cálculo realizado correctamente"
            } else {
                "Ingrese datos válidos"
            }

            scope.launch {
                snackbarHostState.showSnackbar(mensaje)
            }
        }
    ) {
        Text("Calcular")
    }
}

@Composable
fun FormularioImc(
    innerPadding: PaddingValues,
    nombre: String,
    altura: String,
    peso: String,
    resultado: String,
    onNombreChange: (String) -> Unit,
    onAlturaChange: (String) -> Unit,
    onPesoChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .padding(innerPadding)
            .padding(16.dp)
            .fillMaxSize()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        CampoTexto("Nombre", nombre, onNombreChange)

        Spacer(modifier = Modifier.height(16.dp))
        CampoFloat("Altura", altura, onAlturaChange)

        Spacer(modifier = Modifier.height(16.dp))
        CampoFloat("Peso", peso, onPesoChange)

        Spacer(modifier = Modifier.height(16.dp))
        Text(resultado)
    }
}

@Composable
fun CampoFloat(
    label: String,
    valor: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun CampoTexto(
    label: String,
    valor: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth()
    )
}

fun calcularImc(peso: Float, altura: Float): Float {
    return peso / (altura * altura)
}

fun calcularResultadoImc(nombre: String, peso: String, altura: String): String {
    if(nombre.isBlank() || peso.isBlank() || altura.isBlank()) {
        return "Debe diligenciar todos los campos obligatorios"
    }

    val pesoFloat = peso.toFloatOrNull()
    val alturaFloat = altura.toFloatOrNull()

    if(pesoFloat == null || alturaFloat == null || alturaFloat <= 0) {
        return "Por favor ingrese valores numéricos válidos"
    }

    val imc = calcularImc(pesoFloat, alturaFloat)
    return "El resultado de IMC es: %.2f".format(imc)
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CalculadoraIMCTheme {
        Greeting("Android")
    }
}