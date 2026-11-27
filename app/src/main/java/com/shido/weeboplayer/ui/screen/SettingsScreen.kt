package com.shido.weeboplayer.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.shido.weeboplayer.R
import com.shido.weeboplayer.ui.navigation.Route
import com.shido.weeboplayer.ui.viewmodel.WeeboViewModel

@Composable
fun SettingsScreen(
    viewModel: WeeboViewModel,
    navHostController: NavHostController
) {
    BackHandler {
        navHostController.popBackStack()
    }

    val isListMode = viewModel.isListModeSelected.value
    val isFolderMode = viewModel.isFolderModeSelected.value
    val sortBy = viewModel.defaultSortBy.value
    val isAscending = viewModel.isSortAscending.value
    val showRecentlyWatched = viewModel.continueWatching.value
    val defaultSpeed = viewModel.defaultPlaybackSpeed.floatValue
    val subtitleSizeIndex = viewModel.subtitleSizeIndex.intValue
    val autoPlayNext = viewModel.autoPlayNext.value

    val sortOptions = listOf("Name", "Date", "Size")
    val speedOptions = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    val subtitleSizeOptions = listOf("Small", "Normal", "Large")

    // Contextual direction options based on selected sort category
    val directionOptions: List<Pair<String, Boolean>> = when (sortBy) {
        "Date" -> listOf("Newest First" to false, "Oldest First" to true)
        "Size" -> listOf("Largest First" to false, "Smallest First" to true)
        else -> listOf("A → Z" to true, "Z → A" to false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = { navHostController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Settings",
                fontFamily = FontFamily(Font(R.font.poppins_extrabold)),
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Library & Appearance
            item {
                SettingsSectionCard(title = "Library & Appearance") {
                    Text(
                        text = "Browse Mode",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SelectableOptionTile(
                            label = "Folders",
                            icon = Icons.Rounded.Folder,
                            selected = isFolderMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.isFolderModeSelected.value = true
                                viewModel.updateSettings { it.copy(isFolderMode = true) }
                            }
                        )
                        SelectableOptionTile(
                            label = "All Videos",
                            icon = Icons.Rounded.Videocam,
                            selected = !isFolderMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.isFolderModeSelected.value = false
                                viewModel.updateSettings { it.copy(isFolderMode = false) }
                            }
                        )
                    }

                    Text(
                        text = "Layout Style",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SelectableOptionTile(
                            label = "List View",
                            icon = Icons.AutoMirrored.Rounded.List,
                            selected = isListMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.isListModeSelected.value = true
                                viewModel.updateSettings { it.copy(isListMode = true) }
                            }
                        )
                        SelectableOptionTile(
                            label = "Grid View",
                            icon = Icons.Rounded.GridView,
                            selected = !isListMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.isListModeSelected.value = false
                                viewModel.updateSettings { it.copy(isListMode = false) }
                            }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    SettingsSwitchRow(
                        title = "Continue Watching Banner",
                        subtitle = "Show your last watched video at the top of Home",
                        checked = showRecentlyWatched,
                        onCheckedChange = { checked ->
                            viewModel.continueWatching.value = checked
                            viewModel.updateSettings { it.copy(showRecentlyWatched = checked) }
                        }
                    )
                }
            }

            // Default Sorting (Dynamic Order Options Based on Selection)
            item {
                SettingsSectionCard(title = "Default Sorting") {
                    Text(
                        text = "Sort By",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sortOptions.forEach { option ->
                            val selected = sortBy == option
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    // Apply intuitive default direction when switching category
                                    val defaultAsc = option == "Name"
                                    viewModel.defaultSortBy.value = option
                                    viewModel.isSortAscending.value = defaultAsc
                                    viewModel.updateSettings {
                                        it.copy(sortBy = option, isAscending = defaultAsc)
                                    }
                                },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                label = {
                                    Text(
                                        text = option,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily(Font(R.font.poppins_semibold))
                                    )
                                },
                                shape = CircleShape,
                                border = null,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }

                    Text(
                        text = "Order",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        directionOptions.forEach { (label, ascValue) ->
                            val isSelected = isAscending == ascValue
                            SelectableOptionTile(
                                label = label,
                                icon = if (ascValue) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                selected = isSelected,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    viewModel.isSortAscending.value = ascValue
                                    viewModel.updateSettings { it.copy(isAscending = ascValue) }
                                }
                            )
                        }
                    }
                }
            }

            // Playback & Subtitles
            item {
                SettingsSectionCard(title = "Playback & Subtitles") {
                    Text(
                        text = "Default Playback Speed",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        speedOptions.forEach { speed ->
                            val selected = defaultSpeed == speed
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    viewModel.defaultPlaybackSpeed.floatValue = speed
                                    viewModel.updateSettings { it.copy(defaultPlaybackSpeed = speed) }
                                },
                                label = {
                                    Text(
                                        text = "${speed}x",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily(Font(R.font.poppins_semibold))
                                    )
                                },
                                shape = CircleShape,
                                border = null,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }

                    Text(
                        text = "Default Subtitle Size",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subtitleSizeOptions.forEachIndexed { index, label ->
                            val selected = subtitleSizeIndex == index
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    viewModel.subtitleSizeIndex.intValue = index
                                    viewModel.updateSettings { it.copy(subtitleSizeIndex = index) }
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily(Font(R.font.poppins_semibold))
                                    )
                                },
                                shape = CircleShape,
                                border = null,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    SettingsSwitchRow(
                        title = "Auto-Play Next Episode",
                        subtitle = "Automatically play the next video in the folder",
                        checked = autoPlayNext,
                        onCheckedChange = { checked ->
                            viewModel.autoPlayNext.value = checked
                            viewModel.updateSettings { it.copy(autoPlayNext = checked) }
                        }
                    )
                }
            }

            // Permissions & Storage
            item {
                SettingsSectionCard(title = "Permissions & Data") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                navHostController.navigate(Route.PermissionsScreen.screenName) {
                                    launchSingleTop = true
                                }
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Permission Manager",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = FontFamily(Font(R.font.poppins_semibold))
                            )
                            Text(
                                text = "Manage video storage access",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.clearWatchHistory() }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.errorContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Clear Watch History",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = FontFamily(Font(R.font.poppins_semibold))
                            )
                            Text(
                                text = "Remove all saved resume timestamps",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            fontFamily = FontFamily(Font(R.font.poppins_semibold)),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}

@Composable
private fun SelectableOptionTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = contentColor,
            fontFamily = FontFamily(Font(R.font.poppins_semibold)),
            maxLines = 1
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = FontFamily(Font(R.font.poppins_semibold))
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}