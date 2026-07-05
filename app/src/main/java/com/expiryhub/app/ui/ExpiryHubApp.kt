package com.expiryhub.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.expiryhub.app.ui.edit.EditScreen
import com.expiryhub.app.ui.home.HomeScreen
import com.expiryhub.app.ui.settings.*

@Composable
fun ExpiryHubApp(settingsViewModel: SettingsViewModel) {
    val nav = rememberNavController()
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    Scaffold(bottomBar = {
        if (current in listOf("home", "settings")) NavigationBar {
            listOf(Triple("home","Home",Icons.Outlined.Home), Triple("settings","Settings",Icons.Outlined.Settings)).forEach { (route,label,icon) ->
                NavigationBarItem(selected = current == route, onClick = { nav.navigate(route) {
                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(icon,null) }, label = { Text(label) })
            }
        }
    }) { padding -> NavHost(nav, "home", Modifier) {
        composable("home") { HomeScreen(padding, onAdd = { nav.navigate("edit/new") }, onEdit = { nav.navigate("edit/$it") }) }
        composable("edit/{id}") { EditScreen(onBack = nav::popBackStack) }
        composable("settings") { SettingsScreen(padding, settingsViewModel, onPrivacy = { nav.navigate("privacy") }, onTerms = { nav.navigate("terms") }, onAbout = { nav.navigate("about") }) }
        composable("privacy") { PrivacyScreen(nav::popBackStack) }
        composable("terms") { TermsScreen(nav::popBackStack) }
        composable("about") { AboutScreen(nav::popBackStack) }
    } }
}
