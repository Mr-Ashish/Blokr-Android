package com.microapplab.blokr.ui.overlay

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import com.microapplab.blokr.R
import com.microapplab.blokr.data.models.BlockScreen
import com.microapplab.blokr.ui.theme.BlokrTheme

/**
 * Service that displays block screen overlay when apps are blocked
 */
class BlockScreenOverlayService : Service() {
    
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private var isOverlayShowing = false
    
    companion object {
        private const val TAG = "BlockScreenOverlay"
        private const val NOTIFICATION_CHANNEL_ID = "block_screen_channel"
        private const val NOTIFICATION_ID = 1001
        
        const val EXTRA_BLOCK_SCREEN = "block_screen"
        const val EXTRA_BLOCKED_APP_NAME = "blocked_app_name"
        const val EXTRA_BLOCKED_PACKAGE_NAME = "blocked_package_name"
        
        fun showBlockScreen(
            context: Context, 
            blockScreen: BlockScreen,
            blockedAppName: String,
            blockedPackageName: String
        ) {
            Log.d(TAG, "Attempting to show block screen for $blockedAppName ($blockedPackageName)")
            
            val intent = Intent(context, BlockScreenOverlayService::class.java).apply {
                putExtra(EXTRA_BLOCK_SCREEN, blockScreen)
                putExtra(EXTRA_BLOCKED_APP_NAME, blockedAppName)
                putExtra(EXTRA_BLOCKED_PACKAGE_NAME, blockedPackageName)
            }
            
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
                Log.d(TAG, "Block screen service start initiated")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start block screen service", e)
            }
        }
        
        fun hideBlockScreen(context: Context) {
            val intent = Intent(context, BlockScreenOverlayService::class.java)
            context.stopService(intent)
        }
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        Log.i(TAG, "BlockScreenOverlayService created")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand called")
        
        try {
            // Start as foreground service
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val notification = createForegroundNotification()
                startForeground(NOTIFICATION_ID, notification)
                Log.d(TAG, "Started as foreground service")
            }
            
            val blockScreen = intent?.getParcelableExtra<BlockScreen>(EXTRA_BLOCK_SCREEN)
                ?: createDefaultBlockScreen()
            val blockedAppName = intent?.getStringExtra(EXTRA_BLOCKED_APP_NAME) ?: "App"
            val blockedPackageName = intent?.getStringExtra(EXTRA_BLOCKED_PACKAGE_NAME) ?: ""
            
            Log.d(TAG, "Showing overlay for $blockedAppName ($blockedPackageName)")
            showOverlay(blockScreen, blockedAppName, blockedPackageName)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error starting overlay service", e)
            stopSelf()
        }
        
        return START_NOT_STICKY
    }
    
    private fun showOverlay(blockScreen: BlockScreen, blockedAppName: String, blockedPackageName: String) {
        Log.d(TAG, "showOverlay called for $blockedAppName")
        
        if (isOverlayShowing) {
            Log.d(TAG, "Overlay already showing, hiding first")
            hideOverlay()
        }
        
        try {
            Log.d(TAG, "Creating ComposeView for overlay")
            overlayView = ComposeView(this).apply {
                setContent {
                    BlokrTheme {
                        BlockScreenOverlay(
                            blockScreen = blockScreen,
                            blockedAppName = blockedAppName,
                            onDismiss = { 
                                Log.d(TAG, "Block screen dismissed")
                                hideOverlay() 
                            },
                            onBreakthrough = { 
                                Log.d(TAG, "Block screen breakthrough")
                                hideOverlay()
                            }
                        )
                    }
                }
            }
            
            Log.d(TAG, "Creating window layout parameters")
            val layoutParams = WindowManager.LayoutParams().apply {
                width = WindowManager.LayoutParams.MATCH_PARENT
                height = WindowManager.LayoutParams.MATCH_PARENT
                type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                }
                flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                format = PixelFormat.TRANSLUCENT
                gravity = Gravity.CENTER
            }
            
            Log.d(TAG, "Adding view to WindowManager")
            windowManager?.addView(overlayView, layoutParams)
            isOverlayShowing = true
            
            Log.i(TAG, "✅ Block screen overlay successfully shown for $blockedAppName")
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to show overlay for $blockedAppName", e)
            stopSelf()
        }
    }
    
    private fun hideOverlay() {
        try {
            overlayView?.let { view ->
                windowManager?.removeView(view)
                overlayView = null
            }
            isOverlayShowing = false
            Log.i(TAG, "Block screen overlay hidden")
        } catch (e: Exception) {
            Log.e(TAG, "Error hiding overlay", e)
        }
        
        stopSelf()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        hideOverlay()
        Log.i(TAG, "BlockScreenOverlayService destroyed")
    }
    
    private fun createDefaultBlockScreen(): BlockScreen {
        return BlockScreen(
            title = "Stay Focused!",
            message = "You blocked this app to help you focus. Take a moment to remember your goals.",
            showMotivationalQuote = true
        )
    }
    
    /**
     * Create notification channel for foreground service
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Block Screen Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displays block screens when apps are blocked"
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "Notification channel created")
        }
    }
    
    /**
     * Create foreground notification
     */
    private fun createForegroundNotification() = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
        .setContentTitle("Blokr is blocking apps")
        .setContentText("Tap to return to focus")
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setOngoing(true)
        .setAutoCancel(false)
        .build()
}