package com.sergius.exam.presentation.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.sergius.core.domain.exam.ExamSubject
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

data class ExamSubjectUi(
    val subject: ExamSubject,
    val onClick: () -> Unit = {}
)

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