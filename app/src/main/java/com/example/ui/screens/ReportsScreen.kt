package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PieChart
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
import com.example.ui.components.BarChartData
import com.example.ui.components.ComparisonBarChart
import com.example.ui.components.DonutChart
import java.util.Locale

@Composable
fun ReportsScreen(
    viewModel: FinanceViewModel,
    accounts: List<Account>,
    categories: List<Category>,
    transactions: List<Transaction>,
    currencySymbol: String
) {
    val months = remember { viewModel.lastNMonths(12) }
    var selectedMonthIndex by remember { mutableStateOf(months.size - 1) } // Default to current month
    val selectedMonth = months[selectedMonthIndex]

    val totals = viewModel.monthTotals(transactions, selectedMonth)
    val expense = totals.expense
    val income = totals.income

    // Category breakdown
    val categorySpendingMap = viewModel.spendingByCategory(transactions, selectedMonth)
    val pieData = categorySpendingMap.mapKeys { entry ->
        categories.find { it.id == entry.key }?.name ?: "Other"
    }

    // Trend bar data
    val trendMonths = remember { viewModel.lastNMonths(6) }
    val barData = trendMonths.map { monthKey ->
        val monthTotals = viewModel.monthTotals(transactions, monthKey)
        BarChartData(
            label = viewModel.monthLabel(monthKey),
            income = monthTotals.income,
            expense = monthTotals.expense
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Month Selector Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (selectedMonthIndex > 0) selectedMonthIndex-- },
                    enabled = selectedMonthIndex > 0
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                }

                Text(
                    text = viewModel.monthLabel(selectedMonth),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = { if (selectedMonthIndex < months.size - 1) selectedMonthIndex++ },
                    enabled = selectedMonthIndex < months.size - 1
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                }
            }
        }

        // Overview Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Financial Summary",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Income", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = String.format(Locale.US, "%s %,.2f", currencySymbol, income),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF047857)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Expenses", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = String.format(Locale.US, "%s %,.2f", currencySymbol, expense),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDC2626)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Net Savings", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = String.format(Locale.US, "%s %,.2f", currencySymbol, totals.savings),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (totals.savings >= 0) Color(0xFF047857) else Color(0xFFDC2626)
                    )
                }
            }
        }

        // Category Breakdown Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Category Expenses Distribution",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (pieData.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No expenses recorded this month.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    DonutChart(
                        data = pieData,
                        currencySymbol = currencySymbol,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Comparison Trend Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "6-Month Cash Flow Trends",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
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
