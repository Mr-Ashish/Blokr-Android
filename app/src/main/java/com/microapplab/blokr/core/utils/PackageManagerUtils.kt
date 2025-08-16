package com.microapplab.blokr.core.utils

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.Log
import com.microapplab.blokr.data.models.InstalledApp

/**
 * Utility functions for PackageManager operations and app metadata extraction
 */
object PackageManagerUtils {
    
    private const val TAG = "PackageManagerUtils"
    
    /**
     * Get all installed user apps (excluding system apps)
     */
    fun getInstalledUserApps(context: Context): List<InstalledApp> {
        Log.i(TAG, "Starting to fetch installed user apps...")
        
        return try {
            val packageManager = context.packageManager
            val installedPackages = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            
            Log.i(TAG, "Found ${installedPackages.size} total installed applications")
            
            val filteredBySystemCheck = installedPackages.filter { shouldIncludeApp(it, context.packageName) }
            Log.i(TAG, "After system app filtering: ${filteredBySystemCheck.size} apps")
            
            val filteredByLauncher = filteredBySystemCheck.filter { hasLauncherActivity(context, it.packageName) }
            Log.i(TAG, "After launcher activity filtering: ${filteredByLauncher.size} apps")
            
            val finalApps = filteredByLauncher.mapNotNull { appInfo ->
                try {
                    val installedApp = InstalledApp(
                        packageName = appInfo.packageName,
                        appName = getAppName(packageManager, appInfo),
                        icon = getAppIcon(packageManager, appInfo),
                        isBlocked = false, // Will be updated by repository
                        isSystemApp = isSystemApp(appInfo)
                    )
                    Log.d(TAG, "✅ Including app: ${installedApp.appName} (${appInfo.packageName})")
                    installedApp
                } catch (e: Exception) {
                    Log.w(TAG, "❌ Failed to get info for ${appInfo.packageName}", e)
                    null
                }
            }.sortedBy { it.appName.lowercase() }
            
            Log.i(TAG, "✅ Successfully loaded ${finalApps.size} user apps")
            finalApps
                
        } catch (e: Exception) {
            Log.e(TAG, "❌ CRITICAL ERROR: Failed to get installed apps", e)
            emptyList()
        }
    }
    
    /**
     * Determine if an app should be included in the selectable apps list
     */
    private fun shouldIncludeApp(appInfo: ApplicationInfo, currentPackageName: String): Boolean {
        val packageName = appInfo.packageName
        
        return when {
            // Skip our own app
            packageName == currentPackageName -> {
                Log.d(TAG, "Skipping own app: $packageName")
                false
            }
            
            // Skip obvious system apps
            isSystemPackage(packageName) -> {
                Log.d(TAG, "Skipping system package: $packageName")
                false
            }
            
            // Include all other apps (launcher activity check moved to separate method)
            else -> true
        }
    }
    
    /**
     * Check if package is a system package that should not be blocked
     */
    private fun isSystemPackage(packageName: String): Boolean {
        return when {
            packageName.startsWith("com.android.") -> true
            packageName.startsWith("android.") -> true
            packageName.startsWith("com.google.android.") -> {
                // Allow some Google apps but block others
                when {
                    packageName.contains("gms") -> true // Google Play Services
                    packageName.contains("gsf") -> true // Google Services Framework
                    packageName.contains("vending") -> true // Play Store
                    packageName.contains("setupwizard") -> true
                    packageName.contains("packageinstaller") -> true
                    else -> false // Allow blocking YouTube, Gmail, etc.
                }
            }
            packageName.contains("launcher") -> true
            packageName.contains("systemui") -> true
            packageName.contains("inputmethod") -> true // Keyboards
            packageName.contains("wallpaper") -> true
            else -> false
        }
    }
    
    /**
     * Check if app is a system app based on ApplicationInfo flags
     */
    private fun isSystemApp(appInfo: ApplicationInfo): Boolean {
        return (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
    }
    
    /**
     * Check if app has a launcher activity (can be launched by user)
     */
    private fun hasLauncherActivity(context: Context, packageName: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setPackage(packageName)
            }
            val activities = context.packageManager.queryIntentActivities(intent, 0)
            val hasLauncher = activities.isNotEmpty()
            
            if (!hasLauncher) {
                Log.d(TAG, "No launcher activity found for: $packageName")
            }
            
            hasLauncher
        } catch (e: Exception) {
            Log.w(TAG, "Error checking launcher activity for $packageName", e)
            false
        }
    }
    
    /**
     * Get user-friendly app name
     */
    private fun getAppName(packageManager: PackageManager, appInfo: ApplicationInfo): String {
        return try {
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get app name for ${appInfo.packageName}", e)
            appInfo.packageName // Fallback to package name
        }
    }
    
    /**
     * Get app icon
     */
    private fun getAppIcon(packageManager: PackageManager, appInfo: ApplicationInfo): Drawable? {
        return try {
            packageManager.getApplicationIcon(appInfo)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get icon for ${appInfo.packageName}", e)
            null
        }
    }
    
    /**
     * Get app info by package name
     */
    fun getAppInfo(context: Context, packageName: String): InstalledApp? {
        return try {
            val packageManager = context.packageManager
            val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
            
            InstalledApp(
                packageName = packageName,
                appName = getAppName(packageManager, appInfo),
                icon = getAppIcon(packageManager, appInfo),
                isBlocked = false,
                isSystemApp = isSystemApp(appInfo)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get app info for $packageName", e)
            null
        }
    }
}