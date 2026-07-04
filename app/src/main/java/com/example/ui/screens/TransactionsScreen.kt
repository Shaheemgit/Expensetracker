package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Account
import com.example.data.Category
import com.example.data.Transaction
import com.example.data.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    viewModel: FinanceViewModel,
    accounts: List<Account>,
    categories: List<Category>,
    transactions: List<Transaction>,
    currencySymbol: String,
    onEditTransactionClick: (Transaction) -> Unit,
    onDeleteTransactionClick: (Transaction) -> Unit
) {
    var selectedTypeFilter by remember { mutableStateOf("all") }
    var selectedAccountFilter by remember { mutableStateOf("all") }

    // Filtered transaction list
    val filteredTransactions = transactions.filter { tx ->
        val matchesType = selectedTypeFilter == "all" || tx.type == selectedTypeFilter
        val matchesAccount = selectedAccountFilter == "all" || tx.accountId == selectedAccountFilter || tx.toAccountId == selectedAccountFilter
        matchesType && matchesAccount
    }

    // Group transactions by Date
    val groupedTransactions = filteredTransactions.groupBy { it.date }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Filters section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Type Filter Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("all" to "All", "expense" to "Expense", "income" to "Income", "transfer" to "Transfer").forEach { (key, label) ->
                                FilterChip(
                                    selected = selectedTypeFilter == key,
                                    onClick = { selectedTypeFilter = key },
                                    label = { Text(label, fontSize = 11.sp) },
                                    modifier = Modifier.padding(0.dp)
                                )
                            }
                        }
                    }
                }

                // Account Filter Row (if there are accounts)
                if (accounts.size > 1) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter icon",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text("Wallet:", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedAccountFilter == "all",
                                onClick = { selectedAccountFilter = "all" },
                                label = { Text("All", fontSize = 11.sp) }
                            )
                            accounts.forEach { account ->
                                FilterChip(
                                    selected = selectedAccountFilter == account.id,
                                    onClick = { selectedAccountFilter = account.id },
                                    label = { Text(account.name, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No matching transactions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Try adjusting your filters.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                groupedTransactions.forEach { (dateStr, txsForDay) ->
                    // Sticky/custom header for date
                    item {
                        DateHeader(
                            dateStr = dateStr,
                            txList = txsForDay,
                            currencySymbol = currencySymbol
                        )
                    }

                    // Transactions list under the date header
                    items(txsForDay) { tx ->
                        val category = categories.find { it.id == tx.categoryId }
                        val account = accounts.find { it.id == tx.accountId }
                        val toAccount = accounts.find { it.id == tx.toAccountId }
                        
                        val accountDisplayText = if (tx.type == "transfer" && toAccount != null) {
                            "${account?.name} ➔ ${toAccount.name}"
                        } else {
                            account?.name ?: "Unknown"
                        }

                        SwipeableTransactionRow(
                            tx = tx,
                            category = category,
                            accountDisplayText = accountDisplayText,
                            currencySymbol = currencySymbol,
                            onEdit = { onEditTransactionClick(tx) },
                            onDelete = { onDeleteTransactionClick(tx) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DateHeader(
    dateStr: String,
    txList: List<Transaction>,
    currencySymbol: String
) {
    // Format date string to standard display, e.g., "Oct 24, 2026"
    val displayDate = try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val formatter = SimpleDateFormat("EEEE, d MMM yyyy", Locale.US)
        parser.parse(dateStr)?.let { formatter.format(it) } ?: dateStr
    } catch (e: Exception) {
        dateStr
    }

    // Calculate sum of Income vs Expenses for this specific day
    val dayIncome = txList.filter { it.type == "income" }.sumOf { it.amount }
    val dayExpense = txList.filter { it.type == "expense" }.sumOf { it.amount }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = displayDate,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        // Sum tags
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (dayIncome > 0) {
                Text(
                    text = String.format(Locale.US, "+%s%,.2f", currencySymbol, dayIncome),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF047857)
                )
            }
            if (dayExpense > 0) {
                Text(
                    text = String.format(Locale.US, "-%s%,.2f", currencySymbol, dayExpense),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB91C1C)
                )
            }
        }
    }
}

@Composable
fun SwipeableTransactionRow(
    tx: Transaction,
    category: Category?,
    accountDisplayText: String,
    currencySymbol: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isIncome = tx.type == "income"
    val isExpense = tx.type == "expense"

    val amtColor = when {
        isIncome -> Color(0xFF059669)
        isExpense -> Color(0xFFDC2626)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val prefix = when {
        isIncome -> "+"
        isExpense -> "-"
        else -> ""
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Category Icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = when {
                        isIncome -> Color(0xFFD1FAE5)
                        isExpense -> Color(0xFFFEE2E2)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(10.dp)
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
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Text Info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category?.name ?: if (tx.type == "transfer") "Transfer" else "Uncategorized",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (tx.notes.isNullOrEmpty()) accountDisplayText else "${tx.notes} • $accountDisplayText",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Amount Display
        Text(
            text = String.format(Locale.US, "%s%s%,.2f", prefix, currencySymbol, tx.amount),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = amtColor
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Actions
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit Transaction",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete Transaction",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
