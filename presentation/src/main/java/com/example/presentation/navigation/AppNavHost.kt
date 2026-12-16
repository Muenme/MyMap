package com.example.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.presentation.R
import com.example.presentation.addpoint.AddPointScreen
import com.example.presentation.map.MapScreen
import com.example.presentation.search.SearchScreen
import com.example.presentation.ui.theme.LightSurfaceVariant
import com.example.presentation.ui.theme.Radius
import com.example.presentation.permission.rememberLocationPermission

/** Поиск, запущенный с карты: сразу показывает ближайшие туалеты. */
private const val SEARCH_EMERGENCY_ROUTE = "search/emergency"
/** Экран «Добавить точку». Открывается с карты, нижняя панель остается. */
private const val ADD_POINT_ROUTE = "add_point"

/** Вкладки нижней навигации в порядке из макета. */
enum class MainTab(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    MAP("map", R.string.tab_map, Icons.Filled.Place, Icons.Outlined.Place),
    SEARCH("search", R.string.tab_search, Icons.Filled.Search, Icons.Outlined.Search),
    ROUTE("route", R.string.tab_route, Icons.Filled.Map, Icons.Outlined.Map),
    PROFILE("profile", R.string.tab_profile, Icons.Filled.Person, Icons.Outlined.Person),
}

/** Граф навигации с нижней панелью. Стартовая вкладка: «Карта». Разрешение на геопозицию запрашивается здесь, при старте. */
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Для подсветки вкладки берем часть маршрута до «/»: «search/emergency» подсвечивает «Поиск».
    val route = backStackEntry?.destination?.route
    // На экране «Добавить точку» подсвечивается «Карта», как на макете.
    val currentTab = if (route == ADD_POINT_ROUTE) MainTab.MAP.route else route?.substringBefore('/')
    val locationPermission = rememberLocationPermission(requestOnStart = true)

    Scaffold(
        modifier = modifier,
        bottomBar = {
            MainBottomBar(
                currentRoute = currentTab,
                onTabSelected = { tab -> navController.navigateToTab(tab) },
            )
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = MainTab.MAP.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(MainTab.MAP.route) {
                MapScreen(
                    locationPermission = locationPermission,
                    onEmergencyClick = { navController.navigate(SEARCH_EMERGENCY_ROUTE) },
                    onAddPointClick = { navController.navigate(ADD_POINT_ROUTE) },
                )
            }
            composable(MainTab.SEARCH.route) { SearchScreen() }
            composable(SEARCH_EMERGENCY_ROUTE) { SearchScreen(startInEmergency = true) }
            composable(ADD_POINT_ROUTE) {
                AddPointScreen(onFinish = { navController.popBackStack() })
            }
            // Заглушки: «Маршрут» и «Профиль» пока открывают экран поиска.
            composable(MainTab.ROUTE.route) { SearchScreen() }
            composable(MainTab.PROFILE.route) { SearchScreen() }
        }
    }
}

@Composable
private fun MainBottomBar(
    currentRoute: String?,
    onTabSelected: (MainTab) -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val barShape = RoundedCornerShape(topStart = Radius.xl, topEnd = Radius.xl)

    NavigationBar(
        modifier = Modifier.clip(barShape),
        containerColor = if (dark) NavigationBarDefaults.containerColor else LightSurfaceVariant,
    ) {
        MainTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(tab.labelRes)) },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
            )
        }
    }
}

/** Переход на вкладку без накопления стека: состояние вкладки сохраняется. */
private fun NavHostController.navigateToTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}