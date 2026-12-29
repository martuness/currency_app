# CurrencyConverter

## Descripción

CurrencyConverter es una aplicación Android desarrollada con **Kotlin y Jetpack Compose** que permite consultar tipos de cambio y realizar conversiones entre diferentes monedas.

La aplicación obtiene los tipos de cambio desde un archivo CSV descargado de Internet y permite visualizar los datos, convertir cantidades y guardar la información.

## Funcionalidades

### 1. Window01 – Conversor de divisas

- Selección de moneda de origen mediante un menú desplegable.
- Introducción de la cantidad que se desea convertir.
- Selección de moneda de destino.
- Conversión al pulsar el botón «Convertir».
- Visualización del resultado.
- Gráfico de barras para comparar los tipos de cambio de las dos monedas seleccionadas.

### 2. Window02 – Tipos de cambio

- Visualización de las monedas disponibles.
- Consulta de los tipos de cambio respecto al euro.
- Fecha y hora de la última descarga del archivo CSV.
- Guardado de los datos en un archivo de texto.

### 3. Window03 – Configuración

- Activación y desactivación del modo oscuro.
- Descarga del archivo CSV con los tipos de cambio.

## Tecnologías utilizadas

- **Lenguaje:** Kotlin.
- **Interfaz gráfica:** Jetpack Compose.
- **Diseño:** Material Design 3.
- **Navegación:** Navigation Compose.
- **Corrutinas:** Kotlin Coroutines.
- **Datos:** Archivo CSV.
- **Almacenamiento:** Almacenamiento privado de la aplicación.

## Funcionamiento de los datos

La aplicación utiliza un archivo llamado `tipos_cambio.csv`.

La descarga se realiza desde:

https://valuuttakurssi.fi/api/v1/latest.csv

El archivo contiene los tipos de cambio respecto al euro.

La función `leerMonedas(context)`, definida en `Monedas.kt`, permite reutilizar la lectura del archivo CSV desde Window01 y Window02.

Los datos descargados se guardan en el almacenamiento privado de la aplicación.

## Fórmula de conversión

La conversión entre dos monedas se realiza mediante la siguiente fórmula:

```text
Resultado = (Cantidad / TipoOrigen) * TipoDestino
```

Los tipos de cambio representan las unidades de cada moneda por cada euro.

## Interfaz y tema

La aplicación utiliza Material Design 3 y permite cambiar entre:

- Modo claro.
- Modo oscuro.

La configuración del tema se gestiona desde `MainProgram` y se aplica globalmente a las tres ventanas.

## Requisitos

- Android Studio.
- Kotlin 2.2.10.
- Android SDK compatible con la configuración del proyecto.
- Conexión a Internet para descargar los tipos de cambio.

## Permiso de Internet

En `AndroidManifest.xml` se necesita el siguiente permiso:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## Autor

Proyecto desarrollado como aplicación Android de conversión de divisas.

## Licencia

Proyecto de carácter educativo y demostrativo.
