package com.microapplab.blokr.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.microapplab.blokr.core.permissions.PermissionType
import com.microapplab.blokr.data.models.MissingPermissionInfo
import com.microapplab.blokr.data.models.PermissionRequest
import com.microapplab.blokr.ui.theme.BlokrTheme

/**
 * Dialog that explains why permissions are needed and guides user through granting them
 */
@Composable
fun PermissionExplanationDialog(
    permissionRequest: PermissionRequest,
    missingPermissions: List<MissingPermissionInfo>,
    onRequestPermission: (PermissionType) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = permissionRequest.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = permissionRequest.message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Permission list
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(missingPermissions) { permission ->
                        PermissionItem(
                            permission = permission,
                            onGrant = { onRequestPermission(permission.type) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Later")
                    }
                    
                    Button(
                        onClick = {
                            // Request the first critical permission
                            val firstCritical = missingPermissions.firstOrNull { it.isCritical }
                            val firstPermission = firstCritical ?: missingPermissions.firstOrNull()
                            firstPermission?.let { onRequestPermission(it.type) }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Grant Permissions")
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "You can always change these in Settings later",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Individual permission item in the explanation dialog
 */
@Composable
private fun PermissionItem(
    permission: MissingPermissionInfo,
    onGrant: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (permission.isCritical) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Icon(
                imageVector = getIconForPermissionType(permission.type),
                contentDescription = null,
                tint = if (permission.isCritical) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = permission.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    if (permission.isCritical) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.error,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "REQUIRED",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = permission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                Text(
                    text = permission.impact,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Grant button
            FilledTonalButton(
                onClick = onGrant,
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Grant",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

/**
 * Get appropriate icon for each permission type
 */
private fun getIconForPermissionType(type: PermissionType): ImageVector {
    return when (type) {
        PermissionType.USAGE_STATS -> Icons.Default.Info
        PermissionType.ACCESSIBILITY -> Icons.Default.Settings
        PermissionType.SYSTEM_ALERT_WINDOW -> Icons.Default.Warning
    }
}

@Preview(showBackground = true)
@Composable
fun PermissionExplanationDialogPreview() {
    BlokrTheme {
        PermissionExplanationDialog(
            permissionRequest = PermissionRequest(
                permissions = listOf(PermissionType.ACCESSIBILITY, PermissionType.USAGE_STATS),
                title = "Critical Permissions Required",
                message = "Blokr needs these permissions to block apps and keep you focused:",
                benefits = listOf(
                    "Block distracting apps effectively",
                    "Show real usage statistics"
                )
            ),
            missingPermissions = listOf(
                MissingPermissionInfo(
                    type = PermissionType.ACCESSIBILITY,
                    title = "Accessibility Service",
                    description = "Detect when blocked apps are opened and redirect you to focus screens.",
                    impact = "Without this, Blokr cannot block apps or prevent distractions.",
                    isCritical = true
                ),
                MissingPermissionInfo(
                    type = PermissionType.USAGE_STATS,
                    title = "Usage Statistics",
                    description = "Analyze your app usage patterns and provide personalized insights.",
                    impact = "Without this, you'll see demo data instead of your real usage statistics.",
                    isCritical = false
                )
            ),
            onRequestPermission = {},
            onDismiss = {}
        )
    }
}