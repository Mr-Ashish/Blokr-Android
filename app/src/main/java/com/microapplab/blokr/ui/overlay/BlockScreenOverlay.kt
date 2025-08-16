package com.microapplab.blokr.ui.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.microapplab.blokr.data.models.BlockScreen
import com.microapplab.blokr.data.models.MotivationalQuotes
import kotlinx.coroutines.delay

/**
 * Compose UI for the block screen overlay
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockScreenOverlay(
    blockScreen: BlockScreen,
    blockedAppName: String,
    onDismiss: () -> Unit,
    onBreakthrough: () -> Unit
) {
    var showBreakthroughButton by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableStateOf(blockScreen.breakthroughDelaySeconds) }
    var motivationalQuote by remember { mutableStateOf(MotivationalQuotes.getRandomQuote()) }
    
    // Breakthrough timer
    LaunchedEffect(blockScreen.allowBreakthrough) {
        if (blockScreen.allowBreakthrough) {
            while (secondsRemaining > 0) {
                delay(1000)
                secondsRemaining--
            }
            showBreakthroughButton = true
        }
    }
    
    // Background color parsing
    val backgroundColor = try {
        Color(android.graphics.Color.parseColor(blockScreen.backgroundColor))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }
    
    val textColor = try {
        Color(android.graphics.Color.parseColor(blockScreen.textColor))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.onPrimary
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
        ) {
            // App Block Icon
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Blocked",
                tint = textColor.copy(alpha = 0.8f),
                modifier = Modifier.size(80.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Block Screen Title
            Text(
                text = blockScreen.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Blocked App Info
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = textColor.copy(alpha = 0.1f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "You tried to open:",
                        fontSize = 14.sp,
                        color = textColor.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = blockedAppName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = textColor
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Block Screen Message
            Text(
                text = blockScreen.message,
                fontSize = 16.sp,
                color = textColor.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Motivational Quote
            if (blockScreen.showMotivationalQuote) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = textColor.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "💡 \"$motivationalQuote\"",
                        fontSize = 14.sp,
                        color = textColor.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Timer Display
            if (blockScreen.showTimer && blockScreen.allowBreakthrough && secondsRemaining > 0) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = "Breakthrough available in ${secondsRemaining}s",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Main Action Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = if (blockScreen.allowBreakthrough && showBreakthroughButton) 8.dp else 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = textColor.copy(alpha = 0.2f),
                        contentColor = textColor
                    )
                ) {
                    Text(
                        text = blockScreen.actionButtonText,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Breakthrough Button (if enabled and timer expired)
                AnimatedVisibility(
                    visible = blockScreen.allowBreakthrough && showBreakthroughButton,
                    enter = fadeIn(animationSpec = tween(300)),
                    exit = fadeOut(animationSpec = tween(300))
                ) {
                    OutlinedButton(
                        onClick = onBreakthrough,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(
                            text = "I Really Need This",
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Subtle close hint
            Text(
                text = "Press back button or tap outside to continue focusing",
                fontSize = 12.sp,
                color = textColor.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
        
        // Close button in top-right corner
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .clip(RoundedCornerShape(50))
                .background(textColor.copy(alpha = 0.1f))
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = textColor.copy(alpha = 0.7f)
            )
        }
    }
}