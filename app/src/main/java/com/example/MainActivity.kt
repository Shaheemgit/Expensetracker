package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FinanceViewModel
import com.example.data.Transaction
import com.example.ui.components.TransactionDialog
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FinanceViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            
            val darkTheme = when (settings.theme) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            MyApplicationTheme(darkTheme = darkTheme) {
                val accounts by viewModel.accounts.collectAsStateWithLifecycle()
                val categories by viewModel.categories.collectAsStateWithLifecycle()
                val transactions by viewModel.transactions.collectAsStateWithLifecycle()
                val budgets by viewModel.budgets.collectAsStateWithLifecycle()

                var currentTab by remember { mutableStateOf(0) }
                
                var showTransactionDialog by remember { mutableStateOf(false) }
                var editingTransaction by remember { mutableStateOf<Transaction?>(null) }
                var showDeleteConfirmDialog by remember { mutableStateOf<Transaction?>(null) }

                val currencySymbol = when (settings.currency) {
                    "USD" -> "$"
                    "EUR" -> "€"
                    "GBP" -> "£"
                    else -> "₹"
                }

                // Delete Confirm Dialog
                showDeleteConfirmDialog?.let { transactionToDelete ->
                    AlertDialog(
                        onDismissRequest = { showDeleteConfirmDialog = null },
                        title = { Text("Delete Transaction") },
                        text = { Text("Are you sure you want to delete this transaction?") },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.removeTransaction(transactionToDelete.id)
                                    showDeleteConfirmDialog = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Delete")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteConfirmDialog = null }) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                // Transaction Dialog (Add / Edit)
                if (showTransactionDialog || editingTransaction != null) {
                    TransactionDialog(
                        onDismiss = {
                            showTransactionDialog = false
                            editingTransaction = null
                        },
                        onSave = { date, type, amount, categoryId, accountId, toAccountId, notes ->
                            if (editingTransaction != null) {
                                viewModel.updateTransaction(
                                    editingTransaction!!.id,
                                    date,
                                    type,
                                    amount,
                                    categoryId,
                                    accountId,
                                    toAccountId,
                                    notes,
                                    editingTransaction!!.createdAt
                                )
                            } else {
                                viewModel.addTransaction(
                                    date,
                                    type,
                                    amount,
                                    categoryId,
                                    accountId,
                                    toAccountId,
                                    notes
                                )
                            }
                            showTransactionDialog = false
                            editingTransaction = null
                        },
                        accounts = accounts,
                        categories = categories,
                        editingTransaction = editingTransaction
                    )
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = when (currentTab) {
                                        0 -> "Shaheem Finance"
                                        1 -> "Transactions"
                                        2 -> "Budgets"
                                        3 -> "Reports"
                                        else -> "Settings"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                titleContentColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                label = { Text("Overview") },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Overview") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                label = { Text("Transactions") },
                                icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Transactions") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 2,
                                onClick = { currentTab = 2 },
                                label = { Text("Budget") },
                                icon = { Icon(Icons.Default.Savings, contentDescription = "Budget") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 3,
                                onClick = { currentTab = 3 },
                                label = { Text("Reports") },
                                icon = { Icon(Icons.Default.PieChart, contentDescription = "Reports") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 4,
                                onClick = { currentTab = 4 },
                                label = { Text("Settings") },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") }
                            )
                        }
                    },
                    floatingActionButton = {
                        if (currentTab == 0 || currentTab == 1) {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    editingTransaction = null
                                    showTransactionDialog = true
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = MaterialTheme.shapes.large
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Transaction")
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            0 -> DashboardScreen(
                                viewModel = viewModel,
                                accounts = accounts,
                                categories = categories,
                                transactions = transactions,
                                budgets = budgets,
                                currencySymbol = currencySymbol,
                                onNavigateToTab = { currentTab = it },
                                onAddTransactionClick = {
                                    editingTransaction = null
                                    showTransactionDialog = true
                                },
                                onEditTransactionClick = { editingTransaction = it }
                            )
                            1 -> TransactionsScreen(
                                viewModel = viewModel,
                                accounts = accounts,
                                categories = categories,
                                transactions = transactions,
                                currencySymbol = currencySymbol,
                                onEditTransactionClick = { editingTransaction = it },
                                onDeleteTransactionClick = { showDeleteConfirmDialog = it }
                            )
                            2 -> BudgetScreen(
                                viewModel = viewModel,
                                budgets = budgets,
                                transactions = transactions,
                                currencySymbol = currencySymbol
                            )
                            3 -> ReportsScreen(
                                viewModel = viewModel,
                                accounts = accounts,
                                categories = categories,
                                transactions = transactions,
                                currencySymbol = currencySymbol
                            )
                            4 -> SettingsScreen(
                                viewModel = viewModel,
                                accounts = accounts,
                                categories = categories,
                                settings = settings,
                                currencySymbol = currencySymbol
                            )
                        }
                    }
                }
            }
        }
    }
}
