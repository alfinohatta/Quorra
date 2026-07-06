package com.example.quorra.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.util.Locale

@Composable
fun AnalyticsScreen(viewModel: MainViewModel) {
    val outcomes by viewModel.outcomes.collectAsState()
    val historicalPoints by viewModel.historicalImpactPoints.collectAsState()
    val selectedCompany by viewModel.selectedCompany.collectAsState()

    val filteredOutcomes = if (selectedCompany == null) outcomes else outcomes.filter { it.recommendationId % 3 == selectedCompany!!.id % 3 } // mock filter

    val totalDecisions = filteredOutcomes.size
    val correctDecisions = filteredOutcomes.count { it.wasCorrect }
    val accuracy = if (totalDecisions > 0) (correctDecisions.toFloat() / totalDecisions).coerceIn(0f, 1f) else 0f
    
    val totalImpact = filteredOutcomes.map { it.actualImpact ?: BigDecimal.ZERO }.fold(BigDecimal.ZERO, BigDecimal::add)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                "Executive Performance",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Real-time visibility into recommendation accuracy and business impact.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AccuracyGauge(
                    accuracy = accuracy,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Net Impact",
                    value = "$${String.format(Locale.ROOT, "%,.0f", totalImpact)}",
                    modifier = Modifier.weight(1f),
                    color = if (totalImpact >= BigDecimal.ZERO) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MetricCard(
                    label = "Approval Rate",
                    value = "85%", // mock
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Trust Index",
                    value = "High", // mock
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Strategy: Human-on-the-Loop",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Quorra augments human judgment with high-integrity data forecasting.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Business Impact Velocity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    TrendLine(
                        points = historicalPoints,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "Resolved Outcomes",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (filteredOutcomes.isEmpty()) {
            item {
                Text(
                    "No resolved outcomes to display.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        } else {
            items(filteredOutcomes.sortedByDescending { it.id }) { outcome ->
                OutcomeItem(outcome = outcome)
            }
        }
    }
}

@Composable
fun AccuracyGauge(accuracy: Float, modifier: Modifier = Modifier) {
    val color = when {
        accuracy >= 0.8f -> Color(0xFF2E7D32)
        accuracy >= 0.6f -> Color(0xFFF57C00)
        else -> Color(0xFFC62828)
    }
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
             CircularProgressIndicator(
                progress = { accuracy },
                modifier = Modifier.size(72.dp),
                color = color,
                strokeWidth = 10.dp,
                trackColor = color.copy(alpha = 0.1f),
                strokeCap = StrokeCap.Round
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "${(accuracy * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(text = "Acc.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
fun TrendLine(points: List<Float>, modifier: Modifier = Modifier) {
    if (points.size < 2) return
    val color = MaterialTheme.colorScheme.primary
    
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val maxPoint = points.maxOrNull() ?: 1f
        val minPoint = points.minOrNull() ?: 0f
        val range = if (maxPoint - minPoint == 0f) 1f else maxPoint - minPoint
        
        val path = Path()
        points.forEachIndexed { index, point ->
            val x = index * (width / (points.size - 1))
            val y = height - ((point - minPoint) / range * height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        
        // Shadow area
        val shadowPath = Path()
        shadowPath.moveTo(0f, height)
        points.forEachIndexed { index, point ->
            val x = index * (width / (points.size - 1))
            val y = height - ((point - minPoint) / range * height)
            shadowPath.lineTo(x, y)
        }
        shadowPath.lineTo(width, height)
        shadowPath.close()
        
        drawPath(
            path = shadowPath,
            color = color.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (color == Color.Unspecified) MaterialTheme.colorScheme.onSurface else color
            )
        }
    }
}

@Composable
fun OutcomeItem(outcome: com.example.quorra.data.model.Outcome) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (outcome.wasCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        text = if (outcome.wasCorrect) "VALIDATED" else "INCORRECT",
                        color = if (outcome.wasCorrect) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = "$${String.format(Locale.ROOT, "%,.0f", outcome.actualImpact ?: BigDecimal.ZERO)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = outcome.notes ?: "No narrative reported.", 
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Closed on ${outcome.recordedAt.take(16)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
