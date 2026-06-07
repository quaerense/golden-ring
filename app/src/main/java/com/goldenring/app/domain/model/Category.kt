package com.goldenring.app.domain.model

/**
 * Категория интереса/достопримечательности.
 * Используется для персонализации сценария поездки.
 */
enum class Category(val title: String) {
    ARCHITECTURE("Архитектура"),
    RELIGION("Храмы и монастыри"),
    MUSEUM("Музеи"),
    NATURE("Природа"),
    FOOD("Гастрономия"),
    FAMILY("Семейный отдых"),
}
