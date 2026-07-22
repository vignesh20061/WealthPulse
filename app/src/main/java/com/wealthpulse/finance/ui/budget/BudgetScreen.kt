package com.wealthpulse.finance.ui.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wealthpulse.finance.ui.theme.*
import com.wealthpulse.finance.ui.viewmodel.CategoryBudgetVsActual
import com.wealthpulse.finance.ui.viewmodel.FinanceViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: FinanceViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.dashboardUiState.collectAsState()
    var editingCategory by remember { mutableStateOf<CategoryBudgetVsActual?>(null) }

    if (editingCategory != null) {
        EditBudgetDialog(
            category = editingCategory!!,
            onDismiss = { editingCategory = null },
            onSave = { newBudget ->
                viewModel.updateCategoryBudget(
                    categoryName = editingCategory!!.categoryName,
                    newBudget = newBudget,
                    colorHex = editingCategory!!.colorHex,
                    iconName = "Category"
                )
                editingCategory = null
            }
        )
    }

    val totalBudget = uiState.budgetVsActualList.sumOf { it.monthlyBudget }
    val totalActual = uiState.budgetVsActualList.sumOf { it.actualSpend }
    val overallRatio = if (totalBudget > 0) (totalActual / totalBudget).toFloat().coerceIn(0f, 1f) else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budget Planner", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            // Summary Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Spending Cap",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = String.format(Locale.US, "$%,.0f Spent / $%,.0f", totalActual, totalBudget),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            totalActual > totalBudget -> RoseDanger.copy(alpha = 0.2f)
                                            totalActual >= totalBudget * 0.8 -> AmberWarning.copy(alpha = 0.2f)
                                            else -> EmeraldPrimary.copy(alpha = 0.2f)
                                        }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = when {
                                        totalActual > totalBudget -> "Over Budget"
                                        totalActual >= totalBudget * 0.8 -> "Warning"
                                        else -> "On Track"
                                    },
                                    color = when {
                                        totalActual > totalBudget -> RoseDanger
                                        totalActual >= totalBudget * 0.8 -> AmberWarning
                                        else -> EmeraldLight
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = overallRatio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = when {
                                totalActual > totalBudget -> RoseDanger
                                totalActual >= totalBudget * 0.8 -> AmberWarning
                                else -> EmeraldPrimary
                            },
                            trackColor = SurfaceBorder
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Category Spending Limits",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            items(uiState.budgetVsActualList) { item ->
                BudgetItemCard(
                    item = item,
                    onEditClick = { editingCategory = item }
                )
            }
        }
    }
}

@Composable
fun BudgetItemCard(
    item: CategoryBudgetVsActual,
    onEditClick: () -> Unit
) {
    val percentage = if (item.monthlyBudget > 0) (item.actualSpend / item.monthlyBudget * 100).toInt() else 0
    val progress = (item.actualSpend / item.monthlyBudget).toFloat().coerceIn(0f, 1f)

    val badgeColor = when {
        percentage > 100 -> RoseDanger
        percentage >= 80 -> AmberWarning
        else -> EmeraldPrimary
    }

    val badgeText = when {
        percentage > 100 -> "Exceeded"
        percentage >= 80 -> "Near Limit"
        else -> "Safe"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.categoryName,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeColor.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Budget",
                        tint = IndigoAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = String.format(Locale.US, "$%.2f spent", item.actualSpend),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = String.format(Locale.US, "$%.2f cap (%d%%)", item.monthlyBudget, percentage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = badgeColor,
                trackColor = SurfaceBorder
            )
        }
    }
}

@Composable
fun EditBudgetDialog(
    category: CategoryBudgetVsActual,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var budgetText by remember { mutableStateOf(category.monthlyBudget.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${category.categoryName} Budget") },
        text = {
            Column {
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it },
                    label = { Text("Monthly Cap ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(text = error!!, color = RoseDanger, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = budgetText.toDoubleOrNull()
                    if (amount == null || amount <= 0) {
                        error = "Enter a valid positive number"
                    } else {
                        onSave(amount)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black)
            ) {
                Text("Save Cap")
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
