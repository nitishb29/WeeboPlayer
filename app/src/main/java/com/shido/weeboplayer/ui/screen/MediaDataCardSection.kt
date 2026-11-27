package com.shido.weeboplayer.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.shido.weeboplayer.R
import com.shido.weeboplayer.ui.datamodel.MediaDetailModel
import com.shido.weeboplayer.ui.navigation.Route
import com.shido.weeboplayer.ui.viewmodel.WeeboViewModel

@Composable
fun MediaDetailCardSection(
    folderName: String,
    totalFiles: Int,
    totalSize: String,
    navHostController: NavHostController,
    viewModel: WeeboViewModel,
    selectedFolderData: List<MediaDetailModel>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable {
                viewModel.selectedFolderName.value = folderName
                viewModel.selectedPlaylist.clear()
                viewModel.selectedPlaylist.addAll(selectedFolderData)
                navHostController.navigate(Route.InFolderDetailScreen.screenName) {
                    launchSingleTop = true
                }
            }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Folder,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(34.dp)
        )

        Text(
            text = folderName,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = FontFamily(Font(R.font.poppins_semibold)),
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (totalFiles == 1) "1 video" else "$totalFiles videos",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = FontFamily(Font(R.font.plus_jakarta_sans))
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = totalSize,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily(Font(R.font.poppins_semibold))
            )
        }
    }
}