package com.sergius.core.domain.exam

enum class ExamSubject(val title: String) {
    NAUTICAL_NOMENCLATURE("Nautical nomenclature"),
    MOORING_AND_ANCHORING_ELEMENTS("Mooring and anchoring elements"),
    SAFETY_AT_SEA_SEA("Safety at sea"),
    LEGISLATION("Legislation"),
    IALA_AISM_REGULATIONS("IALA/AISM regulations"),
    INTERNATIONAL_REGULATIONS_FOR_PREVENTING_COLLISIONS_AT_SEA("International regulations for preventing collisions at sea"),
    MANEUVERING_AND_NAVIGATION("Maneuvering and navigation"),
    EMERGENCIES_AT_SEA("Emergencies at sea"),
    METEOROLOGY("Meteorology"),
    NAVIGATION_THEORY("Navigation theory"),
    NAVIGATION_CHART("Navigation chart"),
    NAVIGATION_CALCULATIONS("Navigation calculations"),
    ENGLISH("English");

    companion object {
        fun pnbSubjects() = listOf(
            NAUTICAL_NOMENCLATURE,
            MOORING_AND_ANCHORING_ELEMENTS,
            SAFETY_AT_SEA_SEA,
            LEGISLATION,
            IALA_AISM_REGULATIONS,
            INTERNATIONAL_REGULATIONS_FOR_PREVENTING_COLLISIONS_AT_SEA
        )

        fun perSubjects() = listOf(
            NAUTICAL_NOMENCLATURE,
            MOORING_AND_ANCHORING_ELEMENTS,
            SAFETY_AT_SEA_SEA,
            LEGISLATION,
            IALA_AISM_REGULATIONS,
            INTERNATIONAL_REGULATIONS_FOR_PREVENTING_COLLISIONS_AT_SEA,
            MANEUVERING_AND_NAVIGATION,
            EMERGENCIES_AT_SEA,
            METEOROLOGY,
            NAVIGATION_THEORY,
            NAVIGATION_CHART
        )

        fun pySubjects() = listOf(
            SAFETY_AT_SEA_SEA,
            METEOROLOGY,
            NAVIGATION_THEORY,
            NAVIGATION_CHART
        )

        fun cySubjects() = listOf(
            NAVIGATION_THEORY,
            NAVIGATION_CALCULATIONS,
            METEOROLOGY,
            ENGLISH
        )
    }

}