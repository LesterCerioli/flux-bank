package com.fluxbank.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fluxbank.app.ui.screens.ActivityScreen
import com.fluxbank.app.ui.screens.AuthPlaceholderScreen
import com.fluxbank.app.ui.screens.HomeScreen
import com.fluxbank.app.ui.screens.InsightsScreen
import com.fluxbank.app.ui.screens.ProfileScreen
import com.fluxbank.app.ui.screens.WalletScreen
import com.fluxbank.app.ui.screens.WelcomeScreen
import com.fluxbank.app.ui.theme.CardBackground
import com.fluxbank.app.ui.theme.PrimaryAccent
import com.fluxbank.app.ui.theme.SecondaryText

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
}

enum class MainTab(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Outlined.Home),
    Activity("activity", "Activity", Icons.Outlined.ReceiptLong),
    Wallet("wallet", "Wallet", Icons.Outlined.AccountBalanceWallet),
    Insights("insights", "Insights", Icons.Outlined.Insights),
    Profile("profile", "Profile", Icons.Outlined.Person)
}

@Composable
fun AppNavigation() {
    val rootNav = rememberNavController()
    NavHost(navController = rootNav, startDestination = Routes.WELCOME) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onCreateAccount = { rootNav.navigate(Routes.REGISTER) },
                onLogin = { rootNav.navigate(Routes.LOGIN) }
            )
        }
        composable(Routes.LOGIN) {
            AuthPlaceholderScreen(
                title = "Log In",
                subtitle = "Securely access your Flux Bank account.",
                primaryAction = "Continue to demo home",
                onPrimary = {
                    rootNav.navigate(Routes.MAIN) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onBack = { rootNav.popBackStack() }
            )
        }
        composable(Routes.REGISTER) {
            AuthPlaceholderScreen(
                title = "Create an Account",
                subtitle = "Start your premium digital banking experience.",
                primaryAction = "Continue to demo home",
                onPrimary = {
                    rootNav.navigate(Routes.MAIN) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onBack = { rootNav.popBackStack() }
            )
        }
        composable(Routes.MAIN) {
            MainScaffold(onSignOut = {
                rootNav.navigate(Routes.WELCOME) {
                    popUpTo(Routes.MAIN) { inclusive = true }
                }
            })
        }
    }
}

@Composable
private fun MainScaffold(onSignOut: () -> Unit) {
    val nav = rememberNavController()
    val items = MainTab.entries
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color(0xFF050B19),
        bottomBar = {
            NavigationBar(containerColor = CardBackground) {
                val backStack by nav.currentBackStackEntryAsState()
                val current = backStack?.destination
                items.forEach { tab ->
                    val selected = current?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryAccent,
                            selectedTextColor = PrimaryAccent,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText,
                            indicatorColor = CardBackground
                        )
                    )
                }
            }
        }
    ) { inner ->
        NavHost(navController = nav, startDestination = MainTab.Home.route, modifier = Modifier.padding(inner)) {
            composable(MainTab.Home.route) { HomeScreen() }
            composable(MainTab.Activity.route) { ActivityScreen() }
            composable(MainTab.Wallet.route) { WalletScreen() }
            composable(MainTab.Insights.route) { InsightsScreen() }
            composable(MainTab.Profile.route) { ProfileScreen(onSignOut = onSignOut) }
        }
    }
}
