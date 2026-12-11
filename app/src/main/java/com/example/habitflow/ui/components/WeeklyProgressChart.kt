package com.example.habitflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.domain.util.DailyProgress

/**
 * Custom Compose Canvas Weekly Progress Chart displaying completion rates for the past 7 days.
 */
@Composable
fun WeeklyProgressChart(
    weeklyProgress: List<DailyProgress>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Weekly Activity Chart",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Daily completion progress for the past 7 days",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            val barColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            val gridLineColor = MaterialTheme.colorScheme.outlineVariant

            // Custom Canvas Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val topPadding = 24.dp.toPx()
                val bottomPadding = 8.dp.toPx()
                val chartHeight = canvasHeight - topPadding - bottomPadding

                // Grid lines (0%, 50%, 100%)
                val dashedEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                val gridLevels = listOf(0f, 0.5f, 1f)

                gridLevels.forEach { ratio ->
                    val y = topPadding + chartHeight * (1f - ratio)
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (ratio > 0f && ratio < 1f) dashedEffect else null
                    )
                }

                if (weeklyProgress.isEmpty()) return@Canvas

                val itemCount = weeklyProgress.size
                val barWidth = 24.dp.toPx()
                val availableWidth = canvasWidth
                val spacing = (availableWidth - (barWidth * itemCount)) / (itemCount + 1)

                weeklyProgress.forEachIndexed { index, progress ->
                    val x = spacing + index * (barWidth + spacing)
                    val ratio = progress.completionRate.coerceIn(0f, 1f)

                    // Track background bar
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x, topPadding),
                        size = Size(barWidth, chartHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Filled progress bar
                    val barFillHeight = chartHeight * ratio
                    val barTopY = topPadding + (chartHeight - barFillHeight)

                    if (barFillHeight > 0) {
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, barTopY),
                            size = Size(barWidth, barFillHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Day Labels Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                weeklyProgress.forEach { progress ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${progress.completedCount}/${progress.totalItems}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = progress.dayLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
