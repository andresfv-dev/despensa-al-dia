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
        codigo = "7702001042012",
        marca = "Alpina",
        cantidadEmpaque = "200 g",
        fechaVencimiento = LocalDate.of(2026, 11, 12),
        fechaRegistro = LocalDate.of(2026, 11, 10),
        unidades = 6,
        imagenUrl = null,
    ),
    Lote(
        id = 2,
        nombre = "Leche",
        codigo = "7702129006132",
        marca = "Colanta",
        cantidadEmpaque = "1100 ml",
        fechaVencimiento = LocalDate.of(2026, 11, 15),
        fechaRegistro = LocalDate.of(2026, 11, 13),
        unidades = 12,
        imagenUrl = null,
    ),
    Lote(
        id = 3,
        nombre = "Pan blanco",
        codigo = "7705326002303",
        marca = "Bimbo",
        cantidadEmpaque = "600 g",
        fechaVencimiento = LocalDate.of(2026, 11, 16),
        fechaRegistro = LocalDate.of(2026, 11, 13),
        unidades = 4,
        imagenUrl = null,
    ),
    Lote(
        id = 4,
        nombre = "Salchicha",
        codigo = "7701101261521",
        marca = "Zenú",
        cantidadEmpaque = "240 g",
        fechaVencimiento = LocalDate.of(2026, 11, 22),
        fechaRegistro = LocalDate.of(2026, 11, 13),
        unidades = 8,
        imagenUrl = null,
    ),
)
