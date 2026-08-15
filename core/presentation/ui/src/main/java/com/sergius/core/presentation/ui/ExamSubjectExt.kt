package com.sergius.core.presentation.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.sergius.core.domain.exam.ExamSubject

@Composable
fun ExamSubject.displayName(): String {
    val context = LocalContext.current
    return displayName(context)
}

fun ExamSubject.displayName(context: Context): String {
    return when (this) {
        ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE -> context.getString(R.string.nautical_nomenclature)
        ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS -> context.getString(R.string.mooring_and_anchoring_elements)
        ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA -> context.getString(R.string.security)
        ExamSubject.PNB_PER_LEGISLATION -> context.getString(R.string.legislation)
        ExamSubject.PNB_PER_BEACONING -> context.getString(R.string.beaconing)
        ExamSubject.PNB_PER_COLLISIONS_REGULATIONS -> context.getString(R.string.collision_regulations)
        ExamSubject.PER_MANEUVERING_AND_NAVIGATION -> context.getString(R.string.maneuvering_and_navigation)
        ExamSubject.PER_EMERGENCIES_AT_SEA -> context.getString(R.string.emergency_at_the_sea)
        ExamSubject.PER_METEOROLOGY -> context.getString(R.string.meteorology)
        ExamSubject.PER_NAVIGATION_THEORY -> context.getString(R.string.theory_of_the_navigation)
        ExamSubject.PER_NAVIGATION_CHART -> context.getString(R.string.navigation_map)

        ExamSubject.PY_SAFETY_AT_SEA -> context.getString(R.string.security_at_the_sea)
        ExamSubject.PY_METEOROLOGY -> context.getString(R.string.meteorology)
        ExamSubject.PY_NAVIGATION_THEORY -> context.getString(R.string.theory_of_the_navigation_cy)
        ExamSubject.PY_NAVIGATION_CHART -> context.getString(R.string.navigation_map)

        ExamSubject.CY_NAVIGATION_THEORY -> context.getString(R.string.theory_of_the_navigation_cy)
        ExamSubject.CY_NAVIGATION_CALCULATIONS -> context.getString(R.string.navigation_calculation)
        ExamSubject.CY_METEOROLOGY -> context.getString(R.string.meteorology_cy)
        ExamSubject.CY_ENGLISH -> context.getString(R.string.english)
    }
}

fun ExamSubject.valueOfTitle(title: String, context: Context): ExamSubject {
    require(title.isNotEmpty())
    return when (title) {
        context.getString(R.string.nautical_nomenclature) -> ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
        context.getString(R.string.mooring_and_anchoring_elements) -> ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS
        context.getString(R.string.security) -> ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA
        context.getString(R.string.legislation) -> ExamSubject.PNB_PER_LEGISLATION
        context.getString(R.string.beaconing) -> ExamSubject.PNB_PER_BEACONING
        context.getString(R.string.collision_regulations) -> ExamSubject.PNB_PER_COLLISIONS_REGULATIONS
        context.getString(R.string.maneuvering_and_navigation) -> ExamSubject.PER_MANEUVERING_AND_NAVIGATION
        context.getString(R.string.emergency_at_the_sea) -> ExamSubject.PER_EMERGENCIES_AT_SEA
        context.getString(R.string.meteorology) -> ExamSubject.PER_METEOROLOGY
        context.getString(R.string.theory_of_the_navigation) -> ExamSubject.PER_NAVIGATION_THEORY
        context.getString(R.string.navigation_map) -> ExamSubject.PER_NAVIGATION_CHART

        context.getString(R.string.security_at_the_sea) -> ExamSubject.PY_SAFETY_AT_SEA
        context.getString(R.string.meteorology_py) -> ExamSubject.PY_METEOROLOGY
        context.getString(R.string.theory_of_the_navigation_py) -> ExamSubject.PY_NAVIGATION_THEORY
        context.getString(R.string.navigation_map_py) -> ExamSubject.PY_NAVIGATION_CHART

        context.getString(R.string.theory_of_the_navigation_cy) -> ExamSubject.CY_NAVIGATION_THEORY
        context.getString(R.string.navigation_calculation) -> ExamSubject.CY_NAVIGATION_CALCULATIONS
        context.getString(R.string.meteorology_cy) -> ExamSubject.CY_METEOROLOGY
        context.getString(R.string.english) -> ExamSubject.CY_ENGLISH

        else -> ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
    }
}