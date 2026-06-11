package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.exam.presentation.R

@Composable
fun CategoryDropdownListSettingsItem(
    initialValue: ExamCategory,
    onItemSelected: (String) -> Unit = { }
) {
    val categories = ExamCategory.entries.toList()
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
            Column {
                Text(
                    text = stringResource(R.string.selected_category),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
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
        }
    )
}