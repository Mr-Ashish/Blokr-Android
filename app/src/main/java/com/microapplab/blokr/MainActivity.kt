package com.microapplab.blokr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.microapplab.blokr.core.permissions.PermissionManager
import com.microapplab.blokr.navigation.BlokrDestination
import com.microapplab.blokr.navigation.BlokrNavigation
import com.microapplab.blokr.ui.components.PermissionDisclaimerBar
import com.microapplab.blokr.ui.components.PermissionExplanationDialog
import com.microapplab.blokr.ui.components.StepByStepPermissionDialog
import com.microapplab.blokr.ui.theme.BlokrTheme
import com.microapplab.blokr.ui.viewmodels.PermissionStatusViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            BlokrTheme {
                BlokrApp()
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Will trigger permission refresh when user returns from settings
        // Force permission status update when returning from settings
    }
}

@Composable
fun BlokrApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    
    // Permission management
    val permissionViewModel: PermissionStatusViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val permissionManager = PermissionManager(context)
                return PermissionStatusViewModel(permissionManager) as T
            }
        }
    )
    
    val permissionStatus by permissionViewModel.permissionStatus.collectAsState()
    val shouldShowDisclaimer by permissionViewModel.shouldShowDisclaimer.collectAsState()
    val showPermissionDialog by permissionViewModel.showPermissionDialog.collectAsState()
    val showStepByStepDialog by permissionViewModel.showStepByStepDialog.collectAsState()
    
    // Refresh permissions when app resumes
    LaunchedEffect(Unit) {
        permissionViewModel.onActivityResumed()
    }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Column {
                // Permission disclaimer bar above navigation
                if (shouldShowDisclaimer) {
                    PermissionDisclaimerBar(
                        permissionStatus = permissionStatus,
                        onGrantPermissions = {
                            permissionViewModel.requestMissingPermissions(context as ComponentActivity)
                        },
                        onDismiss = {
                            permissionViewModel.dismissDisclaimer()
                        }
                    )
                }
                
                BlokrBottomNavigation(
                    onNavigationSelected = { destination ->
                        navController.navigate(destination.route) {
                            // Pop up to the start destination of the graph to
                            // avoid building up a large stack of destinations
                            // on the back stack as users select items
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            // Avoid multiple copies of the same destination when
                            // reselecting the same item
                            launchSingleTop = true
                            // Restore state when reselecting a previously selected item
                            restoreState = true
                        }
                    },
                    currentDestination = navController.currentBackStackEntryAsState().value?.destination
                )
            }
        }
    ) { innerPadding ->
        BlokrNavigation(
            navController = navController,
            contentPadding = innerPadding,
            startDestination = BlokrDestination.Home.route
        )
    }
    
    // Step-by-step permission dialog (new approach)
    showStepByStepDialog?.let { instructions ->
        StepByStepPermissionDialog(
            instructions = instructions,
            onOpenSettings = {
                permissionViewModel.requestPermissionFromDialog(context as ComponentActivity, instructions.type)
            },
            onDismiss = {
                permissionViewModel.dismissStepByStepDialog()
            }
        )
    }
    
    // Legacy permission explanation dialog (fallback)
    showPermissionDialog?.let { request ->
        PermissionExplanationDialog(
            permissionRequest = request,
            missingPermissions = permissionViewModel.getMissingPermissionsInfo(),
            onRequestPermission = { permissionType ->
                permissionViewModel.requestPermission(context as ComponentActivity, permissionType)
                permissionViewModel.dismissPermissionDialog()
            },
            onDismiss = {
                permissionViewModel.dismissPermissionDialog()
            }
        )
    }
}

@Composable
private fun BlokrBottomNavigation(
    onNavigationSelected: (BlokrDestination) -> Unit,
    currentDestination: androidx.navigation.NavDestination?
) {
    NavigationBar {
        // Home
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text(stringResource(R.string.title_home)) },
            selected = currentDestination?.hierarchy?.any { it.route == BlokrDestination.Home.route } == true,
            onClick = { onNavigationSelected(BlokrDestination.Home) }
        )
        
        // Dashboard  
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, contentDescription = null) },
            label = { Text(stringResource(R.string.title_dashboard)) },
            selected = currentDestination?.hierarchy?.any { it.route == BlokrDestination.Dashboard.route } == true,
            onClick = { onNavigationSelected(BlokrDestination.Dashboard) }
        )
        
        // Notifications
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Notifications, contentDescription = null) },
            label = { Text(stringResource(R.string.title_notifications)) },
            selected = currentDestination?.hierarchy?.any { it.route == BlokrDestination.Notifications.route } == true,
            onClick = { onNavigationSelected(BlokrDestination.Notifications) }
        )
    }
}