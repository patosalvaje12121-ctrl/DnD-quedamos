package com.example.dnd_quedamos.features.insignia.domain.model

data class EstadisticasUsuario(
    val organizados: Int = 0,
    val asistidos: Int = 0,      // apuntado a eventos que ya se han celebrado
    val tiposDistintos: Int = 0, // tipos de actividad distintos entre los asistidos
)

/** Catálogo de insignias. Para añadir una nueva basta con una entrada aquí (y su imagen en la UI). */
enum class Insignia(
    val nombre: String,
    val descripcion: String,
    private val objetivo: Int,
    private val valor: (EstadisticasUsuario) -> Int,
) {
    PRIMERA_PARTIDA("Primera partida", "Asiste a tu primer evento", 1, { it.asistidos }),
    AVENTURERO("Aventurero", "Asiste a 5 eventos", 5, { it.asistidos }),
    VETERANO("Veterano", "Asiste a 10 eventos", 10, { it.asistidos }),
    MASTER("Máster", "Organiza tu primer evento", 1, { it.organizados }),
    GRAN_MASTER("Gran máster", "Organiza 5 eventos", 5, { it.organizados }),
    EXPLORADOR("Explorador", "Asiste a 3 tipos de actividad distintos", 3, { it.tiposDistintos });

    fun conseguida(stats: EstadisticasUsuario): Boolean = valor(stats) >= objetivo
}
