package com.example.data

import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val financeDao: FinanceDao) {
    val allAccounts: Flow<List<Account>> = financeDao.getAllAccounts()
    val allCategories: Flow<List<Category>> = financeDao.getAllCategories()
    val allTransactions: Flow<List<Transaction>> = financeDao.getAllTransactions()
    val allBudgets: Flow<List<Budget>> = financeDao.getAllBudgets()
    val settings: Flow<Settings?> = financeDao.getSettings()

    suspend fun insertAccount(account: Account) = financeDao.insertAccount(account)
    suspend fun updateAccount(account: Account) = financeDao.updateAccount(account)
    suspend fun deleteAccountById(id: String) = financeDao.deleteAccountById(id)

    suspend fun insertCategory(category: Category) = financeDao.insertCategory(category)
    suspend fun updateCategory(category: Category) = financeDao.updateCategory(category)
    suspend fun deleteCategoryById(id: String) = financeDao.deleteCategoryById(id)

    suspend fun insertTransaction(transaction: Transaction) = financeDao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: Transaction) = financeDao.updateTransaction(transaction)
    suspend fun deleteTransactionById(id: String) = financeDao.deleteTransactionById(id)

    suspend fun insertBudget(budget: Budget) = financeDao.insertBudget(budget)
    suspend fun insertSettings(settings: Settings) = financeDao.insertSettings(settings)
}
