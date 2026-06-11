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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.sergius.core.presentation.designsystem.KeyboardArrowDownIcon
import com.sergius.core.presentation.designsystem.KeyboardArrowUpIcon
import com.sergius.exam.presentation.R

data class DropdownItem(
    val text: String,
    val modifier: Modifier = Modifier,
    val onClick: () -> Unit
)

@Composable
fun DropdownList(
    items: List<DropdownItem>,
    showDropdown: Boolean,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onItemClick: (String) -> Unit = {},
    onDismissRequest: () -> Unit = {},
    itemsListHeight: Dp = 200.dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(0.9f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            // button
            Box(
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = items[selectedIndex].text,
                    color = MaterialTheme.colorScheme.onSurface,
                )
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
                        onDismissRequest = onDismissRequest
                    ) {
                        val color = MaterialTheme.colorScheme.onPrimary
                        Column(
                            modifier = modifier
                                .heightIn(max = itemsListHeight)
                                .border(width = 1.dp, color = color),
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
                                            thickness = 2.dp,
                                            color = color
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .testTag("item_${item.text}")
                                            .background(MaterialTheme.colorScheme.primary)
                                            .heightIn(min = 40.dp, max = 50.dp)
                                            .fillMaxWidth()
                                            .clickable {
                                                item.onClick()
                                                onItemClick(item.text)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.text,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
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
            contentDescription = stringResource(R.string.dropdown_icon),
            modifier = Modifier.weight(0.1f)
        )
    }
}