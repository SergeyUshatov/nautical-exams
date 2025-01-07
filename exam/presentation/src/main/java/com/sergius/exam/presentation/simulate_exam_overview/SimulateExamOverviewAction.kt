package com.sergius.exam.presentation.simulate_exam_overview

sealed interface SimulateExamOverviewAction {
    data object OnCategoryClick: SimulateExamOverviewAction
    data object OnStartClick: SimulateExamOverviewAction
    data object OnOpenResultClick: SimulateExamOverviewAction
}