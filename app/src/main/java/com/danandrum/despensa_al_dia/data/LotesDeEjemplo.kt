package com.danandrum.despensa_al_dia.data

import com.danandrum.despensa_al_dia.domain.Lote
import java.time.LocalDate

/**
 * Fecha fija para que los datos de ejemplo se vean igual que en el Figma.
 * Cuando lleguen los datos reales (Room) se reemplaza por LocalDate.now().
 */
val HOY_DE_EJEMPLO: LocalDate = LocalDate.of(2026, 11, 13)

val lotesDeEjemplo = listOf(
    Lote(
        id = 1,
        nombre = "Yogurt",
        marca = "Alpina",
        cantidadEmpaque = "200 g",
        fechaVencimiento = LocalDate.of(2026, 11, 12),
        unidades = 6,
    ),
    Lote(
        id = 2,
        nombre = "Leche",
        marca = "Colanta",
        cantidadEmpaque = "1100 ml",
        fechaVencimiento = LocalDate.of(2026, 11, 15),
        unidades = 12,
    ),
    Lote(
        id = 3,
        nombre = "Pan blanco",
        marca = "Bimbo",
        cantidadEmpaque = "600 g",
        fechaVencimiento = LocalDate.of(2026, 11, 16),
        unidades = 4,
    ),
    Lote(
        id = 4,
        nombre = "Salchicha",
        marca = "Zenú",
        cantidadEmpaque = "240 g",
        fechaVencimiento = LocalDate.of(2026, 11, 22),
        unidades = 8,
    ),
)
