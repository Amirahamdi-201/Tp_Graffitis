package com.sagarkoli.tp_graffitis.model


import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

// Convertit un Color en Int ARGB 0xAARRGGBB
fun Color.toArgbInt(): Int =
    android.graphics.Color.argb(
        255,
        (red * 255).roundToInt(),
        (green * 255).roundToInt(),
        (blue * 255).roundToInt()
    )

// Sérialise un ColoredPath selon le format du TP
fun ColoredPath.toWebsocketString(): String {
    // liste des "x,y" normalisés
    val coords = (0 until size).joinToString(separator = ",") { i ->
        val p = this[i]
        "${p.x},${p.y}"
    }

    val colorInt = color.toArgbInt()

    return "$timestamp;$colorInt;$coords"
}


fun parseColoredPath(line: String): ColoredPath? {
    // Ex: "1698497421122; -16776961; 0.1,0.2,0.3,0.4"
    val parts = line.split(";")
    if (parts.size != 3) return null

    val timestamp = parts[0].toLongOrNull() ?: return null
    val colorInt = parts[1].toIntOrNull() ?: return null
    val coordsPart = parts[2]

    val coordTokens = coordsPart.split(",")
    if (coordTokens.size % 2 != 0 || coordTokens.isEmpty()) return null

    val floatArray = FloatArray(coordTokens.size)
    coordTokens.forEachIndexed { index, token ->
        floatArray[index] = token.toFloatOrNull() ?: return null
    }

    // reconstruire la couleur depuis l'int ARGB
    val a = android.graphics.Color.alpha(colorInt)
    val r = android.graphics.Color.red(colorInt)
    val g = android.graphics.Color.green(colorInt)
    val b = android.graphics.Color.blue(colorInt)

    val color = Color(
        red = r / 255f,
        green = g / 255f,
        blue = b / 255f,
        alpha = a / 255f
    )

    val size = coordTokens.size / 2

    return ColoredPath(
        color = color,
        timestamp = timestamp,
        points = floatArray,
        size = size
    )
}
