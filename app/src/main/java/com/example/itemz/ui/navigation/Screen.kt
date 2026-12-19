package com.example.itemz.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Analytics : Screen("analytics")
    object SmartPaste : Screen("smart_paste")
    object AddItem : Screen("add_item")
}
