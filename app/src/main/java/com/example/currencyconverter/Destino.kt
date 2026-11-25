package com.example.currencyconverter

sealed class Destino(val route: String, val icon: Int, val title: String) {
    object Window01 : Destino(route = "window01", icon = R.drawable.baseline_add_shopping_cart_24, title = "Window01")
    object Window02 : Destino(route = "window02", icon = R.drawable.baseline_access_alarm_24, title = "Window02")
    object Window03 : Destino(route = "window03", icon = R.drawable.baseline_archive_24, title = "Window03")

    companion object {
        val toList = listOf(Window01, Window02, Window03, )
    }
}