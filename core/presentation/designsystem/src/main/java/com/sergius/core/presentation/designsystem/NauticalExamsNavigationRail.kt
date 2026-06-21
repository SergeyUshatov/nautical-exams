package com.sergius.core.presentation.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.components.GradientBackground

@Composable
fun NauticalExamsNavigationRail(
    modifier: Modifier = Modifier,
    withGradient: Boolean = true,
    navigationBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {

    if (withGradient) {
        GradientBackground {
            Row(
                modifier = modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                ) {
                    navigationBar()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    content(PaddingValues())
                }
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                navigationBar()
            }
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            ) {
                Spacer(Modifier.width(8.dp))
                content(PaddingValues())
            }
        }
    }

}