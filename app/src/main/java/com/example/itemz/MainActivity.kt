package com.example.itemz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.itemz.ui.ViewModelFactory
import com.example.itemz.ui.analytics.AnalyticsScreen
import com.example.itemz.ui.analytics.AnalyticsViewModel
import com.example.itemz.ui.dashboard.DashboardScreen
import com.example.itemz.ui.dashboard.DashboardViewModel
import com.example.itemz.ui.management.AddItemScreen
import com.example.itemz.ui.management.ManagementViewModel
import com.example.itemz.ui.management.SmartPasteScreen
import com.example.itemz.ui.navigation.Screen
import com.example.itemz.ui.theme.ItemzTheme

class MainActivity : ComponentActivity() {
    private val factory by lazy {
        ViewModelFactory((application as ItemzApplication).repository)
    }
    
    private val dashboardViewModel: DashboardViewModel by viewModels { factory }
    private val analyticsViewModel: AnalyticsViewModel by viewModels { factory }
    private val managementViewModel: ManagementViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ItemzTheme {
                ItemzApp(
                    dashboardViewModel = dashboardViewModel,
                    analyticsViewModel = analyticsViewModel,
                    managementViewModel = managementViewModel
                )
            }
        }
    }
}

@Composable
fun ItemzApp(
    dashboardViewModel: DashboardViewModel,
    analyticsViewModel: AnalyticsViewModel,
    managementViewModel: ManagementViewModel
) {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = Screen.Dashboard.route) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                managementViewModel = managementViewModel,
                onAddItemClick = { navController.navigate(Screen.AddItem.route) },
                onSmartPasteClick = { navController.navigate(Screen.SmartPaste.route) },
                onAnalyticsClick = { navController.navigate(Screen.Analytics.route) }
            )
        }
        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                viewModel = analyticsViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.SmartPaste.route) {
            SmartPasteScreen(
                viewModel = managementViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.AddItem.route) {
            AddItemScreen(
                viewModel = managementViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
