package com.wealthpulse.finance.ui.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wealthpulse.finance.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, amount: Double, type: String, category: String, accountName: String, note: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("EXPENSE") }
    var selectedCategory by remember { mutableStateOf("Food & Dining") }
    var selectedAccount by remember { mutableStateOf("Main Checking") }
    var noteText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "Food & Dining", "Housing", "Shopping", "Entertainment",
        "Transportation", "Utilities & Bills", "Investments", "Health & Fitness"
    )
    val accounts = listOf("Main Checking", "High-Yield Savings", "Premium Rewards Card", "Investment Index Fund")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "New Transaction",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Type Switcher (EXPENSE vs INCOME)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { selectedType = "EXPENSE" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedType == "EXPENSE") RoseDanger else SurfaceBorder
                        )
                    ) {
                        Text("Expense")
                    }
                    Button(
                        onClick = { selectedType = "INCOME" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedType == "INCOME") EmeraldPrimary else SurfaceBorder
                        )
                    ) {
                        Text("Income", color = if (selectedType == "INCOME") androidx.compose.ui.graphics.Color.Black else TextPrimary)
                    }
                }

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Merchant") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Amount Input
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Dropdown Selection
                Text("Category:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                ScrollableTabRow(
                    selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    containerColor = SurfaceDark
                ) {
                    categories.forEach { cat ->
                        Tab(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            text = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }

                // Account Selection
                Text("Account:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                ScrollableTabRow(
                    selectedTabIndex = accounts.indexOf(selectedAccount).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    containerColor = SurfaceDark
                ) {
                    accounts.forEach { acc ->
                        Tab(
                            selected = selectedAccount == acc,
                            onClick = { selectedAccount = acc },
                            text = { Text(acc, fontSize = 12.sp) }
                        )
                    }
                }

                // Optional Note
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = RoseDanger,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (title.isBlank()) {
                        errorMessage = "Please enter a transaction title"
                    } else if (amount == null || amount <= 0) {
                        errorMessage = "Please enter a valid amount"
                    } else {
                        onConfirm(title, amount, selectedType, selectedCategory, selectedAccount, noteText.ifBlank { null })
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = androidx.compose.ui.graphics.Color.Black)
            ) {
                Text("Save Transaction", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = SurfaceDark
    )
}
