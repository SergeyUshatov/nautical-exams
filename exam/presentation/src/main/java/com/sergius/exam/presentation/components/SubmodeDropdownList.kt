package com.sergius.exam.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.presentation.components.ext.textValue

@Composable
fun SubModeDropdownList(
    modes: List<ExamSubModeUi>,
    modifier: Modifier = Modifier
) {
    var selectedMode = if (modes.any { it.selected }) modes.first { it.selected } else modes.first()
    var showDropdown by remember { mutableStateOf(false) }

    val itemsList = modes.map {
        DropdownItem(
            text = it.textValue(),
            onClick = {
                selectedMode = it
            }
        )
    }

    SubModeItems(
        modifier = modifier,
        onClick = { showDropdown = true },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                DropdownList(
                    items = itemsList,
                    showDropdown = showDropdown,
                    onDismissRequest = { showDropdown = false },
                    onItemClick = { _ ->
                        showDropdown = !showDropdown
                        selectedMode.onClick()
                    },
                    selectedIndex = modes.indexOf(selectedMode),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    )



}

@Composable
private fun SubModeItems(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onClick() },
        verticalArrangement = Arrangement.Center
    ) {
        content()
    }
}