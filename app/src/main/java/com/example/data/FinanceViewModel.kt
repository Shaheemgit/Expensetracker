package com.example.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = FinanceRepository(db.financeDao())

    val accounts: StateFlow<List<Account>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<Budget>> = repository.allBudgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<Settings> = repository.settings
        .map { it ?: Settings() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Settings())

    // Date/Month helpers
    fun currentMonthKey(): String {
        return SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    }

    fun monthKey(dateStr: String): String {
        return try {
            if (dateStr.length >= 7) {
                dateStr.substring(0, 7) // "yyyy-MM"
            } else {
                currentMonthKey()
            }
        } catch (e: Exception) {
            currentMonthKey()
        }
    }

    fun monthLabel(month: String): String {
        return try {
            val parts = month.split("-")
            val year = parts[0].substring(2) // last 2 digits
            val monthIndex = parts[1].toInt() - 1
            val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            "${monthNames[monthIndex]} '$year"
        } catch (e: Exception) {
            month
        }
    }

    fun lastNMonths(n: Int): List<String> {
        val out = mutableListOf<String>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, -(n - 1))
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        for (i in 0 until n) {
            out.add(sdf.format(cal.time))
            cal.add(Calendar.MONTH, 1)
        }
        return out
    }

    // Calculations
    fun accountBalance(account: Account, txList: List<Transaction>): Double {
        var bal = account.openingBalance
        for (t in txList) {
            if (t.type == "income" && t.accountId == account.id) {
                bal += t.amount
            } else if (t.type == "expense" && t.accountId == account.id) {
                bal -= t.amount
            } else if (t.type == "transfer") {
                if (t.accountId == account.id) {
                    bal -= t.amount
                }
                if (t.toAccountId == account.id) {
                    bal += t.amount
                }
            }
        }
        return bal
    }

    fun totalBalance(accList: List<Account>, txList: List<Transaction>): Double {
        return accList.sumOf { accountBalance(it, txList) }
    }

    data class MonthTotals(val income: Double, val expense: Double, val savings: Double)

    fun monthTotals(txList: List<Transaction>, month: String): MonthTotals {
        var income = 0.0
        var expense = 0.0
        for (t in txList) {
            if (monthKey(t.date) != month) continue
            if (t.type == "income") {
                income += t.amount
            } else if (t.type == "expense") {
                expense += t.amount
            }
        }
        return MonthTotals(income, expense, income - expense)
    }

    fun budgetFor(budgetList: List<Budget>, month: String): Double {
        return budgetList.find { it.month == month }?.amount ?: 0.0
    }

    fun spendingByCategory(txList: List<Transaction>, month: String): Map<String, Double> {
        val map = mutableMapOf<String, Double>()
        for (t in txList) {
            if (t.type != "expense" || monthKey(t.date) != month) continue
            val catId = t.categoryId ?: "uncat"
            map[catId] = (map[catId] ?: 0.0) + t.amount
        }
        return map
    }

    // Database operations
    fun addAccount(name: String, openingBalance: Double) {
        viewModelScope.launch {
            val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
            repository.insertAccount(Account(name = name, openingBalance = openingBalance, createdAt = now))
        }
    }

    fun updateAccount(id: String, name: String, openingBalance: Double, createdAt: String) {
        viewModelScope.launch {
            repository.updateAccount(Account(id = id, name = name, openingBalance = openingBalance, createdAt = createdAt))
        }
    }

    fun removeAccount(id: String) {
        viewModelScope.launch {
            repository.deleteAccountById(id)
        }
    }

    fun addCategory(name: String, kind: String) {
        viewModelScope.launch {
            repository.insertCategory(Category(name = name, kind = kind))
        }
    }

    fun updateCategory(id: String, name: String, kind: String) {
        viewModelScope.launch {
            repository.updateCategory(Category(id = id, name = name, kind = kind))
        }
    }

    fun removeCategory(id: String) {
        viewModelScope.launch {
            repository.deleteCategoryById(id)
        }
    }

    fun addTransaction(
        date: String,
        type: String,
        amount: Double,
        categoryId: String?,
        accountId: String,
        toAccountId: String?,
        notes: String?
    ) {
        viewModelScope.launch {
            val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
            repository.insertTransaction(
                Transaction(
                    date = date,
                    type = type,
                    amount = amount,
                    categoryId = categoryId,
                    accountId = accountId,
                    toAccountId = toAccountId,
                    notes = notes,
                    createdAt = now
                )
            )
        }
    }

    fun updateTransaction(
        id: String,
        date: String,
        type: String,
        amount: Double,
        categoryId: String?,
        accountId: String,
        toAccountId: String?,
        notes: String?,
        createdAt: String
    ) {
        viewModelScope.launch {
            repository.updateTransaction(
                Transaction(
                    id = id,
                    date = date,
                    type = type,
                    amount = amount,
                    categoryId = categoryId,
                    accountId = accountId,
                    toAccountId = toAccountId,
                    notes = notes,
                    createdAt = createdAt
                )
            )
        }
    }

    fun removeTransaction(id: String) {
        viewModelScope.launch {
            repository.deleteTransactionById(id)
        }
    }

    fun setBudget(month: String, amount: Double) {
        viewModelScope.launch {
            repository.insertBudget(Budget(month = month, amount = amount))
        }
    }

    fun setSettings(currency: String, theme: String) {
        viewModelScope.launch {
            repository.insertSettings(Settings(currency = currency, theme = theme))
        }
    }
}
