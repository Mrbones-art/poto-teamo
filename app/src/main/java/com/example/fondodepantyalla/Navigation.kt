package com.example.fondodepantyalla

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class Screen : NavKey {
    @Serializable
    data object Gallery : Screen()

    @Serializable
    data class Preview(val wallpaperId: String) : Screen()
}
