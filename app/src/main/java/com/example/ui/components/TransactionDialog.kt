package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Account
import com.example.data.Category
import com.example.data.Transaction
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDialog(
    onDismiss: () -> Unit,
    onSave: (
        date: String,
        type: String,
        amount: Double,
        categoryId: String?,
        accountId: String,
        toAccountId: String?,
        notes: String?
    ) -> Unit,
    accounts: List<Account>,
    categories: List<Category>,
    editingTransaction: Transaction? = null
) {
    // State variables
    var type by remember { mutableStateOf(editingTransaction?.type ?: "expense") }
    var amountStr by remember { mutableStateOf(editingTransaction?.amount?.toString() ?: "") }
    var selectedAccountId by remember { mutableStateOf(editingTransaction?.accountId ?: accounts.firstOrNull()?.id ?: "") }
    var selectedToAccountId by remember { mutableStateOf(editingTransaction?.toAccountId ?: accounts.getOrNull(1)?.id ?: "") }
    
    // Filter categories based on transaction type
    val filteredCategories = categories.filter { it.kind == type }
    var selectedCategoryId by remember { 
        mutableStateOf(editingTransaction?.categoryId ?: filteredCategories.firstOrNull()?.id ?: "") 
    }

    // Update category selection when type changes
    LaunchedEffect(type) {
        if (editingTransaction == null || editingTransaction.type != type) {
            selectedCategoryId = filteredCategories.firstOrNull()?.id ?: ""
        }
    }

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    var dateStr by remember { mutableStateOf(editingTransaction?.date ?: sdf.format(Date())) }
    var notes by remember { mutableStateOf(editingTransaction?.notes ?: "") }

    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Dropdown expanded states
    var accountMenuExpanded by remember { mutableStateOf(false) }
    var toAccountMenuExpanded by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    // Date picker state
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = try {
            sdf.parse(dateStr)?.time
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        dateStr = sdf.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (editingTransaction == null) "Add Transaction" else "Edit Transaction")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Type selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("expense" to "Expense", "income" to "Income", "transfer" to "Transfer").forEach { (key, label) ->
                        FilterChip(
                            selected = type == key,
                            onClick = { type = key },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Amount Text Field
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Date Text Field (opens DatePicker)
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = {},
                    label = { Text("Date") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                )

                // Source Account Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = accounts.find { it.id == selectedAccountId }?.name ?: "Select Account",
                        onValueChange = {},
                        label = { Text(if (type == "transfer") "From Account" else "Account") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { accountMenuExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand Accounts")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { accountMenuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = accountMenuExpanded,
                        onDismissRequest = { accountMenuExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        accounts.forEach { account ->
                            DropdownMenuItem(
                                text = { Text(account.name) },
                                onClick = {
                                    selectedAccountId = account.id
                                    accountMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Destination Account Dropdown (only for Transfer)
                if (type == "transfer") {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = accounts.find { it.id == selectedToAccountId }?.name ?: "Select Account",
                            onValueChange = {},
                            label = { Text("To Account") },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { toAccountMenuExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand Accounts")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { toAccountMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = toAccountMenuExpanded,
                            onDismissRequest = { toAccountMenuExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            accounts.forEach { account ->
                                DropdownMenuItem(
                                    text = { Text(account.name) },
                                    onClick = {
                                        selectedToAccountId = account.id
                                        toAccountMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Category Dropdown (only for Income / Expense)
                if (type != "transfer") {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = filteredCategories.find { it.id == selectedCategoryId }?.name ?: "Uncategorized",
                            onValueChange = {},
                            label = { Text("Category") },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { categoryMenuExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand Categories")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { categoryMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = categoryMenuExpanded,
                            onDismissRequest = { categoryMenuExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            filteredCategories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        selectedCategoryId = category.id
                                        categoryMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Notes Field
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (showError) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.toDoubleOrNull()
                    if (amount == null || amount <= 0) {
                        errorMessage = "Please enter a valid amount greater than 0"
                        showError = true
                        return@Button
                    }
                    if (selectedAccountId.isEmpty()) {
                        errorMessage = "Please select an account"
                        showError = true
                        return@Button
                    }
                    if (type == "transfer" && selectedAccountId == selectedToAccountId) {
                        errorMessage = "Source and destination accounts must be different"
                        showError = true
                        return@Button
                    }

                    onSave(
                        dateStr,
                        type,
                        amount,
                        if (type == "transfer") null else selectedCategoryId.ifEmpty { null },
                        selectedAccountId,
                        if (type == "transfer") selectedToAccountId else null,
                        notes.ifEmpty { null }
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
