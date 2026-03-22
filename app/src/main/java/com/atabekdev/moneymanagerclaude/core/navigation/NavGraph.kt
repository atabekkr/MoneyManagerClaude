package com.atabekdev.moneymanagerclaude.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.atabekdev.moneymanagerclaude.ui.currency.CurrencyScreen
import com.atabekdev.moneymanagerclaude.ui.home.HomeScreen
import com.atabekdev.moneymanagerclaude.ui.totaldetails.TotalDetailsScreen
import com.atabekdev.moneymanagerclaude.ui.transaction.AddTransactionScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onAddTransaction = { type ->
                    navController.navigate(Routes.addTransaction(type))
                },
                onTotalClick = { type ->
                    navController.navigate(Routes.totalDetails(type))
                },
                onCurrencyClick = {
                    navController.navigate(Routes.CURRENCY)
                }
            )
        }

        composable(
            route = Routes.ADD_TRANSACTION,
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) {
            AddTransactionScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CURRENCY) {
            CurrencyScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.TOTAL_DETAILS,
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) {
            TotalDetailsScreen(onBack = { navController.popBackStack() })
        }
    }
}