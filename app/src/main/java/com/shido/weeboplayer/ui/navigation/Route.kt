package com.shido.weeboplayer.ui.navigation

sealed class Route(val screenName: String) {

    data object WelcomeScreen : Route("welcome")
    data object Homescreen : Route("home")
    data object PermissionsScreen : Route("perm")

    data object InFolderDetailScreen : Route("detail")

    data object SettingsScreen : Route("setting")

    data object WeeboPlayer: Route("player")

}
