package com.shido.weeboplayer.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.shido.weeboplayer.ui.player.WeeboPlayer
import com.shido.weeboplayer.ui.screen.Homescreen
import com.shido.weeboplayer.ui.screen.InFolderDetailScreen
import com.shido.weeboplayer.ui.screen.PermissionScreen
import com.shido.weeboplayer.ui.screen.SettingsScreen
import com.shido.weeboplayer.ui.viewmodel.WeeboViewModel

@Composable
fun NavigationManager(navHostController: NavHostController, viewModel: WeeboViewModel) {
    NavHost(
        navHostController,
        startDestination = Route.Homescreen.screenName
    ) {
        composable(
            route = Route.PermissionsScreen.screenName,
            enterTransition = { slideInVertically(tween(400)) { it / 2 } + fadeIn() },
            exitTransition = { slideOutVertically(tween(400)) { it / 4 } + fadeOut() },
            popEnterTransition = { slideInVertically(tween(400)) { it / 2 } + fadeIn() },
            popExitTransition = { slideOutVertically(tween(400)) { it / 4 } + fadeOut() }
        ) {
            PermissionScreen(navHostController, viewModel)
        }

        composable(
            route = Route.Homescreen.screenName,
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(300)) },
            popEnterTransition = { fadeIn(tween(300)) },
            popExitTransition = { fadeOut(tween(300)) }
        ) {
            Homescreen(navHostController, viewModel)
        }

        composable(
            route = Route.InFolderDetailScreen.screenName,
            enterTransition = { slideInVertically(tween(400)) { it / 3 } + fadeIn() },
            exitTransition = { slideOutVertically(tween(400)) { it / 3 } + fadeOut() },
            popEnterTransition = { slideInVertically(tween(400)) { it / 3 } + fadeIn() },
            popExitTransition = { slideOutVertically(tween(400)) { it / 3 } + fadeOut() }
        ) {
            InFolderDetailScreen(
                navHostController = navHostController,
                viewModel = viewModel
            )
        }

        composable(
            route = Route.SettingsScreen.screenName,
            enterTransition = { slideInVertically(tween(400)) { it / 3 } + fadeIn() },
            exitTransition = { slideOutVertically(tween(400)) { it / 3 } + fadeOut() },
            popEnterTransition = { slideInVertically(tween(400)) { it / 3 } + fadeIn() },
            popExitTransition = { slideOutVertically(tween(400)) { it / 3 } + fadeOut() }
        ) {
            SettingsScreen(viewModel, navHostController)
        }

        composable(
            route = Route.WeeboPlayer.screenName,
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(300)) },
            popEnterTransition = { fadeIn(tween(300)) },
            popExitTransition = { fadeOut(tween(300)) }
        ) {
            WeeboPlayer(viewModel, navHostController)
        }
    }
}