package com.mindmatrix.spenndsense.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double = 0.0,
    val category: String = "",
    val date: String = "",
    val note: String = "",
    val paymentMethod: String = "",
    val isIncome: Boolean = false
)