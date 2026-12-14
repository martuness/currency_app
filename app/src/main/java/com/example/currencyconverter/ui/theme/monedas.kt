package com.example.currencyconverter.ui.theme
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun leerMonedas(context: Context): List<Pair<String, Double>> {

    return withContext(Dispatchers.IO) {

        val archivo = context.getFileStreamPath("tipos_cambio.csv")

        if (archivo.exists()) {

            archivo.readLines()
                .drop(1)
                .mapNotNull { linea ->

                    val datos = linea.split(",")

                    if (datos.size >= 3) {

                        val nombre = datos[1].trim()
                        val valor = datos[2].trim().toDoubleOrNull()

                        if (nombre.isNotEmpty() && valor != null) {
                            nombre to valor
                        } else null

                    } else null
                }

        } else {
            emptyList()
        }
    }
}
