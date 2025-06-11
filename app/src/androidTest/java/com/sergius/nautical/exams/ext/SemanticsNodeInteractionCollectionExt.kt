package com.sergius.nautical.exams.ext

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionCollection

fun SemanticsNodeInteractionCollection.getTexts(): List<String> {
    return fetchSemanticsNodes()
        .mapIndexed { index, _ ->
            get(index).fetchSemanticsNode().config.getOrElse(SemanticsProperties.Text) { listOf() }
        }
        .flatten()
        .map { it.text }
}

fun SemanticsNodeInteraction.getTexts(): List<String> {
    return fetchSemanticsNode().config
        .getOrElse(SemanticsProperties.Text) { listOf() }
        .map { it.text }
}