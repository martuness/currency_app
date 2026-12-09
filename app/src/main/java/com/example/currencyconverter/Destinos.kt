package com.example.currencyconverter

sealed class Destino(val route: String, val icon: Int, val title: String) {
    object Window01 : Destino(route = "window01", icon = R.drawable.comparing, title = "comparing")
    object Window02 : Destino(route = "window02", icon = R.drawable.data, title = "data")
    object Window03 : Destino(route = "window03", icon = R.drawable.options, title = "options")

    companion object {
        val toList = listOf(Window01, Window02, Window03, )
    }
}