package com.mindmatrix.spenndsense.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.spenndsense.data.local.AppDatabase
import com.mindmatrix.spenndsense.data.local.ExpenseEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SpendViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).expenseDao()

    private val _allTransactions = MutableStateFlow<List<ExpenseEntity>>(emptyList())
    val allTransactions: StateFlow<List<ExpenseEntity>> = _allTransactions

    private val _totalExpense = MutableStateFlow(0.0)
    val totalExpense: StateFlow<Double> = _totalExpense

    private val _totalIncome = MutableStateFlow(0.0)
    val totalIncome: StateFlow<Double> = _totalIncome

    init {
        viewModelScope.launch {
            dao.getAllTransactions().collectLatest {
                _allTransactions.value = it
            }
        }
        viewModelScope.launch {
            dao.getTotalExpense().collectLatest {
                _totalExpense.value = it ?: 0.0
            }
        }
        viewModelScope.launch {
            dao.getTotalIncome().collectLatest {
                _totalIncome.value = it ?: 0.0
            }
        }
    }

    fun addTransaction(expense: ExpenseEntity) {
        viewModelScope.launch {
            dao.insertTransaction(expense)
        }
    }

    fun deleteTransaction(expense: ExpenseEntity) {
        viewModelScope.launch {
            dao.deleteTransaction(expense)
        }
    }
}