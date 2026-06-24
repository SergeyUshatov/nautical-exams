package com.sergius.exam.presentation.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.presentation.designsystem.AnchoringIcon
import com.sergius.core.presentation.designsystem.BeaconingIcon
import com.sergius.core.presentation.designsystem.CollisionRegulationsIcon
import com.sergius.core.presentation.designsystem.EmergencyIcon
import com.sergius.core.presentation.designsystem.EnglishIcon
import com.sergius.core.presentation.designsystem.LegislationIcon
import com.sergius.core.presentation.designsystem.ManeuveringIcon
import com.sergius.core.presentation.designsystem.MeteorologyIcon
import com.sergius.core.presentation.designsystem.NavigationCalculationIcon
import com.sergius.core.presentation.designsystem.NavigationTheoryIcon
import com.sergius.core.presentation.designsystem.NomenclatureIcon
import com.sergius.core.presentation.designsystem.SafetyIcon

@Composable
fun ExamSubject.getSubjectImage(): ImageVector {
    return when (this) {
        ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE -> NomenclatureIcon
        ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS -> AnchoringIcon
        ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA -> SafetyIcon
        ExamSubject.PNB_PER_LEGISLATION -> LegislationIcon
        ExamSubject.PNB_PER_BEACONING -> BeaconingIcon
        ExamSubject.PNB_PER_COLLISIONS_REGULATIONS -> CollisionRegulationsIcon
        ExamSubject.PER_MANEUVERING_AND_NAVIGATION -> ManeuveringIcon
        ExamSubject.PER_EMERGENCIES_AT_SEA -> EmergencyIcon
        ExamSubject.PER_METEOROLOGY -> MeteorologyIcon
        ExamSubject.PER_NAVIGATION_THEORY -> NavigationTheoryIcon
        ExamSubject.PER_NAVIGATION_CHART -> NavigationCalculationIcon

        ExamSubject.PY_SAFETY_AT_SEA -> SafetyIcon
        ExamSubject.PY_METEOROLOGY -> MeteorologyIcon
        ExamSubject.PY_NAVIGATION_THEORY -> NavigationTheoryIcon
        ExamSubject.PY_NAVIGATION_CHART -> NavigationCalculationIcon

        ExamSubject.CY_NAVIGATION_THEORY -> NavigationTheoryIcon
        ExamSubject.CY_METEOROLOGY -> MeteorologyIcon
        ExamSubject.CY_NAVIGATION_CALCULATIONS -> NavigationCalculationIcon
        ExamSubject.CY_ENGLISH -> EnglishIcon
    }
}