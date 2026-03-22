package com.manuromero.smartfridge.domain.model

/**
 * Categorías semánticas de alimentos.
 * Cada categoría se mapea a una clave de string y colores de diseño.
 */
enum class CategoriaAlimento(val displayName: String) {
    LACTEOS("Lácteos"),
    CARNES("Carnes"),
    FRUTAS("Frutas"),
    VERDURAS("Verduras"),
    CEREALES("Cereales"),
    BEBIDAS("Bebidas"),
    OTROS("Otros");

    companion object {
        fun fromString(value: String): CategoriaAlimento {
            return entries.find {
                it.name.equals(value, ignoreCase = true) ||
                it.displayName.equals(value, ignoreCase = true)
            } ?: OTROS
        }
    }
}
