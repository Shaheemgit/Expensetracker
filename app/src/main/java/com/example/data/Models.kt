package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val openingBalance: Double,
    val createdAt: String
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val kind: String // "income" or "expense"
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // YYYY-MM-DD
    val type: String, // "income", "expense", "transfer"
    val amount: Double,
    val categoryId: String?,
    val accountId: String,
    val toAccountId: String?,
    val notes: String?,
    val createdAt: String
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey val month: String, // YYYY-MM
    val amount: Double
)

@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey val id: Int = 1,
    val currency: String = "INR",
    val theme: String = "system"
)
