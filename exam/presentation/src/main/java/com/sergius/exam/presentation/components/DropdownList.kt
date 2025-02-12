package com.sergius.exam.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.sergius.core.presentation.designsystem.KeyboardArrowDownIcon
import com.sergius.core.presentation.designsystem.KeyboardArrowUpIcon

data class DropdownItem(
    val text: String,
    val modifier: Modifier = Modifier,
    val onClick: () -> Unit
)

@Composable
fun DropdownList(
    items: List<DropdownItem>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    itemsListHeight: Dp = 200.dp,
    itemsDividerColor: Color = MaterialTheme.colorScheme.onPrimary,
    itemsDividerThickness: Dp = 2.dp
) {
    var showDropdown by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(0.9f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // button
            Box(
                modifier = modifier
                    .clickable { showDropdown = false },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = items[selectedIndex].text,
                    modifier = Modifier.padding(4.dp))
            }

            // dropdown list
            Box {
                if (showDropdown) {
                    Popup(
                        alignment = Alignment.TopCenter,
                        properties = PopupProperties(
                            excludeFromSystemGesture = true,
                        ),
                        // to dismiss on click outside
                        onDismissRequest = { showDropdown = false }
                    ) {
                        Column(
                            modifier = modifier
                                .heightIn(max = itemsListHeight)
                                .border(width = 1.dp, color = itemsDividerColor),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                itemsIndexed(items) { index, item ->
                                    if (index != 0) {
                                        HorizontalDivider(
                                            thickness = itemsDividerThickness,
                                            color = itemsDividerColor)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.primary)
                                            .heightIn(min = 40.dp, max = 50.dp)
                                            .fillMaxWidth()
                                            .clickable {
                                                item.onClick()
                                                showDropdown = !showDropdown
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = item.text, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Image(
            imageVector = if (showDropdown) KeyboardArrowUpIcon else KeyboardArrowDownIcon,
            contentDescription = "dropdown icon",
            modifier = Modifier.weight(0.1f)
        )
    }


}