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



@Composable
fun Window02(navController: NavController) {

    val context = LocalContext.current
    var contenidoCSV by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(Unit) {
        val archivo = context.getFileStreamPath("tipos_cambio.csv")

        if (archivo.exists()) {
            contenidoCSV = archivo.readLines()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = stringResource(id = R.string.window02),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (contenidoCSV.isEmpty()) {
            Text(
                text = "No hay datos CSV disponibles",
                color = MaterialTheme.colorScheme.onBackground
            )
        } else {
            contenidoCSV.forEach { linea ->
                Text(
                    text = linea,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(4.dp)
                )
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
        val url = URL("https://www.bde.es/webbe/es/estadisticas/compartido/datos/csv/ead003.csv")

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