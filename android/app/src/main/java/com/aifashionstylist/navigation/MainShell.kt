package com.aifashionstylist.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.InkMuted
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.feature.catalog.CatalogScreen
import com.aifashionstylist.feature.collections.CollectionsScreen
import com.aifashionstylist.feature.home.HomeScreen
import com.aifashionstylist.feature.outfit.OutfitDetailScreen
import com.aifashionstylist.feature.profile.ProfileScreen
import com.aifashionstylist.feature.stylist.StylistScreen
import com.aifashionstylist.feature.tryon.TryOnScreen
import com.aifashionstylist.feature.wardrobe.WardrobeScreen

private data class Tab(
    val route: String,
    val navRoute: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

private val tabs = listOf(
    Tab(Routes.Home, Routes.Home, "Home", Icons.Rounded.Home, Icons.Rounded.Home),
    Tab(Routes.Wardrobe, Routes.Wardrobe, "Wardrobe", Icons.Rounded.Checkroom, Icons.Rounded.Checkroom),
    Tab(Routes.Stylist, Routes.stylist(), "Stylist", Icons.Rounded.AutoAwesome, Icons.Rounded.AutoAwesome),
    Tab(Routes.TryOn, Routes.tryOn(), "Try on", Icons.Rounded.PhotoCamera, Icons.Rounded.PhotoCamera),
    Tab(Routes.Profile, Routes.Profile, "Profile", Icons.Rounded.Person, Icons.Rounded.Person),
)

@Composable
fun MainShell(onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.mainTabs

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Cream, contentColor = MaterialTheme.colorScheme.onSurface) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.switchTab(tab.navRoute) },
                            icon = {
                                Icon(
                                    if (selected) tab.selectedIcon else tab.icon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = SoftPink,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Home,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.Home) {
                HomeScreen(
                    onOpenProfile = { navController.switchTab(Routes.Profile) },
                    onOpenWardrobe = { navController.switchTab(Routes.Wardrobe) },
                    onOpenStylist = { occasion ->
                        if (occasion == null) {
                            navController.switchTab(Routes.stylist())
                        } else {
                            navController.navigate(Routes.stylist(occasion)) { launchSingleTop = true }
                        }
                    },
                    onOpenTryOn = { outfitId, name ->
                        navController.navigate(Routes.tryOn(outfitId, name))
                    },
                    onOpenOutfit = { outfitId ->
                        navController.navigate(Routes.outfit(outfitId))
                    },
                )
            }

            composable(Routes.Wardrobe) {
                WardrobeScreen(
                    onOpenCatalog = { navController.navigate(Routes.Catalog) },
                )
            }

            composable(
                route = Routes.Stylist,
                arguments = listOf(
                    navArgument("occasion") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
            ) { entry ->
                StylistScreen(
                    initialOccasion = entry.arguments?.getString("occasion"),
                    onTryOn = { outfitId, name ->
                        navController.navigate(Routes.tryOn(outfitId, name))
                    },
                    onOpenOutfit = { outfitId ->
                        navController.navigate(Routes.outfit(outfitId))
                    },
                    onOpenWardrobe = { navController.switchTab(Routes.Wardrobe) },
                )
            }

            composable(
                route = Routes.TryOn,
                arguments = listOf(
                    navArgument("outfitId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("outfitName") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
            ) { entry ->
                TryOnScreen(
                    initialOutfitId = entry.arguments?.getString("outfitId"),
                    initialOutfitName = entry.arguments?.getString("outfitName"),
                    onOpenStylist = { navController.switchTab(Routes.stylist()) },
                )
            }

            composable(Routes.Profile) {
                ProfileScreen(
                    onSignOut = onSignOut,
                    onOpenCollections = { tab -> navController.navigate(Routes.collections(tab)) },
                )
            }

            composable(Routes.Catalog) {
                CatalogScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = Routes.Collections,
                arguments = listOf(
                    navArgument("tab") {
                        type = NavType.IntType
                        defaultValue = 0
                    },
                ),
            ) { entry ->
                CollectionsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenOutfit = { outfitId ->
                        navController.navigate(Routes.outfit(outfitId))
                    },
                    initialTab = entry.arguments?.getInt("tab") ?: 0,
                )
            }

            composable(
                route = Routes.OutfitDetail,
                arguments = listOf(navArgument("outfitId") { type = NavType.StringType }),
            ) { entry ->
                OutfitDetailScreen(
                    outfitId = entry.arguments?.getString("outfitId").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onTryOn = { outfitId, name ->
                        navController.navigate(Routes.tryOn(outfitId, name))
                    },
                )
            }
        }
    }
}

private fun NavHostController.switchTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
