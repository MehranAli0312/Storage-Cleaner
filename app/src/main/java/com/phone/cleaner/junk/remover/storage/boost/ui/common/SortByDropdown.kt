package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.commonShape
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.util.AppManagerSortOption
import com.phone.cleaner.junk.remover.storage.boost.util.CleanerSortOption
import com.phone.cleaner.junk.remover.storage.boost.util.DocumentTypeFilterOption

/** 20%-opacity brand wash used behind the sort / filter chips. */
private val FilterChipGradient = Brush.horizontalGradient(
    colors = listOf(AppMainColor.copy(alpha = 0.2f), AppSecondaryColor.copy(alpha = 0.2f)),
)

@Composable
fun SortByDropdown(
    selected: CleanerSortOption,
    onSelected: (CleanerSortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedLabel = when (selected) {
        CleanerSortOption.SIZE -> stringResource(R.string.sort_by_size)
        CleanerSortOption.DATE -> stringResource(R.string.sort_by_date)
    }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(40.dp))
                .background(brush = FilterChipGradient, shape = RoundedCornerShape(40.dp))
                .clickable { expanded = true }
                .padding(horizontal = 18.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = stringResource(R.string.sort_by, selectedLabel),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = commonShape(),
                ),
            shape = commonShape()
        ) {
            CleanerSortOption.entries.forEach { option ->
                val label = when (option) {
                    CleanerSortOption.SIZE -> stringResource(R.string.sort_by_size)
                    CleanerSortOption.DATE -> stringResource(R.string.sort_by_date)
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onBackground,
                            ),
                        )
                    },
                    trailingIcon = if (selected == option) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check_mark),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    },
                )
            }
        }
    }
}

@Composable
fun AppManagerSortDropdown(
    selected: AppManagerSortOption,
    onSelected: (AppManagerSortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedLabel = when (selected) {
        AppManagerSortOption.SIZE -> stringResource(R.string.sort_by_size)
        AppManagerSortOption.USAGE -> stringResource(R.string.sort_by_usage)
    }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(40.dp))
                .background(brush = FilterChipGradient, shape = RoundedCornerShape(40.dp))
                .clickable { expanded = true }
                .padding(horizontal = 18.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = stringResource(R.string.sort_by, selectedLabel),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = commonShape(),
                ),
            shape = commonShape()
        ) {
            AppManagerSortOption.entries.forEach { option ->
                val label = when (option) {
                    AppManagerSortOption.SIZE -> stringResource(R.string.sort_by_size)
                    AppManagerSortOption.USAGE -> stringResource(R.string.sort_by_usage)
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onBackground,
                            ),
                        )
                    },
                    trailingIcon = if (selected == option) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check_mark),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    },
                )
            }
        }
    }
}

@Composable
fun AppManagerSortDropdownRow(
    selected: AppManagerSortOption,
    onSelected: (AppManagerSortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp),
    ) {
        AppManagerSortDropdown(
            selected = selected,
            onSelected = onSelected,
        )
    }
}


@Composable
fun FilterByTypeDropdown(
    selected: DocumentTypeFilterOption,
    onSelected: (DocumentTypeFilterOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedLabel = documentTypeFilterLabel(selected)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(40.dp))
                .background(brush = FilterChipGradient, shape = RoundedCornerShape(40.dp))
                .clickable { expanded = true }
                .padding(horizontal = 18.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = stringResource(R.string.filter_by, selectedLabel),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = commonShape(),
                ),
            shape = commonShape()
        ) {
            DocumentTypeFilterOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = documentTypeFilterLabel(option),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onBackground,
                            ),
                        )
                    },
                    trailingIcon = if (selected == option) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check_mark),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun documentTypeFilterLabel(option: DocumentTypeFilterOption): String = when (option) {
    DocumentTypeFilterOption.ALL -> stringResource(R.string.filter_all_files)
    DocumentTypeFilterOption.PDF -> stringResource(R.string.filter_pdf)
    DocumentTypeFilterOption.WORD -> stringResource(R.string.filter_word)
    DocumentTypeFilterOption.EXCEL -> stringResource(R.string.filter_excel)
    DocumentTypeFilterOption.POWERPOINT -> stringResource(R.string.filter_ppt)
    DocumentTypeFilterOption.TEXT -> stringResource(R.string.filter_text)
    DocumentTypeFilterOption.HTML -> stringResource(R.string.filter_html)
}

@Composable
fun FileCleanerFilterRow(
    sortOption: CleanerSortOption,
    onSortSelected: (CleanerSortOption) -> Unit,
    typeFilter: DocumentTypeFilterOption,
    onTypeFilterSelected: (DocumentTypeFilterOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SortByDropdown(
            selected = sortOption,
            onSelected = onSortSelected,
        )
        FilterByTypeDropdown(
            selected = typeFilter,
            onSelected = onTypeFilterSelected,
        )
    }
}
