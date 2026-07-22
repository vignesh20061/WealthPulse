package com.wealthpulse.finance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wealthpulse.finance.ui.theme.AmberWarning
import com.wealthpulse.finance.ui.theme.EmeraldPrimary
import com.wealthpulse.finance.ui.theme.RoseDanger
import com.wealthpulse.finance.ui.theme.SurfaceBorder
import com.wealthpulse.finance.ui.viewmodel.CategoryBudgetVsActual
import java.util.Locale

@Composable
fun BudgetVsActualBarChart(
    budgetVsActualList: List<CategoryBudgetVsActual>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        budgetVsActualList.forEach { item ->
            val ratio = if (item.monthlyBudget > 0) (item.actualSpend / item.monthlyBudget).coerceIn(0.0, 1.2) else 0.0
            val percentage = if (item.monthlyBudget > 0) (item.actualSpend / item.monthlyBudget * 100).toInt() else 0

            val barColor = when {
                percentage > 100 -> RoseDanger
                percentage >= 80 -> AmberWarning
                else -> EmeraldPrimary
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.categoryName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "$%.0f / $%.0f (%d%%)",
                            item.actualSpend,
                            item.monthlyBudget,
                            percentage
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = barColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(SurfaceBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = (ratio / 1.2).toFloat().coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(5.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}
