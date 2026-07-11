@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.weekendapps.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.PinDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.weekendapps.android.nav.Role
import com.weekendapps.android.nav.WeekendViewModel
import com.weekendapps.android.ui.screens.*
import com.weekendapps.android.ui.theme.*

/* ------------------------- Routes ------------------------- */
object Route {
    const val SPLASH = "splash"
    const val ONBOARD = "onboard"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val NEARBY = "nearby"
    const val SEARCH = "search"
    const val CATEGORY = "category/{cat}"
    const val DETAIL = "event/{id}"
    const val MAP = "map"
    const val SAVED = "saved"
    const val BOOKING = "booking/{id}"
    const val PAYMENT = "payment/{id}"
    const val TICKET = "ticket/{id}"
    const val PROFILE = "profile"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val DASHBOARD = "dashboard"
    const val CREATE = "create"
    const val ANALYTICS = "analytics"

    fun detail(id: String) = "event/$id"
    fun booking(id: String) = "booking/$id"
    fun payment(id: String) = "payment/$id"
    fun ticket(id: String) = "ticket/$id"
    fun category(cat: String) = "category/$cat"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeekendTheme(dark = false) {
                Surface(color = Cream) { WeekendApp() }
            }
        }
    }
}

@Composable
fun WeekendApp(vm: WeekendViewModel = viewModel()) {
    val nav = rememberNavController()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    // Bottom bar only appears on top-level destinations — never during checkout.
    val showBar = route in setOf(
        Route.HOME, Route.NEARBY, Route.SAVED, Route.PROFILE,
        Route.DASHBOARD, Route.CREATE, Route.ANALYTICS
    )

    Scaffold(
        containerColor = Cream,
        bottomBar = { if (showBar) WeekendBottomBar(nav, route, ui.role) }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = Route.SPLASH,
            modifier = Modifier.padding(bottom = if (showBar) pad.calculateBottomPadding() else 0.dp)
        ) { graph(nav, vm) }
    }
}

private fun NavGraphBuilder.graph(nav: NavHostController, vm: WeekendViewModel) {
    composable(Route.SPLASH) { SplashScreen(nav) }
    composable(Route.ONBOARD) { OnboardingScreen(nav) }
    composable(Route.LOGIN) { LoginScreen(nav) }
    composable(Route.REGISTER) { RegisterScreen(nav) }

    composable(Route.HOME) { HomeScreen(nav, vm) }
    composable(Route.NEARBY) { NearbyScreen(nav, vm) }
    composable(Route.SEARCH) { SearchScreen(nav) }
    composable(Route.MAP) { MapScreen(nav) }
    composable(Route.SAVED) { SavedScreen(nav, vm) }
    composable(
        Route.CATEGORY,
        arguments = listOf(navArgument("cat") { type = NavType.StringType })
    ) { CategoryScreen(nav, vm, it.arguments?.getString("cat") ?: "FOOD") }

    composable(
        Route.DETAIL,
        arguments = listOf(navArgument("id") { type = NavType.StringType })
    ) { EventDetailScreen(nav, vm, it.arguments?.getString("id")!!) }

    composable(Route.BOOKING, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
        BookingScreen(nav, vm, it.arguments?.getString("id")!!)
    }
    composable(Route.PAYMENT, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
        PaymentScreen(nav, vm, it.arguments?.getString("id")!!)
    }
    composable(Route.TICKET, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
        TicketScreen(nav, vm, it.arguments?.getString("id")!!)
    }

    composable(Route.PROFILE) { ProfileScreen(nav, vm) }
    composable(Route.NOTIFICATIONS) { NotificationsScreen(nav) }
    composable(Route.SETTINGS) { SettingsScreen(nav, vm) }

    composable(Route.DASHBOARD) { OrganizerDashboardScreen(nav) }
    composable(Route.CREATE) { CreateEventScreen(nav) }
    composable(Route.ANALYTICS) { AnalyticsScreen(nav) }
}

/* ------------------------- Bottom bar ------------------------- */
private data class NavItem(val route: String, val icon: ImageVector, val label: String)

@Composable
private fun WeekendBottomBar(nav: NavHostController, current: String?, role: Role) {
    val items = if (role == Role.PARTICIPANT) listOf(
        NavItem(Route.HOME, Icons.Filled.Home, "Home"),
        NavItem(Route.NEARBY, Icons.Outlined.PinDrop, "Nearby"),
        NavItem(Route.SAVED, Icons.Filled.Favorite, "Saved"),
        NavItem(Route.PROFILE, Icons.Filled.Person, "Profile")
    ) else listOf(
        NavItem(Route.DASHBOARD, Icons.Outlined.Dashboard, "Dashboard"),
        NavItem(Route.CREATE, Icons.Filled.Add, "Create"),
        NavItem(Route.ANALYTICS, Icons.Outlined.BarChart, "Analytics"),
        NavItem(Route.PROFILE, Icons.Filled.Person, "Profile")
    )

    Box {
        NavigationBar(containerColor = Color.White.copy(alpha = .96f), tonalElevation = 0.dp) {
            items.take(2).forEach { BarItem(it, current, nav) }
            Spacer(Modifier.weight(1f))   // room for the centre FAB
            items.drop(2).forEach { BarItem(it, current, nav) }
        }

        // Centre action: Search for participants, Create for organizers.
        FloatingActionButton(
            onClick = {
                if (role == Role.PARTICIPANT) nav.navigate(Route.SEARCH)
                else nav.navigate(Route.CREATE)
            },
            containerColor = Hibiscus,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.align(Alignment.TopCenter).offset(y = (-16).dp).size(56.dp)
        ) {
            Icon(if (role == Role.PARTICIPANT) Icons.Filled.Search else Icons.Filled.Add, "Search")
        }
    }
}

@Composable
private fun RowScope.BarItem(item: NavItem, current: String?, nav: NavHostController) {
    NavigationBarItem(
        selected = current == item.route,
        onClick = {
            nav.navigate(item.route) {
                popUpTo(nav.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        icon = { Icon(item.icon, item.label, Modifier.size(21.dp)) },
        label = { Text(item.label, fontSize = 10.sp) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Ink, selectedTextColor = Ink,
            unselectedIconColor = Mute, unselectedTextColor = Mute,
            indicatorColor = Marigold.copy(alpha = .25f)
        )
    )
}
