package com.example.teammanagementapp.utils

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

fun extractInitials(name: String): String {
    val words = name.split(" ")
    val initials = StringBuilder()
    var cnt = 0
    for (word in words) {
        if (word.isNotEmpty()) {
            initials.append(word[0].uppercaseChar())
            cnt++
        }
        if (cnt >= 3) {
            break
        }
    }
    return initials.toString()
}

fun getRandomColor(): Color {
    val colors = listOf(
        Color(0xFFDB4437),
        Color(0xFF0F9D58),
        Color(0xFF4285F4),
        Color(0xFFF4B400),
        Color(0xFFEA4335),
        Color(0xFF34A853)
    )
    val randomIndex = Random.nextInt(colors.size)
    return colors[randomIndex]
}

fun colorFromHex(hex: String): Color {
    val colorHex = hex.removePrefix("0x")
    val colorLong = colorHex.toLong(16)
    return Color(colorLong)
}