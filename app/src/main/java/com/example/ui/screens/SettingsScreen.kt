package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Account
import com.example.data.Category
import com.example.data.Settings
import com.example.data.FinanceViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: FinanceViewModel,
    accounts: List<Account>,
    categories: List<Category>,
    settings: Settings,
    currencySymbol: String
) {
    var showAddAccountDialog by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<Account?>(null) }
    
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    var selectedSettingsTab by remember { mutableStateOf(0) } // 0 = Accounts, 1 = Categories, 2 = Preferences

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Selector Row
        TabRow(
            selectedTabIndex = selectedSettingsTab,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = selectedSettingsTab == 0,
                onClick = { selectedSettingsTab = 0 },
                text = { Text("Wallets") }
            )
            Tab(
                selected = selectedSettingsTab == 1,
                onClick = { selectedSettingsTab = 1 },
                text = { Text("Categories") }
            )
            Tab(
                selected = selectedSettingsTab == 2,
                onClick = { selectedSettingsTab = 2 },
                text = { Text("Preferences") }
            )
        }

        // Selected Content
        when (selectedSettingsTab) {
            0 -> {
                // Accounts section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Manage Wallets / Accounts",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { showAddAccountDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Account", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp)
                        }
                    }

                    accounts.forEach { account ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(account.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = String.format(Locale.US, "Opening Bal: %s %,.2f", currencySymbol, account.openingBalance),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(onClick = { editingAccount = account }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(
                                        onClick = { viewModel.removeAccount(account.id) },
                                        enabled = accounts.size > 1 // Must keep at least one account
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Categories section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Manage Transaction Categories",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { showAddCategoryDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Category", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp)
                        }
                    }

                    // Display income categories
                    Text("Income Categories", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                    categories.filter { it.kind == "income" }.forEach { category ->
                        CategoryItem(
                            category = category,
                            onEdit = { editingCategory = category },
                            onDelete = { viewModel.removeCategory(category.id) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Display expense categories
                    Text("Expense Categories", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                    categories.filter { it.kind == "expense" }.forEach { category ->
                        CategoryItem(
                            category = category,
                            onEdit = { editingCategory = category },
                            onDelete = { viewModel.removeCategory(category.id) }
                        )
                    }
                }
            }
            2 -> {
                // Preferences section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "User Preferences",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    // Currency Card Select
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Preferred Currency Symbol", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            val currencies = listOf("INR" to "Indian Rupee (₹)", "USD" to "US Dollar ($)", "EUR" to "Euro (€)", "GBP" to "Pound (£)")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                currencies.forEach { (code, label) ->
                                    FilterChip(
                                        selected = settings.currency == code,
                                        onClick = { viewModel.setSettings(currency = code, theme = settings.theme) },
                                        label = { Text(code) }
                                    )
                                }
                            }
                        }
                    }

                    // Theme Card Select
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Application Theme", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            val themes = listOf("system" to "System", "light" to "Light", "dark" to "Dark")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                themes.forEach { (themeKey, label) ->
                                    FilterChip(
                                        selected = settings.theme == themeKey,
                                        onClick = { viewModel.setSettings(currency = settings.currency, theme = themeKey) },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Accounts Dialogs ---
    if (showAddAccountDialog || editingAccount != null) {
        AccountEditDialog(
            account = editingAccount,
            onDismiss = {
                showAddAccountDialog = false
                editingAccount = null
            },
            onSave = { name, openingBal ->
                if (editingAccount != null) {
                    viewModel.updateAccount(editingAccount!!.id, name, openingBal, editingAccount!!.createdAt)
                } else {
                    viewModel.addAccount(name, openingBal)
                }
                showAddAccountDialog = false
                editingAccount = null
            }
        )
    }

    // --- Categories Dialogs ---
    if (showAddCategoryDialog || editingCategory != null) {
        CategoryEditDialog(
            category = editingCategory,
            onDismiss = {
                showAddCategoryDialog = false
                editingCategory = null
            },
            onSave = { name, kind ->
                if (editingCategory != null) {
                    viewModel.updateCategory(editingCategory!!.id, name, kind)
                } else {
                    viewModel.addCategory(name, kind)
                }
                showAddCategoryDialog = false
                editingCategory = null
            }
        )
    }
}

@Composable
fun CategoryItem(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(category.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun AccountEditDialog(
    account: Account?,
    onDismiss: () -> Unit,
    onSave: (name: String, openingBal: Double) -> Unit
) {
    var name by remember { mutableStateOf(account?.name ?: "") }
    var openingBalStr by remember { mutableStateOf(account?.openingBalance?.toString() ?: "") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (account == null) "Add Account / Wallet" else "Edit Account / Wallet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Account Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = openingBalStr,
                    onValueChange = { openingBalStr = it },
                    label = { Text("Opening Balance") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (showError) {
                    Text("Please enter a valid name and amount", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val opBal = openingBalStr.toDoubleOrNull()
                    if (name.isNotEmpty() && opBal != null) {
                        onSave(name, opBal)
                    } else {
                        showError = true
                    }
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

@Composable
fun CategoryEditDialog(
    category: Category?,
    onDismiss: () -> Unit,
    onSave: (name: String, kind: String) -> Unit
) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var kind by remember { mutableStateOf(category?.kind ?: "expense") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) "Add Category" else "Edit Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = kind == "expense",
                        onClick = { kind = "expense" },
                        label = { Text("Expense") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = kind == "income",
                        onClick = { kind = "income" },
                        label = { Text("Income") },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (showError) {
                    Text("Please enter a valid category name", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty()) {
                        onSave(name, kind)
                    } else {
                        showError = true
                    }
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
