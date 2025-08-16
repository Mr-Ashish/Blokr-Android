package com.microapplab.blokr.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.microapplab.blokr.data.models.PermissionSeverity
import com.microapplab.blokr.data.models.PermissionStatus
import com.microapplab.blokr.ui.theme.BlokrTheme

/**
 * Disclaimer bar that appears at bottom of screen when permissions are missing
 */
@Composable
fun PermissionDisclaimerBar(
    permissionStatus: PermissionStatus,
    onGrantPermissions: () -> Unit,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isDismissed by remember { mutableStateOf(false) }
    
    // Reset dismissed state when permission status changes
    LaunchedEffect(permissionStatus) {
        if (permissionStatus.hasAllPermissions) {
            isDismissed = false
        }
    }
    
    AnimatedVisibility(
        visible = !permissionStatus.hasAllPermissions && !isDismissed,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val colors = getColorsForSeverity(permissionStatus.severity)
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable { onGrantPermissions() },
            colors = CardDefaults.cardColors(containerColor = colors.background),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon
                Icon(
                    imageVector = getIconForSeverity(permissionStatus.severity),
                    contentDescription = null,
                    tint = colors.onBackground,
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Message
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = permissionStatus.getStatusMessage(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    if (permissionStatus.severity == PermissionSeverity.LIMITED) {
                        Text(
                            text = "Tap to enable real usage statistics",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onBackground.copy(alpha = 0.8f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Action button
                if (permissionStatus.getActionText().isNotEmpty()) {
                    Button(
                        onClick = onGrantPermissions,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.onBackground,
                            contentColor = colors.background
                        ),
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = permissionStatus.getActionText(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                // Dismiss button for non-critical permissions
                if (permissionStatus.severity != PermissionSeverity.CRITICAL) {
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            isDismissed = true
                            onDismiss()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = colors.onBackground.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact version for limited space scenarios
 */
@Composable
fun CompactPermissionDisclaimerBar(
    permissionStatus: PermissionStatus,
    onGrantPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !permissionStatus.hasAllPermissions,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val colors = getColorsForSeverity(permissionStatus.severity)
        
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onGrantPermissions() },
            color = colors.background
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = getIconForSeverity(permissionStatus.severity),
                    contentDescription = null,
                    tint = colors.onBackground,
                    modifier = Modifier.size(20.dp)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = when (permissionStatus.severity) {
                        PermissionSeverity.CRITICAL -> "App blocking disabled"
                        PermissionSeverity.LIMITED -> "Demo data shown"
                        else -> "Limited functionality"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colors.onBackground,
                    modifier = Modifier.weight(1f)
                )
                
                Text(
                    text = "TAP TO FIX",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

/**
 * Color scheme for different permission severities
 */
private data class DisclaimerColors(
    val background: Color,
    val onBackground: Color
)

@Composable
private fun getColorsForSeverity(severity: PermissionSeverity): DisclaimerColors {
    return when (severity) {
        PermissionSeverity.CRITICAL -> DisclaimerColors(
            background = MaterialTheme.colorScheme.errorContainer,
            onBackground = MaterialTheme.colorScheme.onErrorContainer
        )
        PermissionSeverity.LIMITED -> DisclaimerColors(
            background = Color(0xFFFF8F00), // Amber/Orange
            onBackground = Color.White
        )
        PermissionSeverity.INFO -> DisclaimerColors(
            background = MaterialTheme.colorScheme.primaryContainer,
            onBackground = MaterialTheme.colorScheme.onPrimaryContainer
        )
        PermissionSeverity.NONE -> DisclaimerColors(
            background = MaterialTheme.colorScheme.surface,
            onBackground = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun getIconForSeverity(severity: PermissionSeverity): ImageVector {
    return when (severity) {
        PermissionSeverity.CRITICAL -> Icons.Default.Warning
        PermissionSeverity.LIMITED -> Icons.Default.Info
        PermissionSeverity.INFO -> Icons.Default.Info
        PermissionSeverity.NONE -> Icons.Default.Info
    }
}

@Preview(showBackground = true)
@Composable
fun PermissionDisclaimerBarPreview() {
    BlokrTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Critical permissions missing
            PermissionDisclaimerBar(
                permissionStatus = PermissionStatus(
                    hasUsageStats = false,
                    hasAccessibility = false,
                    hasOverlayPermission = false,
                    missingPermissions = listOf(),
                    criticalMissing = listOf()
                ),
                onGrantPermissions = {}
            )
            
            // Only usage stats missing
            PermissionDisclaimerBar(
                permissionStatus = PermissionStatus(
                    hasUsageStats = false,
                    hasAccessibility = true,
                    hasOverlayPermission = true
                ),
                onGrantPermissions = {}
            )
            
            // Compact version
            CompactPermissionDisclaimerBar(
                permissionStatus = PermissionStatus(
                    hasUsageStats = false,
                    hasAccessibility = false,
                    hasOverlayPermission = true
                ),
                onGrantPermissions = {}
            )
        }
    }
}