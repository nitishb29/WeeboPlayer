package com.shido.weeboplayer.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.shido.weeboplayer.ui.datamodel.MediaDetailModel
import com.shido.weeboplayer.ui.util.calculateTotalFolderSize
import com.shido.weeboplayer.ui.viewmodel.WeeboViewModel

@Composable
fun FolderDetailsSection(
    folderEntries: List<Map.Entry<String, List<MediaDetailModel>>>,
    isListModeSelected: Boolean,
    navHostController: NavHostController,
    viewModel: WeeboViewModel
) {
    if (isListModeSelected) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(folderEntries, key = { it.key }) { (folderName, videos) ->
                MediaDataListSection(
                    folderName = folderName,
                    totalFiles = videos.size,
                    totalSize = calculateTotalFolderSize(videos),
                    navHostController = navHostController,
                    viewModel = viewModel,
                    selectedFolderData = videos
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
            items(folderEntries, key = { it.key }) { (folderName, videos) ->
                MediaDetailCardSection(
                    folderName = folderName,
                    totalFiles = videos.size,
                    totalSize = calculateTotalFolderSize(videos),
                    navHostController = navHostController,
                    viewModel = viewModel,
                    selectedFolderData = videos
                )
            }
        }
    }
}