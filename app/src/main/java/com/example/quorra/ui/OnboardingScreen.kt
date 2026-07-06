package com.example.quorra.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quorra.data.model.UserRole

@Composable
fun OnboardingScreen(
    userRole: UserRole,
    onDismiss: () -> Unit
) {
    var step by remember { mutableStateOf(0) }
    
    val onboardingSteps = when (userRole) {
        UserRole.OPERATOR -> listOf(
            OnboardingStep(
                "Command & Control",
                "Monitor real-time operational feeds. Quorra flags anomalies before they become crises."
            ),
            OnboardingStep(
                "Strategic Simulation",
                "Use the laboratory to test 'What If' scenarios. Discover the optimal recovery path with confidence."
            )
        )
        UserRole.APPROVER -> listOf(
            OnboardingStep(
                "Executive Defense",
                "Sign off on high-impact decisions with an immutable audit trail. Protect your organization's integrity."
            ),
            OnboardingStep(
                "Integrity Meters",
                "Verify Data and Model confidence scores. Never commit capital without clear evidence of stability."
            )
        )
        else -> listOf(
            OnboardingStep(
                "Intelligence Unleashed",
                "Turn fragmented data into specific, auditable recommendations. This is Decision-Intelligence."
            )
        )
    }

    val currentStep = onboardingSteps.getOrNull(step) ?: onboardingSteps.last()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 40.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        fadeIn() + slideInVertically { it / 2 } togetherWith fadeOut() + slideOutVertically { -it / 2 }
                    },
                    label = "OnboardingContent"
                ) { target ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = target.title,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = target.description,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(64.dp))
                
                // Paging Indicators
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    onboardingSteps.forEachIndexed { index, _ ->
                        Box(
                            modifier = Modifier
                                .size(if (index == step) 24.dp else 8.dp, 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == step) MaterialTheme.colorScheme.primary 
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(64.dp))
                
                if (step < onboardingSteps.size - 1) {
                    Button(
                        onClick = { step++ },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Continue")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Enter Dashboard")
                    }
                }
                
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Skip Tour", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

data class OnboardingStep(val title: String, val description: String)
