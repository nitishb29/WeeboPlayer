package com.shido.weeboplayer.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.shido.weeboplayer.R
import com.shido.weeboplayer.data.local.WatchHistoryEntity
import com.shido.weeboplayer.ui.navigation.Route
import com.shido.weeboplayer.ui.util.formatDuration
import com.shido.weeboplayer.ui.util.naturalOrderComparator
import com.shido.weeboplayer.ui.viewmodel.WeeboViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Homescreen(
    navHostController: NavHostController,
    viewModel: WeeboViewModel
) {
    val isListModeSelected = viewModel.isListModeSelected.value
    val isFolderModeSelected = viewModel.isFolderModeSelected.value
    val showRecentlyWatched = viewModel.continueWatching.value
    val latestWatched = viewModel.latestWatched.value
    val mappedData = viewModel.folderWithVideosMap.value
    val sortBy = viewModel.defaultSortBy.value
    val isAscending = viewModel.isSortAscending.value

    var searchQuery by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current.applicationContext

    val filteredFolders = remember(mappedData, searchQuery, sortBy, isAscending) {
        val entries = mappedData.entries.filter { (folder, _) ->
            searchQuery.isBlank() || folder.contains(searchQuery, ignoreCase = true)
        }
        val sorted = when (sortBy) {
            "Date" -> entries.sortedBy { (_, videos) -> videos.maxOfOrNull { it.addedDate } ?: "" }
            "Size" -> entries.sortedBy { (_, videos) ->
                videos.sumOf { it.originalSize.toLongOrNull() ?: 0L }
            }
            else -> entries.sortedWith(compareBy(naturalOrderComparator) { it.key })
        }
        if (isAscending) sorted else sorted.reversed()
    }

    val filteredVideos = remember(
        viewModel.allFileList.toList(),
        searchQuery,
        sortBy,
        isAscending
    ) {
        val list = viewModel.allFileList.filter { video ->
            searchQuery.isBlank() ||
                    video.mediaTitle.contains(searchQuery, ignoreCase = true) ||
                    video.folderName.contains(searchQuery, ignoreCase = true)
        }
        val sorted = when (sortBy) {
            "Date" -> list.sortedBy { it.addedDate }
            "Size" -> list.sortedBy { it.originalSize.toLongOrNull() ?: 0L }
            else -> list.sortedWith(compareBy(naturalOrderComparator) { it.mediaTitle })
        }
        if (isAscending) sorted else sorted.reversed()
    }

    PullToRefreshBox(
        state = pullState,
        isRefreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            scope.launch {
                viewModel.refetchFiles(context)
                delay(600.milliseconds)
                isRefreshing = false
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        indicator = {
            PullToRefreshDefaults.IndicatorBox(
                state = pullState,
                isRefreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(48.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeCap = StrokeCap.Round,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(10.dp))
            HomeTopBar(
                isListMode = isListModeSelected,
                onToggleLayout = {
                    val next = !isListModeSelected
                    viewModel.isListModeSelected.value = next
                    viewModel.updateSettings { it.copy(isListMode = next) }
                },
                onOpenSettings = {
                    navHostController.navigate(Route.SettingsScreen.screenName) {
                        launchSingleTop = true
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Borderless Pill Search Bar
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (isFolderModeSelected) "Search folders..." else "Search videos...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Theme-Adaptive Continue Watching Card
            AnimatedVisibility(
                visible = showRecentlyWatched && latestWatched != null && searchQuery.isBlank(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                latestWatched?.let { history ->
                    Column(modifier = Modifier.padding(bottom = 16.dp)) {
                        Text(
                            text = "Continue Watching",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.poppins_semibold))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        RecentlyWatchedCard(
                            history = history,
                            onClick = {
                                val folderVideos = mappedData[history.folderName]
                                    ?.sortedWith(compareBy(naturalOrderComparator) { it.mediaTitle })
                                    ?: viewModel.allFileList.toList()
                                viewModel.selectedPlaylist.clear()
                                viewModel.selectedPlaylist.addAll(folderVideos)
                                viewModel.selectedVideoID.value = history.mediaId
                                navHostController.navigate(Route.WeeboPlayer.screenName) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }
            }

            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isFolderModeSelected) {
                        "Folders (${filteredFolders.size})"
                    } else {
                        "All Videos (${filteredVideos.size})"
                    },
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold))
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isFolderModeSelected) {
                if (filteredFolders.isEmpty()) {
                    EmptyMediaPlaceholder(
                        message = if (!viewModel.isVideoPermGranted.value) {
                            "Video permission is required to scan your library."
                        } else {
                            "No video folders found on this device."
                        }
                    )
                } else {
                    FolderDetailsSection(
                        folderEntries = filteredFolders,
                        isListModeSelected = isListModeSelected,
                        navHostController = navHostController,
                        viewModel = viewModel
                    )
                }
            } else {
                if (filteredVideos.isEmpty()) {
                    EmptyMediaPlaceholder(message = "No videos found.")
                } else if (isListModeSelected) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredVideos, key = { it.id }) { video ->
                            val progress = viewModel.watchHistoryMap[video.id]?.progressFraction ?: 0f
                            MediaDetailRow(
                                currentItem = video,
                                watchProgress = progress,
                                onClick = {
                                    viewModel.selectedPlaylist.clear()
                                    viewModel.selectedPlaylist.addAll(filteredVideos)
                                    viewModel.selectedVideoID.value = video.id
                                    navHostController.navigate(Route.WeeboPlayer.screenName) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredVideos, key = { it.id }) { video ->
                            val progress = viewModel.watchHistoryMap[video.id]?.progressFraction ?: 0f
                            MediaDetailsCard(
                                currentItem = video,
                                watchProgress = progress,
                                onClick = {
                                    viewModel.selectedPlaylist.clear()
                                    viewModel.selectedPlaylist.addAll(filteredVideos)
                                    viewModel.selectedVideoID.value = video.id
                                    navHostController.navigate(Route.WeeboPlayer.screenName) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    isListMode: Boolean,
    onToggleLayout: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Weebo Player",
                fontFamily = FontFamily(Font(R.font.poppins_extrabold)),
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Local Media Library",
                fontFamily = FontFamily(Font(R.font.plus_jakarta_sans)),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }

        IconButton(
            onClick = onToggleLayout,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Icon(
                imageVector = if (isListMode) Icons.Rounded.GridView else Icons.AutoMirrored.Rounded.List,
                contentDescription = "Switch Layout",
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = onOpenSettings,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun RecentlyWatchedCard(
    history: WatchHistoryEntity,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(116.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = history.mediaUriString.toUri(),
                    contentDescription = history.mediaTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = history.folderName,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = history.mediaTitle,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold)),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Resume at ${formatDuration(history.lastPositionMs)} / ${formatDuration(history.durationMs)}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Resume",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { history.progressFraction },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun EmptyMediaPlaceholder(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.VideoLibrary,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
        )
    }
}