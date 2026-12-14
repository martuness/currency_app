package com.example.currencyconverter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import kotlinx.coroutines.withContext
import java.net.URL
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext


@Composable
fun Window01(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Título
        Text(
            text = "Conversor de divisas",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Divisa de origen
        Text(
            text = "Divisa de origen",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Euro (EUR)",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )


            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Divisa de destino
        Text(
            text = "Divisa de destino",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dólar (USD)",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )


            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Resultado del cambio
        Text(
            text = "Resultado del cambio",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "0.86 USD",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}


data class TipoCambio(
    val moneda: String,
    val valor: String
)

fun separarCSV(linea: String): List<String> {
    val resultado = mutableListOf<String>()
    val campo = StringBuilder()
    var comillas = false
    var i = 0

    while (i < linea.length) {
        val caracter = linea[i]

        when {
            caracter == '"' -> {
                if (comillas && i + 1 < linea.length &&
                    linea[i + 1] == '"') {
                    campo.append('"')
                    i++
                } else {
                    comillas = !comillas
                }
            }

            caracter == ',' && !comillas -> {
                resultado.add(campo.toString())
                campo.clear()
            }

            else -> campo.append(caracter)
        }
        i++
    }

    resultado.add(campo.toString())
    return resultado
}

fun leerTiposCambio(context: Context): List<TipoCambio> {

    val archivo = context.getFileStreamPath("tipos_cambio.csv")

    if (!archivo.exists()) return emptyList()

    val lineas = archivo.readText(Charsets.ISO_8859_1)
        .lines()
        .filter { it.isNotBlank() }

    val filas = lineas.map { separarCSV(it) }

    if (filas.size <= 6) return emptyList()

    val descripciones = filas[3]
    val frecuencias = filas[5]

    val resultado = mutableListOf<TipoCambio>()

    resultado.add(TipoCambio("Euro (EUR)", "1"))

    for (columna in 1 until descripciones.size) {

        val frecuencia = frecuencias
            .getOrNull(columna)
            ?.uppercase()
            ?: ""

        // Solo monedas con cotización diaria
        if (!frecuencia.contains("DIARIA") &&
            !frecuencia.contains("DAILY")) {
            continue
        }

        val nombre = descripciones[columna].trim()

        if (nombre.isBlank()) continue

        val valor = filas.drop(6)
            .asReversed()
            .firstNotNullOfOrNull { fila ->
                val dato = fila.getOrNull(columna)
                    ?.trim()
                    ?.replace(" ", "")

                if (dato != null && dato.toDoubleOrNull() != null) {
                    dato
                } else {
                    null
                }
            }

        if (valor != null) {
            resultado.add(TipoCambio(nombre, valor))
        }
    }

    return resultado
}



@Composable
fun Window02(navController: NavController) {

    val context = LocalContext.current

    var monedas by remember {
        mutableStateOf<List<Pair<String, String>>>(emptyList())
    }

    var cargando by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        monedas = withContext(Dispatchers.IO) {
            val archivo = context.getFileStreamPath("tipos_cambio.csv")

            if (archivo.exists()) {
                archivo.readLines()
                    .drop(1)
                    .mapNotNull { linea ->
                        val datos = linea.split(",")

                        if (datos.size >= 3) {
                            datos[1].trim() to datos[2].trim()
                        } else {
                            null
                        }
                    }
            } else {
                emptyList()
            }
        }

        cargando = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        Text(
            text = stringResource(id = R.string.window02),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            textAlign = TextAlign.Center,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tipos de cambio respecto al euro",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Euro (EUR)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "1,0000",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (cargando) {
                item {
                    Text("Cargando monedas...")
                }
            } else if (monedas.isEmpty()) {
                item {
                    Text("No hay datos disponibles. Descarga primero el CSV.")
                }
            } else {

                items(monedas) { moneda ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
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
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = moneda.second,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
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