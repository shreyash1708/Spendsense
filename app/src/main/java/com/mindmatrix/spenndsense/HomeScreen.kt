package com.mindmatrix.spenndsense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
// Note: Ensure these sub-packages exist or update them to match your structure
import com.mindmatrix.spenndsense.data.local.ExpenseEntity
import com.mindmatrix.spenndsense.ui.navigation.Screen
import com.mindmatrix.spenndsense.ui.theme.*
import com.mindmatrix.spenndsense.viewmodel.SpendViewModel
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.mindmatrix.spenndsense.R

@Composable
fun HomeScreen(navController: NavController, viewModel: SpendViewModel) {
    val transactions by viewModel.allTransactions.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()

    // Static Income for demonstration as per PRD [cite: 88]
    val totalIncome = 45000.0
    val balance = totalIncome - totalExpense

    Scaffold(
        containerColor = BackgroundGray // #F5F5F5 [cite: 147]
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, top = 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "App Logo",
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Spendsense",
                        color = PrimaryBlue,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            // 1. Top Balance Card Section [cite: 138]
            item {
                BalanceHeader(balance, totalIncome, totalExpense)
            }

            // 2. Action Buttons (Add Expense / Add Income) [cite: 138]
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { navController.navigate(Screen.AddRecord.route) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("+ Add Expense")
                    }
                    OutlinedButton(
                        onClick = { "${Screen.AddRecord.route}?type=income" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(PrimaryBlue)
                        )
                    ) {
                        Text("+ Add Income", color = PrimaryBlue)
                    }
                }
            }

            // 3. Budget Progress Section [cite: 79]
            item {
                BudgetStatusCard(totalExpense)
            }

            // 4. Recent Transactions Title
            item {
                Text(
                    text = "RECENT",
                    modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Gray
                )
            }

            // 5. Transaction List showing top entries [cite: 138]
            items(transactions.take(5)) { transaction ->
                TransactionItem(transaction)
            }
        }
    }
}

@Composable
fun BalanceHeader(balance: Double, income: Double, expense: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryBlue) // #1976D2 [cite: 144]
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Total Balance", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp)
            Text(
                text = "₹${String.format("%,.0f", balance)}",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                SummaryMiniCard("Income", income, Color.Green.copy(alpha = 0.2f), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(12.dp))
                SummaryMiniCard("Expenses", expense, Color.Red.copy(alpha = 0.2f), Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun SummaryMiniCard(label: String, amount: Double, bgColor: Color, modifier: Modifier) {
    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            Text("₹${String.format("%,.0f", amount)}", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BudgetStatusCard(currentSpend: Double) {
    val budgetLimit = 28000.0 // User set monthly limit [cite: 78]
    val progress = (currentSpend / budgetLimit).toFloat().coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Monthly Budget", fontWeight = FontWeight.Medium, color = Color.DarkGray)
                Text("${(progress * 100).toInt()}% used", color = WarningRed)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = WarningRed, // #E53935 [cite: 146]
                trackColor = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "₹${currentSpend.toInt()} of ₹${budgetLimit.toInt()} used",
                fontSize = 12.sp,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun TransactionItem(transaction: ExpenseEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(BackgroundGray, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Displaying Emoji icons based on transaction type [cite: 139]
                Text(if (transaction.isIncome) "💰" else "🛍️")
            }

            Column(modifier = Modifier
                .padding(start = 12.dp)
                .weight(1f)) {
                Text(transaction.category, fontWeight = FontWeight.Bold)
                Text("Today", fontSize = 12.sp, color = Color.Gray)
            }

            Text(
                text = "${if (transaction.isIncome) "+" else "-"}₹${transaction.amount}",
                // Green for income, Red for expense [cite: 133, 145, 146]
                color = if (transaction.isIncome) AccentGreen else WarningRed,
                fontWeight = FontWeight.Bold
            )
        }
    }
}