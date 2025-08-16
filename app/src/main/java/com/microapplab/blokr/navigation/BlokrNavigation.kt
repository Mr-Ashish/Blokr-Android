package com.microapplab.blokr.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.microapplab.blokr.ui.screens.appselection.AppSelectionScreen
import com.microapplab.blokr.ui.screens.dashboard.DashboardScreen
import com.microapplab.blokr.ui.screens.home.HomeScreen
import com.microapplab.blokr.ui.screens.notifications.NotificationsScreen
import com.microapplab.blokr.ui.screens.schedule.ScheduleScreen
import com.microapplab.blokr.ui.screens.history.HistoryScreen

/**
 * Navigation routes for the Blokr app
 */
sealed class BlokrDestination(val route: String) {
    object Home : BlokrDestination("home")
    object Dashboard : BlokrDestination("dashboard") 
    object Notifications : BlokrDestination("notifications")
    object AppSelection : BlokrDestination("app_selection")
    object Schedules : BlokrDestination("schedules")
    object History : BlokrDestination("history")
}

/**
 * Main navigation graph for the Blokr app
 */
@Composable
fun BlokrNavigation(
    navController: NavHostController,
    contentPadding: PaddingValues,
    startDestination: String = BlokrDestination.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.padding(contentPadding)
    ) {
        composable(BlokrDestination.Home.route) {
            HomeScreen(
                onNavigateToAppSelection = {
                    navController.navigate(BlokrDestination.AppSelection.route)
                }
            )
        }
        
        composable(BlokrDestination.Dashboard.route) {
            DashboardScreen(
                onNavigateToAppSelection = {
                    navController.navigate(BlokrDestination.AppSelection.route)
                },
                onNavigateToSchedules = {
                    navController.navigate(BlokrDestination.Schedules.route)
                },
                onNavigateToHistory = {
                    navController.navigate(BlokrDestination.History.route)
                }
            )
        }
        
        composable(BlokrDestination.Notifications.route) {
            NotificationsScreen()
        }
        
        composable(BlokrDestination.AppSelection.route) {
            AppSelectionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(BlokrDestination.Schedules.route) {
            ScheduleScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(BlokrDestination.History.route) {
            HistoryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}