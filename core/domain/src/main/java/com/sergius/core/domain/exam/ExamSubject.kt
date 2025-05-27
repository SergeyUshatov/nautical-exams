package com.sergius.core.domain.exam

private const val METEOROLOGY = "Meteorología"

enum class ExamSubject(val title: String, val questionsAmount: Int, val order: Int, val maxMistakes: Int) {
    PNB_PER_NAUTICAL_NOMENCLATURE("Nomenclatura náutica.", 4, 1, 4),
    PNB_PER_MOORING_AND_ANCHORING_ELEMENTS("Elementos de amarre y fondeo.", 2, 2, 2),
    PNB_PER_SAFETY_AT_SEA_SEA("Seguridad.", 4, 3, 4),
    PNB_PER_LEGISLATION("Legislación.", 2, 4, 2),
    PNB_PER_REGULATIONS("Balizamiento.", 5, 5, 2),
    PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS("Reglamento (RIPA).", 10, 6, 5),
    PER_MANEUVERING_AND_NAVIGATION("Maniobra y navegación.", 2, 7, 2),
    PER_EMERGENCIES_AT_SEA("Emergencias en la mar.", 3, 8, 3),
    PER_METEOROLOGY(METEOROLOGY, 4, 9, 4),
    PER_NAVIGATION_THEORY("Teoría de la navegación.", 5, 10, 5),
    PER_NAVIGATION_CHART("Carta de navegación.", 4, 11, 2),

    PY_SAFETY_AT_SEA("Seguridad en la mar", 10, 1, 10),
    PY_METEOROLOGY(METEOROLOGY, 10, 2, 10),
    PY_NAVIGATION_THEORY("Teoría de navegación", 10, 3, 5),
    PY_NAVIGATION_CHART("Navegación carta", 10, 4, 3),

    CY_NAVIGATION_THEORY("Teoría de navegación", 10, 1, 5),
    CY_NAVIGATION_CALCULATIONS("Cálculo de navegación", 10, 2, 4),
    CY_METEOROLOGY(METEOROLOGY, 10, 3, 10),
    CY_ENGLISH("Inglés", 10, 4, 10);

    companion object {
        fun valueOfTitle(title: String): ExamSubject {
            require(title.isNotEmpty())
            val find = entries.find { it.title == title }
            requireNotNull(find)
            return find
        }
    }

}