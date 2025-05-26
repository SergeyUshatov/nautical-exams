package com.sergius.core.domain.exam

private const val METEOROLOGY = "Meteorología"

enum class ExamSubject(val title: String, val questionsAmount: Int, val order: Int) {
    PNB_PER_NAUTICAL_NOMENCLATURE("Nomenclatura náutica.", 4, 1),
    PNB_PER_MOORING_AND_ANCHORING_ELEMENTS("Elementos de amarre y fondeo.", 2, 2),
    PNB_PER_SAFETY_AT_SEA_SEA("Seguridad.", 4, 3),
    PNB_PER_LEGISLATION("Legislación.", 2, 4),
    PNB_PER_REGULATIONS("Balizamiento.", 5, 5),
    PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS("Reglamento (RIPA).", 10, 6),
    PER_MANEUVERING_AND_NAVIGATION("Maniobra y navegación.", 2, 7),
    PER_EMERGENCIES_AT_SEA("Emergencias en la mar.", 3, 8),
    PER_METEOROLOGY(METEOROLOGY, 4, 9),
    PER_NAVIGATION_THEORY("Teoría de la navegación.", 5, 10),
    PER_NAVIGATION_CHART("Carta de navegación.", 4, 11),

    PY_SAFETY_AT_SEA("Seguridad en la mar", 10, 1),
    PY_METEOROLOGY(METEOROLOGY, 10, 2),
    PY_NAVIGATION_THEORY("Teoría de navegación", 10, 3),
    PY_NAVIGATION_CHART("Navegación carta", 10, 4),

    CY_NAVIGATION_THEORY("Teoría de navegación", 10, 1),
    CY_NAVIGATION_CALCULATIONS("Cálculo de navegación", 10, 2),
    CY_METEOROLOGY(METEOROLOGY, 10, 3),
    CY_ENGLISH("Inglés", 10, 4);

    companion object {
        fun valueOfTitle(title: String): ExamSubject {
            val find = entries.find { it.title == title }
            if (find == null) {
                throw IllegalArgumentException("No enum constant for title: $title")
            }
//            requireNotNull(find)
            return find
        }

        fun pnbSubjects() = listOf(
            PNB_PER_NAUTICAL_NOMENCLATURE,
            PNB_PER_MOORING_AND_ANCHORING_ELEMENTS,
            PNB_PER_SAFETY_AT_SEA_SEA,
            PNB_PER_LEGISLATION,
            PNB_PER_REGULATIONS,
            PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS
        )

        fun perSubjects() = listOf(
            PNB_PER_NAUTICAL_NOMENCLATURE,
            PNB_PER_MOORING_AND_ANCHORING_ELEMENTS,
            PNB_PER_SAFETY_AT_SEA_SEA,
            PNB_PER_LEGISLATION,
            PNB_PER_REGULATIONS,
            PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS,
            PER_MANEUVERING_AND_NAVIGATION,
            PER_EMERGENCIES_AT_SEA,
            PER_METEOROLOGY,
            PER_NAVIGATION_THEORY,
            PER_NAVIGATION_CHART
        )

        fun perReducedSubjects() = listOf(
            PER_MANEUVERING_AND_NAVIGATION,
            PER_EMERGENCIES_AT_SEA,
            PER_METEOROLOGY,
            PER_NAVIGATION_THEORY,
            PER_NAVIGATION_CHART
        )

        fun pySubjects() = listOf(
            PY_SAFETY_AT_SEA,
            PER_METEOROLOGY,
            PER_NAVIGATION_THEORY,
            PER_NAVIGATION_CHART
        )

        fun cySubjects() = listOf(
            PER_NAVIGATION_THEORY,
            CY_NAVIGATION_CALCULATIONS,
            PER_METEOROLOGY,
            CY_ENGLISH
        )
    }

}