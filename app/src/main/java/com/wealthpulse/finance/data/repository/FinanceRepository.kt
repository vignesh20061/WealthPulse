package com.wealthpulse.finance.data.repository

import com.wealthpulse.finance.data.local.AppDatabase
import com.wealthpulse.finance.data.local.entity.*
import com.wealthpulse.finance.data.mock.MockDataGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class FinanceRepository(private val database: AppDatabase) {

    private val transactionDao = database.transactionDao()
    private val budgetDao = database.categoryBudgetDao()
    private val goalDao = database.savingsGoalDao()
    private val accountDao = database.accountDao()

    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allBudgets: Flow<List<CategoryBudgetEntity>> = budgetDao.getAllBudgets()
    val allGoals: Flow<List<SavingsGoalEntity>> = goalDao.getAllGoals()
    val allAccounts: Flow<List<AccountEntity>> = accountDao.getAllAccounts()

    suspend fun checkAndSeedDatabase() = withContext(Dispatchers.IO) {
        if (transactionDao.getTransactionCount() == 0) {
            transactionDao.insertAll(MockDataGenerator.getInitialTransactions())
        }
        if (budgetDao.getBudgetCount() == 0) {
            budgetDao.insertAll(MockDataGenerator.getInitialCategories())
        }
        if (goalDao.getGoalCount() == 0) {
            goalDao.insertAll(MockDataGenerator.getInitialSavingsGoals())
        }
        if (accountDao.getAccountCount() == 0) {
            accountDao.insertAll(MockDataGenerator.getInitialAccounts())
        }
    }

    suspend fun addTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Int) = withContext(Dispatchers.IO) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun updateCategoryBudget(budget: CategoryBudgetEntity) = withContext(Dispatchers.IO) {
        budgetDao.updateBudget(budget)
    }

    suspend fun addCategoryBudget(budget: CategoryBudgetEntity) = withContext(Dispatchers.IO) {
        budgetDao.insertBudget(budget)
    }

    suspend fun addSavingsGoal(goal: SavingsGoalEntity) = withContext(Dispatchers.IO) {
        goalDao.insertGoal(goal)
    }

    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) = withContext(Dispatchers.IO) {
        goalDao.updateGoal(goal)
    }

    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) = withContext(Dispatchers.IO) {
        goalDao.deleteGoal(goal)
    }
}
