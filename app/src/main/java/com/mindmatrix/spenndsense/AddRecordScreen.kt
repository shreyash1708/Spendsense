package com.mindmatrix.spenndsense

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mindmatrix.spenndsense.data.local.ExpenseEntity
import com.mindmatrix.spenndsense.viewmodel.SpendViewModel
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecordScreen(
    type: String,
    navController: NavController,
    viewModel: SpendViewModel
) {

    val isIncome = type == "income"

    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isIncome) "Add Income" else "Add Expense")
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 💰 Amount Field
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // 🏷 Category Field
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category (Food, Salary, etc)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 💾 Save Button
            Button(
                onClick = {

                    if (amount.isNotEmpty() && category.isNotEmpty()) {

                        val transaction = ExpenseEntity(
                            amount = amount.toDouble(),
                            category = category,
                            isIncome = isIncome
                        )

                        viewModel.addTransaction(transaction)

                        navController.popBackStack() // go back
                    }

                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save")
            }
        }
    }
}