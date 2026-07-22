package com.wealthpulse.finance.data.mock

import com.wealthpulse.finance.data.local.entity.*

object MockDataGenerator {

    fun getInitialCategories(): List<CategoryBudgetEntity> {
        return listOf(
            CategoryBudgetEntity("Housing", 1800.0, "#4F46E5", "Home"),
            CategoryBudgetEntity("Food & Dining", 650.0, "#10B981", "Fastfood"),
            CategoryBudgetEntity("Shopping", 400.0, "#F59E0B", "ShoppingBag"),
            CategoryBudgetEntity("Entertainment", 250.0, "#EC4899", "Movie"),
            CategoryBudgetEntity("Transportation", 350.0, "#3B82F6", "DirectionsCar"),
            CategoryBudgetEntity("Utilities & Bills", 250.0, "#8B5CF6", "Receipt"),
            CategoryBudgetEntity("Investments", 1200.0, "#06B6D4", "TrendingUp"),
            CategoryBudgetEntity("Health & Fitness", 200.0, "#EF4444", "FitnessCenter")
        )
    }

    fun getInitialAccounts(): List<AccountEntity> {
        return listOf(
            AccountEntity(1, "Main Checking", "CHECKING", 8450.50, "4892"),
            AccountEntity(2, "High-Yield Savings", "SAVINGS", 24800.00, "9102"),
            AccountEntity(3, "Premium Rewards Card", "CREDIT", -640.25, "1154"),
            AccountEntity(4, "Investment Index Fund", "INVESTMENT", 32520.00, "7721")
        )
    }

    fun getInitialSavingsGoals(): List<SavingsGoalEntity> {
        return listOf(
            SavingsGoalEntity(
                id = 1,
                title = "Emergency Reserve Fund",
                targetAmount = 15000.0,
                currentAmount = 11800.0,
                targetDate = "Dec 2026",
                colorHex = "#10B981",
                categoryIcon = "ShieldCheck"
            ),
            SavingsGoalEntity(
                id = 2,
                title = "House Down Payment",
                targetAmount = 50000.0,
                currentAmount = 24500.0,
                targetDate = "Aug 2027",
                colorHex = "#6366F1",
                categoryIcon = "Home"
            ),
            SavingsGoalEntity(
                id = 3,
                title = "Japan Summer Trip",
                targetAmount = 4500.0,
                currentAmount = 3400.0,
                targetDate = "May 2027",
                colorHex = "#EC4899",
                categoryIcon = "Flight"
            ),
            SavingsGoalEntity(
                id = 4,
                title = "Next-Gen Workstation",
                targetAmount = 3000.0,
                currentAmount = 2100.0,
                targetDate = "Nov 2026",
                colorHex = "#F59E0B",
                categoryIcon = "Computer"
            )
        )
    }

    fun getInitialTransactions(): List<TransactionEntity> {
        val now = System.currentTimeMillis()
        val dayMillis = 86400000L

        return listOf(
            TransactionEntity(
                title = "Tech Corp Monthly Salary",
                amount = 5400.00,
                type = "INCOME",
                category = "Investments",
                date = now - dayMillis * 1,
                accountName = "Main Checking",
                note = "Bi-weekly paycheck deposit"
            ),
            TransactionEntity(
                title = "Luxury Apartment Rent",
                amount = 1650.00,
                type = "EXPENSE",
                category = "Housing",
                date = now - dayMillis * 2,
                accountName = "Main Checking",
                note = "Monthly lease payment"
            ),
            TransactionEntity(
                title = "Whole Foods Organic Market",
                amount = 184.50,
                type = "EXPENSE",
                category = "Food & Dining",
                date = now - dayMillis * 3,
                accountName = "Premium Rewards Card",
                note = "Weekly groceries"
            ),
            TransactionEntity(
                title = "Vanguard S&P 500 Index Fund",
                amount = 1000.00,
                type = "EXPENSE",
                category = "Investments",
                date = now - dayMillis * 4,
                accountName = "Investment Index Fund",
                note = "Automated monthly investment"
            ),
            TransactionEntity(
                title = "Side Contract Design Fee",
                amount = 850.00,
                type = "INCOME",
                category = "Investments",
                date = now - dayMillis * 5,
                accountName = "Main Checking",
                note = "UI Design freelance project"
            ),
            TransactionEntity(
                title = "Shell Gas & Electric Charge",
                amount = 62.30,
                type = "EXPENSE",
                category = "Transportation",
                date = now - dayMillis * 6,
                accountName = "Premium Rewards Card",
                note = "Fuel refill"
            ),
            TransactionEntity(
                title = "Netflix & Spotify Premium",
                amount = 32.99,
                type = "EXPENSE",
                category = "Entertainment",
                date = now - dayMillis * 7,
                accountName = "Premium Rewards Card",
                note = "Monthly subscriptions"
            ),
            TransactionEntity(
                title = "City Power & Water Utility",
                amount = 145.20,
                type = "EXPENSE",
                category = "Utilities & Bills",
                date = now - dayMillis * 8,
                accountName = "Main Checking",
                note = "Electric & utility bill"
            ),
            TransactionEntity(
                title = "Downtown Bistro Dinner",
                amount = 95.40,
                type = "EXPENSE",
                category = "Food & Dining",
                date = now - dayMillis * 9,
                accountName = "Premium Rewards Card",
                note = "Weekend dinner out"
            ),
            TransactionEntity(
                title = "Apple Store Online Purchase",
                amount = 219.00,
                type = "EXPENSE",
                category = "Shopping",
                date = now - dayMillis * 10,
                accountName = "Premium Rewards Card",
                note = "AirPods Pro replacement"
            ),
            TransactionEntity(
                title = "Equinox Gym Monthly Pass",
                amount = 120.00,
                type = "EXPENSE",
                category = "Health & Fitness",
                date = now - dayMillis * 12,
                accountName = "Main Checking",
                note = "Fitness membership"
            ),
            TransactionEntity(
                title = "High-Yield Interest Payout",
                amount = 84.20,
                type = "INCOME",
                category = "Investments",
                date = now - dayMillis * 14,
                accountName = "High-Yield Savings",
                note = "Monthly APY dividend"
            )
        )
    }
}
