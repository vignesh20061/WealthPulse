package com.wealthpulse.finance.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wealthpulse.finance.data.local.AppDatabase
import com.wealthpulse.finance.data.local.entity.*
import com.wealthpulse.finance.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CategoryBudgetVsActual(
    val categoryName: String,
    val monthlyBudget: Double,
    val actualSpend: Double,
    val colorHex: String
)

data class DashboardUiState(
    val netWorth: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netCashFlow: Double = 0.0,
    val savingsRatePercentage: Double = 0.0,
    val categorySpendMap: Map<String, Double> = emptyMap(),
    val budgetVsActualList: List<CategoryBudgetVsActual> = emptyList(),
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val topGoals: List<SavingsGoalEntity> = emptyList(),
    val accounts: List<AccountEntity> = emptyList()
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FinanceRepository

    val transactions: StateFlow<List<TransactionEntity>>
    val budgets: StateFlow<List<CategoryBudgetEntity>>
    val goals: StateFlow<List<SavingsGoalEntity>>
    val accounts: StateFlow<List<AccountEntity>>

    val dashboardUiState: StateFlow<DashboardUiState>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = FinanceRepository(db)

        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }

        transactions = repository.allTransactions.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        budgets = repository.allBudgets.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        goals = repository.allGoals.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        accounts = repository.allAccounts.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        dashboardUiState = combine(transactions, budgets, goals, accounts) { txList, budgetList, goalList, accList ->
            val totalIncome = txList.filter { it.type == "INCOME" }.sumOf { it.amount }
            val totalExpense = txList.filter { it.type == "EXPENSE" }.sumOf { it.amount }
            val netCashFlow = totalIncome - totalExpense
            val savingsRate = if (totalIncome > 0) (netCashFlow / totalIncome * 100.0).coerceAtLeast(0.0) else 0.0

            val netWorth = accList.sumOf { it.balance }

            val catSpendMap = txList.filter { it.type == "EXPENSE" }
                .groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }

            val budgetVsActual = budgetList.map { b ->
                val actual = catSpendMap[b.categoryName] ?: 0.0
                CategoryBudgetVsActual(
                    categoryName = b.categoryName,
                    monthlyBudget = b.monthlyBudget,
                    actualSpend = actual,
                    colorHex = b.colorHex
                )
            }

            DashboardUiState(
                netWorth = netWorth,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                netCashFlow = netCashFlow,
                savingsRatePercentage = savingsRate,
                categorySpendMap = catSpendMap,
                budgetVsActualList = budgetVsActual,
                recentTransactions = txList.take(6),
                topGoals = goalList,
                accounts = accList
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: String,
        category: String,
        accountName: String,
        note: String?
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                title = title,
                amount = amount,
                type = type,
                category = category,
                date = System.currentTimeMillis(),
                accountName = accountName,
                note = note
            )
            repository.addTransaction(entity)
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteTransactionById(id)
        }
    }

    fun updateCategoryBudget(categoryName: String, newBudget: Double, colorHex: String, iconName: String) {
        viewModelScope.launch {
            repository.updateCategoryBudget(
                CategoryBudgetEntity(
                    categoryName = categoryName,
                    monthlyBudget = newBudget,
                    colorHex = colorHex,
                    iconName = iconName
                )
            )
        }
    }

    fun depositToGoal(goal: SavingsGoalEntity, amount: Double) {
        viewModelScope.launch {
            val updated = goal.copy(currentAmount = (goal.currentAmount + amount).coerceAtMost(goal.targetAmount))
            repository.updateSavingsGoal(updated)
        }
    }

    fun withdrawFromGoal(goal: SavingsGoalEntity, amount: Double) {
        viewModelScope.launch {
            val updated = goal.copy(currentAmount = (goal.currentAmount - amount).coerceAtLeast(0.0))
            repository.updateSavingsGoal(updated)
        }
    }

    fun addSavingsGoal(title: String, targetAmount: Double, targetDate: String, colorHex: String) {
        viewModelScope.launch {
            val entity = SavingsGoalEntity(
                title = title,
                targetAmount = targetAmount,
                currentAmount = 0.0,
                targetDate = targetDate,
                colorHex = colorHex
            )
            repository.addSavingsGoal(entity)
        }
    }
}
