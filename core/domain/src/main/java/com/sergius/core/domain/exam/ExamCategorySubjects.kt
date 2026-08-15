package com.sergius.core.domain.exam

import com.sergius.core.domain.exam.ExamSubject.CY_ENGLISH
import com.sergius.core.domain.exam.ExamSubject.CY_METEOROLOGY
import com.sergius.core.domain.exam.ExamSubject.CY_NAVIGATION_CALCULATIONS
import com.sergius.core.domain.exam.ExamSubject.CY_NAVIGATION_THEORY
import com.sergius.core.domain.exam.ExamSubject.PER_EMERGENCIES_AT_SEA
import com.sergius.core.domain.exam.ExamSubject.PER_MANEUVERING_AND_NAVIGATION
import com.sergius.core.domain.exam.ExamSubject.PER_METEOROLOGY
import com.sergius.core.domain.exam.ExamSubject.PER_NAVIGATION_CHART
import com.sergius.core.domain.exam.ExamSubject.PER_NAVIGATION_THEORY
import com.sergius.core.domain.exam.ExamSubject.PNB_PER_COLLISIONS_REGULATIONS
import com.sergius.core.domain.exam.ExamSubject.PNB_PER_LEGISLATION
import com.sergius.core.domain.exam.ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS
import com.sergius.core.domain.exam.ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
import com.sergius.core.domain.exam.ExamSubject.PNB_PER_BEACONING
import com.sergius.core.domain.exam.ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA
import com.sergius.core.domain.exam.ExamSubject.PY_METEOROLOGY
import com.sergius.core.domain.exam.ExamSubject.PY_NAVIGATION_CHART
import com.sergius.core.domain.exam.ExamSubject.PY_NAVIGATION_THEORY
import com.sergius.core.domain.exam.ExamSubject.PY_SAFETY_AT_SEA

enum class ExamCategorySubjects(val subjects: List<ExamSubject>) {
    PNB(
        listOf(
            PNB_PER_NAUTICAL_NOMENCLATURE,
            PNB_PER_MOORING_AND_ANCHORING_ELEMENTS,
            PNB_PER_SAFETY_AT_SEA_SEA,
            PNB_PER_LEGISLATION,
            PNB_PER_BEACONING,
            PNB_PER_COLLISIONS_REGULATIONS
        )
    ),
    PER(
        listOf(
            PNB_PER_NAUTICAL_NOMENCLATURE,
            PNB_PER_MOORING_AND_ANCHORING_ELEMENTS,
            PNB_PER_SAFETY_AT_SEA_SEA,
            PNB_PER_LEGISLATION,
            PNB_PER_BEACONING,
            PNB_PER_COLLISIONS_REGULATIONS,
            PER_MANEUVERING_AND_NAVIGATION,
            PER_EMERGENCIES_AT_SEA,
            PER_METEOROLOGY,
            PER_NAVIGATION_THEORY,
            PER_NAVIGATION_CHART
        )
    ),
    PER_REDUCED(
        listOf(
            PER_MANEUVERING_AND_NAVIGATION,
            PER_EMERGENCIES_AT_SEA,
            PER_METEOROLOGY,
            PER_NAVIGATION_THEORY,
            PER_NAVIGATION_CHART
        )
    ),
    PY(
        listOf(
            PY_SAFETY_AT_SEA,
            PY_METEOROLOGY,
            PY_NAVIGATION_THEORY,
            PY_NAVIGATION_CHART
        )
    ),
    CY(
        listOf(
            CY_NAVIGATION_THEORY,
            CY_NAVIGATION_CALCULATIONS,
            CY_METEOROLOGY,
            CY_ENGLISH
        )
    );
}