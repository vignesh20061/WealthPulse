package com.wealthpulse.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wealthpulse.finance.ui.budget.BudgetScreen
import com.wealthpulse.finance.ui.dashboard.DashboardScreen
import com.wealthpulse.finance.ui.goals.SavingsGoalsScreen
import com.wealthpulse.finance.ui.theme.DarkBackground
import com.wealthpulse.finance.ui.theme.EmeraldPrimary
import com.wealthpulse.finance.ui.theme.SurfaceDark
import com.wealthpulse.finance.ui.theme.TextSecondary
import com.wealthpulse.finance.ui.theme.WealthPulseTheme
import com.wealthpulse.finance.ui.transactions.AddTransactionDialog
import com.wealthpulse.finance.ui.transactions.TransactionsScreen
import com.wealthpulse.finance.ui.viewmodel.FinanceViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Transactions : Screen("transactions", "Transactions", Icons.Default.ReceiptLong)
    object Budget : Screen("budget", "Budget", Icons.Default.PieChart)
    object Goals : Screen("goals", "Goals", Icons.Default.Savings)
}

class MainActivity : ComponentActivity() {

    private val financeViewModel: FinanceViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return FinanceViewModel(application) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WealthPulseTheme {
                MainAppContent(viewModel = financeViewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: FinanceViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route

    var showAddExpenseModal by remember { mutableStateOf(false) }

    val bottomNavItems = listOf(
        Screen.Dashboard,
        Screen.Transactions,
        Screen.Budget,
        Screen.Goals
    )

    if (showAddExpenseModal) {
        AddTransactionDialog(
            onDismiss = { showAddExpenseModal = false },
            onConfirm = { title, amount, type, category, accountName, note ->
                viewModel.addTransaction(title, amount, type, category, accountName, note)
                showAddExpenseModal = false
            }
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark
            ) {
                bottomNavItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Dashboard.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldPrimary,
                            selectedTextColor = EmeraldPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = DarkBackground
                        )
                    )
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToTransactions = { navController.navigate(Screen.Transactions.route) },
                    onNavigateToBudget = { navController.navigate(Screen.Budget.route) },
                    onNavigateToGoals = { navController.navigate(Screen.Goals.route) },
                    onAddTransactionClick = { showAddExpenseModal = true }
                )
            }
            composable(Screen.Transactions.route) {
                TransactionsScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.Budget.route) {
                BudgetScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.Goals.route) {
                SavingsGoalsScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
