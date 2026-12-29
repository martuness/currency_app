package com.example.currencyconverter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import android.content.Context
import android.os.Build
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import kotlinx.coroutines.withContext
import java.net.URL
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import com.example.currencyconverter.ui.theme.leerMonedas
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale
import androidx.navigation.NavController
import java.util.Date


@OptIn(ExperimentalMaterial3Api::class)



@Composable
fun Window01(navController: NavController) {

    val context = LocalContext.current

    // Lista de monedas
    var monedas by remember {
        mutableStateOf<List<Pair<String, Double>>>(
            listOf("Euro (EUR)" to 1.0)
        )
    }

    // Monedas seleccionadas
    var monedaOrigen by remember {
        mutableStateOf("Euro (EUR)")
    }

    var monedaDestino by remember {
        mutableStateOf("Euro (EUR)")
    }

    // Cantidad y resultado
    var cantidad by remember {
        mutableStateOf("1")
    }

    var resultado by remember {
        mutableStateOf("")
    }

    // Estado de los desplegables
    var desplegableOrigen by remember {
        mutableStateOf(false)
    }

    var desplegableDestino by remember {
        mutableStateOf(false)
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    // Leer monedas desde Monedas.kt
    LaunchedEffect(Unit) {

        val datos = leerMonedas(context)

        monedas = listOf("Euro (EUR)" to 1.0) + datos

        if (monedas.size > 1) {
            monedaDestino = monedas[1].first
        }

        cargando = false
    }

    // Obtener tipos de cambio seleccionados
    val tasaOrigen = monedas.find {
        it.first == monedaOrigen
    }?.second ?: 0.0

    val tasaDestino = monedas.find {
        it.first == monedaDestino
    }?.second ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Título
        Text(
            text = "Conversor de divisas",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(25.dp))

        // MONEDA DE ORIGEN
        Text(
            text = "Moneda de origen",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        ExposedDropdownMenuBox(
            expanded = desplegableOrigen,
            onExpandedChange = {
                desplegableOrigen = !desplegableOrigen
            }
        ) {

            OutlinedTextField(
                value = monedaOrigen,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .menuAnchor(
                        type = ExposedDropdownMenuAnchorType.PrimaryEditable
                    )
                    .fillMaxWidth(),

                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = desplegableOrigen
                    )
                }
            )

            ExposedDropdownMenu(
                expanded = desplegableOrigen,
                onDismissRequest = {
                    desplegableOrigen = false
                }
            ) {

                monedas.forEach { moneda ->

                    DropdownMenuItem(
                        text = {
                            Text(moneda.first)
                        },
                        onClick = {
                            monedaOrigen = moneda.first
                            desplegableOrigen = false
                            resultado = ""
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CANTIDAD
        Text(
            text = "Cantidad a convertir",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = cantidad,
            onValueChange = {
                cantidad = it
                resultado = ""
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            label = {
                Text("Introduce una cantidad")
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        // MONEDA DE DESTINO
        Text(
            text = "Moneda de destino",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        ExposedDropdownMenuBox(
            expanded = desplegableDestino,
            onExpandedChange = {
                desplegableDestino = !desplegableDestino
            }
        ) {

            OutlinedTextField(
                value = monedaDestino,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .menuAnchor(
                        type = ExposedDropdownMenuAnchorType.PrimaryEditable
                    )
                    .fillMaxWidth(),

                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = desplegableDestino
                    )
                }
            )

            ExposedDropdownMenu(
                expanded = desplegableDestino,
                onDismissRequest = {
                    desplegableDestino = false
                }
            ) {

                monedas.forEach { moneda ->

                    DropdownMenuItem(
                        text = {
                            Text(moneda.first)
                        },
                        onClick = {
                            monedaDestino = moneda.first
                            desplegableDestino = false
                            resultado = ""
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // BOTÓN CONVERTIR
        Button(
            onClick = {

                val valorCantidad = cantidad
                    .replace(",", ".")
                    .toDoubleOrNull()

                if (
                    valorCantidad != null &&
                    valorCantidad >= 0 &&
                    tasaOrigen > 0 &&
                    tasaDestino > 0
                ) {

                    val conversion =
                        valorCantidad / tasaOrigen * tasaDestino

                    resultado = String.format(
                        Locale.getDefault(),
                        "%.4f",
                        conversion
                    )

                } else {

                    resultado = "Introduce una cantidad válida"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            enabled = !cargando && monedas.isNotEmpty()
        ) {

            Text(
                text = "Convertir",
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        // INDICADOR DE CARGA
        if (cargando) {
            CircularProgressIndicator()
        }

        // RESULTADO DE LA CONVERSIÓN
        if (resultado.isNotEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),

                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Resultado de la conversión",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = resultado,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = monedaDestino,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // GRÁFICO DE BARRAS
        if (
            resultado.isNotEmpty() &&
            tasaOrigen > 0 &&
            tasaDestino > 0
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {

                GraficoComparacion(
                    monedaOrigen = monedaOrigen,
                    monedaDestino = monedaDestino,
                    tasaOrigen = tasaOrigen,
                    tasaDestino = tasaDestino
                )
            }
        }
    }
}


// GRÁFICO DE COMPARACIÓN DE MONEDAS
@Composable
fun GraficoComparacion(
    monedaOrigen: String,
    monedaDestino: String,
    tasaOrigen: Double,
    tasaDestino: Double
) {

    val maximo = maxOf(tasaOrigen, tasaDestino)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        Text(
            text = "Comparación de monedas",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Unidades de moneda por cada 1 EUR",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // BARRA DE MONEDA DE ORIGEN
        Text(
            text = monedaOrigen,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = String.format(
                LocalLocale.current.platformLocale,
                "%.4f",
                tasaOrigen
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth(
                        (tasaOrigen / maximo)
                            .toFloat()
                            .coerceIn(0f, 1f)
                    )
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // BARRA DE MONEDA DE DESTINO
        Text(
            text = monedaDestino,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = String.format(
                LocalLocale.current.platformLocale,
                "%.4f",
                tasaDestino
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth(
                        (tasaDestino / maximo)
                            .toFloat()
                            .coerceIn(0f, 1f)
                    )
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.tertiary)
            )
        }
    }
}







@RequiresApi(Build.VERSION_CODES.O)
fun obtenerFechaDescarga(milisegundos: Long): String {
    val fecha = java.time.Instant.ofEpochMilli(milisegundos)
        .atZone(java.time.ZoneId.systemDefault())

    return fecha.format(
        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Window02(navController: NavController) {

    val context = LocalContext.current

    var monedas by remember {
        mutableStateOf<List<Pair<String, Double>>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var fechaDescarga by remember {
        mutableStateOf("Sin descargar")
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->

        if (uri != null) {

            try {

                context.contentResolver.openOutputStream(uri)?.use { output ->

                    val contenido = buildString {

                        append("TIPOS DE CAMBIO RESPECTO AL EURO\n")
                        append("================================\n\n")
                        append("Euro (EUR) : 1.0000\n\n")

                        monedas.forEach { moneda ->
                            append("${moneda.first} : ${moneda.second}\n")
                        }
                    }

                    output.write(contenido.toByteArray(Charsets.UTF_8))
                }

                Toast.makeText(
                    context,
                    "Archivo guardado correctamente",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {

                Toast.makeText(
                    context,
                    "Error al guardar el archivo",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // CARGAR DATOS Y FECHA DEL CSV
    LaunchedEffect(Unit) {

        val archivo = context.getFileStreamPath("tipos_cambio.csv")

        if (archivo.exists()) {

            fechaDescarga = obtenerFechaDescarga(
                archivo.lastModified()
            )
        }

        monedas = listOf("Euro (EUR)" to 1.0) +
                leerMonedas(context)

        cargando = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        // TÍTULO Y FECHA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Tipos de cambio",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Column(
                horizontalAlignment = Alignment.End
            ) {

                Text(
                    text = "Última descarga",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = fechaDescarga,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tipos de cambio respecto al euro",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(20.dp))

        // LISTA DE MONEDAS
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            if (cargando) {

                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

            } else if (monedas.isEmpty()) {

                item {
                    Text(
                        text = "No hay datos disponibles. Descarga primero los tipos de cambio.",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

            } else {

                items(monedas) { moneda ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = moneda.first,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = String.format(
                                    LocalLocale.current.platformLocale,
                                    "%.4f",
                                    moneda.second
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        // BOTÓN PARA GUARDAR LOS DATOS
        Button(
            onClick = {

                if (monedas.isNotEmpty()) {

                    launcher.launch("tipos_cambio.txt")

                } else {

                    Toast.makeText(
                        context,
                        "No hay datos para guardar",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            enabled = !cargando
        ) {

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Descargar tipos de cambio",
                fontSize = 16.sp
            )
        }
    }
}


@Composable
fun Window03(
    navController: NavController,
    modoOscuro: Boolean,
    cambiarTema: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Modo oscuro",
                color = MaterialTheme.colorScheme.onBackground
            )

            Checkbox(
                checked = modoOscuro,
                onCheckedChange = {
                    cambiarTema()
                }
            )
        }

        Button(onClick = { }) {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()

            var mensaje by remember { mutableStateOf("") }
            var descargando by remember { mutableStateOf(false) }

            Button(
                onClick = {
                    scope.launch {
                        descargando = true

                        mensaje = try {
                            descargarCSV(context)
                        } catch (e: Exception) {
                            "Error al descargar el CSV"
                        }

                        descargando = false
                    }
                },
                enabled = !descargando
            ) {
                Text(
                    if (descargando) "Descargando..."
                    else "Actualizar"
                )
            }

            Text(text = mensaje)
        }
    }
}
suspend fun descargarCSV(context: Context): String {
    return withContext(Dispatchers.IO) {
        val url = URL("https://valuuttakurssi.fi/api/v1/latest.csv?utm_source=chatgpt.com")

        val conexion = url.openConnection()
        conexion.connectTimeout = 10000
        conexion.readTimeout = 10000

        conexion.getInputStream().use { input ->
            context.openFileOutput(
                "tipos_cambio.csv",
                Context.MODE_PRIVATE
            ).use { output ->
                input.copyTo(output)
            }
        }

        "CSV descargado correctamente"
    }
}