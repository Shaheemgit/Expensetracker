package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Account
import com.example.data.Budget
import com.example.data.Category
import com.example.data.Transaction
import com.example.data.FinanceViewModel
import com.example.ui.components.BarChartData
import com.example.ui.components.ComparisonBarChart
import com.example.ui.components.DonutChart
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: FinanceViewModel,
    accounts: List<Account>,
    categories: List<Category>,
    transactions: List<Transaction>,
    budgets: List<Budget>,
    currencySymbol: String,
    onNavigateToTab: (Int) -> Unit,
    onAddTransactionClick: () -> Unit,
    onEditTransactionClick: (Transaction) -> Unit
) {
    val activeMonth = viewModel.currentMonthKey()
    val balance = viewModel.totalBalance(accounts, transactions)
    val (income, expense, savings) = viewModel.monthTotals(transactions, activeMonth)
    val budget = viewModel.budgetFor(budgets, activeMonth)
    val recent = transactions.take(5)

    // Calculate spending by category
    val categorySpendingMap = viewModel.spendingByCategory(transactions, activeMonth)
    val pieData = categorySpendingMap.mapKeys { entry ->
        categories.find { it.id == entry.key }?.name ?: "Other"
    }

    // Bar chart data for the last 6 months
    val barData = viewModel.lastNMonths(6).map { monthKey ->
        val totals = viewModel.monthTotals(transactions, monthKey)
        BarChartData(
            label = viewModel.monthLabel(monthKey),
            income = totals.income,
            expense = totals.expense
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Balance Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Total Balance",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format(Locale.US, "%s %,.2f", currencySymbol, balance),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${accounts.size} active accounts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }

        // Quick Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Income
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD1FAE5)), // Soft green
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Income", fontSize = 11.sp, color = Color(0xFF065F46), fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        String.format(Locale.US, "%s %,.2f", currencySymbol, income),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857)
                    )
                }
            }

            // Expenses
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)), // Soft red
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Expenses", fontSize = 11.sp, color = Color(0xFF991B1B), fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        String.format(Locale.US, "%s %,.2f", currencySymbol, expense),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626)
                    )
                }
            }
        }

        // Savings Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (savings >= 0) Color(0xFFECFDF5) else Color(0xFFFFF5F5)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "This Month's Savings",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (savings >= 0) Color(0xFF065F46) else Color(0xFF991B1B)
                )
                Text(
                    text = String.format(Locale.US, "%s %,.2f", currencySymbol, savings),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (savings >= 0) Color(0xFF047857) else Color(0xFFDC2626)
                )
            }
        }

        // Budget Card
        if (budget > 0) {
            val ratio = (expense / budget).toFloat()
            val animatedProgress by animateFloatAsState(targetValue = ratio.coerceIn(0f, 1f), label = "progress")
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToTab(2) }, // Navigate to Budget Tab
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Monthly Budget",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.US, "%s %,.2f / %,.2f", currencySymbol, expense, budget),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (expense > budget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    if (expense > budget) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Warning: Budget exceeded!",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Recent Transactions Section
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onNavigateToTab(1) }) { // Navigate to Transactions
                    Text("See all", fontSize = 12.sp)
                }
            }
            
            if (recent.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.ReceiptLong,
                            contentDescription = "No transactions",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No transactions yet",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Record your first transaction to get started.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onAddTransactionClick) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Transaction")
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        recent.forEach { tx ->
                            val category = categories.find { it.id == tx.categoryId }
                            val account = accounts.find { it.id == tx.accountId }
                            TransactionRow(
                                tx = tx,
                                category = category,
                                accountName = account?.name ?: "Unknown",
                                currencySymbol = currencySymbol,
                                onClick = { onEditTransactionClick(tx) }
                            )
                        }
                    }
                }
            }
        }

        // Charts Section
        if (pieData.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Spending by Category",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    DonutChart(
                        data = pieData,
                        currencySymbol = currencySymbol,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Trends Bar Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Income vs Expense",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                ComparisonBarChart(
                    data = barData,
                    currencySymbol = currencySymbol,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
        }
    }
}

@Composable
fun TransactionRow(
    tx: Transaction,
    category: Category?,
    accountName: String,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val isIncome = tx.type == "income"
    val isExpense = tx.type == "expense"
    
    val amtColor = when {
        isIncome -> Color(0xFF059669) // Green
        isExpense -> Color(0xFFDC2626) // Red
        else -> MaterialTheme.colorScheme.onSurfaceVariant // Gray for transfers
    }
    
    val prefix = when {
        isIncome -> "+"
        isExpense -> "-"
        else -> ""
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = when {
                        isIncome -> Color(0xFFD1FAE5)
                        isExpense -> Color(0xFFFEE2E2)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = getCategoryIcon(category?.name ?: tx.type),
                contentDescription = null,
                tint = when {
                    isIncome -> Color(0xFF047857)
                    isExpense -> Color(0xFFB91C1C)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category?.name ?: if (tx.type == "transfer") "Transfer" else "Uncategorized",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (tx.notes.isNullOrEmpty()) accountName else "${tx.notes} • $accountName",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Amount
        Text(
            text = String.format(Locale.US, "%s%s %,.2f", prefix, currencySymbol, tx.amount),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = amtColor
        )
    }
}

// Maps category name to a proper vector icon
fun getCategoryIcon(name: String): ImageVector {
    return when (name.lowercase(Locale.US)) {
        "food" -> Icons.Default.Restaurant
        "fuel" -> Icons.Default.LocalGasStation
        "shopping" -> Icons.Default.ShoppingCart
        "medical" -> Icons.Default.MedicalServices
        "education" -> Icons.Default.School
        "travel" -> Icons.Default.Flight
        "rent" -> Icons.Default.Home
        "bills" -> Icons.Default.Receipt
        "entertainment" -> Icons.Default.Movie
        "salary" -> Icons.Default.Payments
        "business" -> Icons.Default.BusinessCenter
        "gift" -> Icons.Default.CardGiftcard
        "interest" -> Icons.Default.TrendingUp
        "transfer" -> Icons.Default.SwapHoriz
        else -> Icons.Default.Category
    }
}
