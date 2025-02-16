package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sergius.core.domain.exam.ExamCategory

@Composable
fun CategoryDropdownListSettingsItem(
    initialValue: ExamCategory,
    onItemSelected: (String) -> Unit = { }
) {
    val categories = ExamCategory.allCategories
    var selectedIndex = categories.indexOf(initialValue)
    var showDropdown by remember { mutableStateOf(false) }

    val itemList = categories.map {
        DropdownItem(
            text = it.name,
            onClick = {
                selectedIndex = categories.indexOf(it)
            }
        )
    }

    SettingsItem(
        onClick = { showDropdown = true },
        content = {
            DropdownList(
                items = itemList,
                showDropdown = showDropdown,
                onDismissRequest = { showDropdown = false },
                onItemClick = { value ->
                    showDropdown = !showDropdown
                    onItemSelected(value)
                },
                selectedIndex = selectedIndex,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    )
}