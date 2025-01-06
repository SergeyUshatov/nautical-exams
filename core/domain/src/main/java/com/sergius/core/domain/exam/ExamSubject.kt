package com.sergius.core.domain.exam

enum class ExamSubject(val title: String, val questionsAmount: Int) {
    PNB_PER_NAUTICAL_NOMENCLATURE("Nomenclatura náutica.", 4),
    PNB_PER_MOORING_AND_ANCHORING_ELEMENTS("Elementos de amarre y fondeo.", 2),
    PNB_PER_SAFETY_AT_SEA_SEA("Seguridad.", 4),
    PNB_PER_LEGISLATION("Legislación.", 2),
    PNB_PER_REGULATIONS("Balizamiento.", 5),
    PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS("Reglamento (RIPA).", 10),
    PER_MANEUVERING_AND_NAVIGATION("Maniobra y navegación.", 2),
    PER_EMERGENCIES_AT_SEA("Emergencias en la mar.", 3),
    PER_METEOROLOGY("Meteorología", 4),
    PER_NAVIGATION_THEORY("Teoría de la navegación.", 5),
    PER_NAVIGATION_CHART("Carta de navegación.", 4),
    PY_CY_SAFETY_AT_SEA("Seguridad en la mar", 10),
    PY_CY_METEOROLOGY("Meteorología", 10),
    PY_NAVIGATION_THEORY("Teoría de navegación", 10),
    PY_NAVIGATION_CHART("Navegación carta", 10),
    CY_NAVIGATION_CALCULATIONS("Cálculo de navegación", 10),
    CY_ENGLISH("Inglés", 10);

    companion object {
        fun valueOfTitle(title: String): ExamSubject {
            return entries.find { it.title == title }!!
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

        fun pySubjects() = listOf(
            PNB_PER_SAFETY_AT_SEA_SEA,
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