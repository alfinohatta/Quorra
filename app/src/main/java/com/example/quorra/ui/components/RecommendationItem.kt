package com.example.quorra.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.quorra.data.model.Recommendation
import com.example.quorra.data.model.RecommendationStatus
import com.example.quorra.data.model.RiskLevel
import com.example.quorra.data.model.UrgencyLevel
import java.util.Locale

@Composable
fun RecommendationItem(
    recommendation: Recommendation,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recommendation.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    if (recommendation.status != RecommendationStatus.PENDING) {
                        Surface(
                            color = when(recommendation.status) {
                                RecommendationStatus.APPROVED -> Color(0xFFE8F5E9)
                                RecommendationStatus.REJECTED -> Color(0xFFFFEBEE)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = recommendation.status.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = when(recommendation.status) {
                                    RecommendationStatus.APPROVED -> Color(0xFF2E7D32)
                                    RecommendationStatus.REJECTED -> Color(0xFFC62828)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                
                Text(
                    text = "$${String.format(Locale.ROOT, "%,.0f", recommendation.financialImpactEstimate)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = recommendation.reasoning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ConfidenceMeter(
                    label = "Data Integrity",
                    score = recommendation.dataConfidenceScore,
                    modifier = Modifier.weight(1f)
                )
                ConfidenceMeter(
                    label = "Model Stability",
                    score = recommendation.modelConfidenceScore,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RiskTag(level = recommendation.riskLevel)
                UrgencyTag(level = recommendation.urgencyLevel)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "T-minus ${recommendation.timeToImpactHours ?: 0}h",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun RiskTag(level: RiskLevel) {
    val (bgColor, textColor) = when (level) {
        RiskLevel.LOW -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        RiskLevel.MEDIUM -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        RiskLevel.HIGH -> Color(0xFFFFEBEE) to Color(0xFFC62828)
    }
    Tag(text = "Risk: ${level.name}", bgColor = bgColor, textColor = textColor)
}

@Composable
fun UrgencyTag(level: UrgencyLevel) {
    val (bgColor, textColor) = when (level) {
        UrgencyLevel.LOW -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        UrgencyLevel.MEDIUM -> Color(0xFFF3E5F5) to Color(0xFF6A1B9A)
        UrgencyLevel.HIGH -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        UrgencyLevel.CRITICAL -> Color(0xFFB71C1C) to Color.White
    }
    Tag(
        text = level.name, 
        bgColor = bgColor, 
        textColor = textColor,
        icon = if (level == UrgencyLevel.CRITICAL) Icons.Default.Warning else null
    )
}

@Composable
fun Tag(text: String, bgColor: Color, textColor: Color, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Surface(
        color = bgColor,
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(12.dp), tint = textColor)
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
