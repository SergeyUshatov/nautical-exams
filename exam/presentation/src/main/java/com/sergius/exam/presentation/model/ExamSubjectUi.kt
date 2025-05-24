package com.sergius.exam.presentation.model

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.ExamSubject.entries
import com.sergius.core.presentation.designsystem.AnchorIcon
import com.sergius.core.presentation.designsystem.BookIcon
import com.sergius.core.presentation.designsystem.CompassIcon
import com.sergius.core.presentation.designsystem.EmergencyIcon
import com.sergius.core.presentation.designsystem.EnglishIcon
import com.sergius.core.presentation.designsystem.LegislationIcon
import com.sergius.core.presentation.designsystem.LightHouseIcon
import com.sergius.core.presentation.designsystem.ManeuveringIcon
import com.sergius.core.presentation.designsystem.MeteorologyIcon
import com.sergius.core.presentation.designsystem.NavigationCalculationIcon
import com.sergius.core.presentation.designsystem.NavigationTheoryIcon
import com.sergius.core.presentation.designsystem.RipaIcon
import com.sergius.core.presentation.designsystem.SafetyIcon
import com.sergius.exam.presentation.R

@Composable
fun ExamSubject.getSubjectImage(): ImageVector {
    return when (this) {
        ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE -> BookIcon
        ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS -> AnchorIcon
        ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA -> SafetyIcon
        ExamSubject.PNB_PER_LEGISLATION -> LegislationIcon
        ExamSubject.PNB_PER_REGULATIONS -> LightHouseIcon
        ExamSubject.PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS -> RipaIcon
        ExamSubject.PER_MANEUVERING_AND_NAVIGATION -> ManeuveringIcon
        ExamSubject.PER_EMERGENCIES_AT_SEA -> EmergencyIcon
        ExamSubject.PER_METEOROLOGY -> MeteorologyIcon
        ExamSubject.PER_NAVIGATION_THEORY -> NavigationTheoryIcon
        ExamSubject.PER_NAVIGATION_CHART -> CompassIcon

        ExamSubject.PY_SAFETY_AT_SEA -> SafetyIcon
        ExamSubject.PY_METEOROLOGY -> MeteorologyIcon
        ExamSubject.PY_NAVIGATION_THEORY -> NavigationTheoryIcon
        ExamSubject.PY_NAVIGATION_CHART -> CompassIcon

        ExamSubject.CY_NAVIGATION_THEORY -> NavigationTheoryIcon
        ExamSubject.CY_METEOROLOGY -> MeteorologyIcon
        ExamSubject.CY_NAVIGATION_CALCULATIONS -> NavigationCalculationIcon
        ExamSubject.CY_ENGLISH -> EnglishIcon
        else -> AnchorIcon
    }
}

@Composable
fun ExamSubject.textValue(): String {
    val context = LocalContext.current
    return textValue(context)
}

fun ExamSubject.textValue(context: Context): String {
    return when (this) {
        ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE -> context.getString(R.string.nomenclatura_nautica)
        ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS -> context.getString(R.string.elementos_de_amarre_y_fondeo)
        ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA -> context.getString(R.string.seguridad)
        ExamSubject.PNB_PER_LEGISLATION -> context.getString(R.string.legislacion)
        ExamSubject.PNB_PER_REGULATIONS -> context.getString(R.string.balizamiento)
        ExamSubject.PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS -> context.getString(R.string.reglamento_ripa)
        ExamSubject.PER_MANEUVERING_AND_NAVIGATION -> context.getString(R.string.maniobra_y_navegacion)
        ExamSubject.PER_EMERGENCIES_AT_SEA -> context.getString(R.string.emergencias_en_la_mar)
        ExamSubject.PER_METEOROLOGY -> context.getString(R.string.meteorologia)
        ExamSubject.PER_NAVIGATION_THEORY -> context.getString(R.string.teoria_de_la_navegacion)
        ExamSubject.PER_NAVIGATION_CHART -> context.getString(R.string.carta_de_navegacion)

        ExamSubject.PY_SAFETY_AT_SEA -> context.getString(R.string.seguridad_en_la_mar)
        ExamSubject.PY_METEOROLOGY -> context.getString(R.string.meteorologia)
        ExamSubject.PY_NAVIGATION_THEORY -> context.getString(R.string.teoria_de_navegacion)
        ExamSubject.PY_NAVIGATION_CHART -> context.getString(R.string.navegacion_carta)

        ExamSubject.CY_NAVIGATION_THEORY -> context.getString(R.string.teoria_de_navegacion)
        ExamSubject.CY_METEOROLOGY -> context.getString(R.string.meteorologia)
        ExamSubject.CY_NAVIGATION_CALCULATIONS -> context.getString(R.string.calculo_de_navegacion)
        ExamSubject.CY_ENGLISH -> context.getString(R.string.ingles)

        else -> context.getString(R.string.undefined_subject)
    }
}

fun ExamSubject.Companion.valueOfTitle(context: Context, title: String): ExamSubject {
    return entries.find { it.textValue(context) == title }!!
}