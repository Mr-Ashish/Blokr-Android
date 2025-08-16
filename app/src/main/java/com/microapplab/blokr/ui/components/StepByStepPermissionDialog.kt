package com.microapplab.blokr.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.microapplab.blokr.core.permissions.PermissionInstructions
import com.microapplab.blokr.core.permissions.PermissionType
import com.microapplab.blokr.ui.theme.BlokrTheme

/**
 * Step-by-step permission dialog that guides users through enabling permissions
 */
@Composable
fun StepByStepPermissionDialog(
    instructions: PermissionInstructions,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = !instructions.isCritical,
            dismissOnClickOutside = !instructions.isCritical
        )
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (instructions.isCritical) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (instructions.isCritical) 
                                MaterialTheme.colorScheme.error 
                            else 
                                MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Text(
                            text = instructions.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    if (!instructions.isCritical) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Description
                Text(
                    text = instructions.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Impact
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (instructions.isCritical) 
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                        else 
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = instructions.impact,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (instructions.isCritical) 
                            MaterialTheme.colorScheme.error
                        else 
                            MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Steps
                Text(
                    text = "Follow these steps:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 200.dp)
                ) {
                    itemsIndexed(instructions.steps) { index, step ->
                        StepItem(
                            step = step,
                            stepNumber = index + 1,
                            isHighlighted = index == 0 // Highlight first step
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (instructions.isCritical) 
                        Arrangement.Center 
                    else 
                        Arrangement.spacedBy(12.dp)
                ) {
                    if (!instructions.isCritical) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Skip for Now")
                        }
                    }
                    
                    Button(
                        onClick = onOpenSettings,
                        modifier = if (instructions.isCritical) 
                            Modifier.fillMaxWidth() 
                        else 
                            Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (instructions.isCritical) 
                                MaterialTheme.colorScheme.error
                            else 
                                MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "Open Settings",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                if (instructions.isCritical) {
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "This permission is required for Blokr to function properly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Individual step item with step number and description
 */
@Composable
private fun StepItem(
    step: String,
    stepNumber: Int,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = if (isHighlighted) 
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                else 
                    Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = if (isHighlighted) 12.dp else 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Step number circle
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    color = if (isHighlighted) 
                        MaterialTheme.colorScheme.primary
                    else 
                        MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isHighlighted) 
                    MaterialTheme.colorScheme.onPrimary
                else 
                    MaterialTheme.colorScheme.surface,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Step text
        Text(
            text = step,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isHighlighted) 
                MaterialTheme.colorScheme.onSurface
            else 
                MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isHighlighted) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StepByStepPermissionDialogPreview() {
    BlokrTheme {
        StepByStepPermissionDialog(
            instructions = PermissionInstructions(
                type = PermissionType.ACCESSIBILITY,
                title = "Enable Accessibility Service",
                description = "Blokr needs accessibility permission to detect when blocked apps are opened and redirect you to focus screens.",
                impact = "⚠️ Critical: Without this, Blokr cannot block apps or prevent distractions.",
                steps = listOf(
                    "1. Tap 'Open Settings' below",
                    "2. Find and tap 'Blokr' in the accessibility services list",
                    "3. Toggle the switch to 'ON'",
                    "4. Tap 'Allow' when prompted",
                    "5. Return to Blokr - the permission will be detected automatically"
                ),
                isCritical = true
            ),
            onOpenSettings = {},
            onDismiss = {}
        )
    }
}