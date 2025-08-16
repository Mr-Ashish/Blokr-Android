package com.microapplab.blokr.ui.viewmodels

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.microapplab.blokr.core.permissions.PermissionManager
import com.microapplab.blokr.core.permissions.PermissionType
import com.microapplab.blokr.core.permissions.PermissionInstructions
import com.microapplab.blokr.data.models.MissingPermissionInfo
import com.microapplab.blokr.data.models.PermissionRequest
import com.microapplab.blokr.data.models.PermissionStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for managing permission status across the app
 */
class PermissionStatusViewModel(
    private val permissionManager: PermissionManager
) : ViewModel() {
    
    val permissionStatus: StateFlow<PermissionStatus> = permissionManager.permissionStatus
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PermissionStatus()
        )
    
    private val _shouldShowDisclaimer = MutableStateFlow(true)
    val shouldShowDisclaimer: StateFlow<Boolean> = combine(
        permissionStatus,
        _shouldShowDisclaimer
    ) { status, shouldShow ->
        shouldShow && !status.hasAllPermissions
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )
    
    private val _showPermissionDialog = MutableStateFlow<PermissionRequest?>(null)
    val showPermissionDialog: StateFlow<PermissionRequest?> = _showPermissionDialog.asStateFlow()
    
    private val _showStepByStepDialog = MutableStateFlow<PermissionInstructions?>(null)
    val showStepByStepDialog: StateFlow<PermissionInstructions?> = _showStepByStepDialog.asStateFlow()
    
    /**
     * Refresh permission status
     */
    fun refreshPermissions() {
        permissionManager.updatePermissionStatus()
    }
    
    /**
     * Request all missing permissions using step-by-step approach
     */
    fun requestMissingPermissions(activity: Activity) {
        val nextPermission = permissionStatus.value.nextPermissionToGrant
        if (nextPermission != null) {
            val instructions = permissionManager.getPermissionInstructions(nextPermission)
            _showStepByStepDialog.value = instructions
        } else {
            // Fallback to old system if no next permission is available
            val request = permissionManager.createPermissionRequest()
            if (request != null) {
                _showPermissionDialog.value = request
            }
        }
    }
    
    /**
     * Request a specific permission
     */
    fun requestPermission(activity: Activity, permissionType: PermissionType) {
        permissionManager.requestPermission(activity, permissionType)
        
        // Refresh status after a delay to detect changes
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000)
            refreshPermissions()
        }
    }
    
    /**
     * Dismiss the permission dialog
     */
    fun dismissPermissionDialog() {
        _showPermissionDialog.value = null
    }
    
    /**
     * Dismiss the step-by-step permission dialog
     */
    fun dismissStepByStepDialog() {
        _showStepByStepDialog.value = null
    }
    
    /**
     * Request specific permission from step-by-step dialog
     */
    fun requestPermissionFromDialog(activity: Activity, permissionType: PermissionType) {
        permissionManager.requestPermission(activity, permissionType)
        _showStepByStepDialog.value = null
        
        // Refresh status after a delay to detect changes
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000) // Longer delay for settings navigation
            refreshPermissions()
            
            // Check if we should show the next permission dialog
            val nextPermission = permissionStatus.value.nextPermissionToGrant
            if (nextPermission != null) {
                kotlinx.coroutines.delay(500) // Small delay before showing next dialog
                val instructions = permissionManager.getPermissionInstructions(nextPermission)
                _showStepByStepDialog.value = instructions
            }
        }
    }
    
    /**
     * Dismiss the disclaimer bar temporarily
     */
    fun dismissDisclaimer() {
        _shouldShowDisclaimer.value = false
    }
    
    /**
     * Show disclaimer again (useful when app resumes)
     */
    fun showDisclaimerAgain() {
        _shouldShowDisclaimer.value = true
    }
    
    /**
     * Get detailed information about missing permissions
     */
    fun getMissingPermissionsInfo(): List<MissingPermissionInfo> {
        return permissionManager.getMissingPermissionsInfo()
    }
    
    /**
     * Handle activity resume - refresh permissions and show disclaimer
     */
    fun onActivityResumed() {
        refreshPermissions()
        showDisclaimerAgain()
        
        // Force refresh after a short delay to ensure settings changes are detected
        viewModelScope.launch {
            kotlinx.coroutines.delay(500)
            refreshPermissions()
        }
    }
    
    /**
     * Get user-friendly message for current permission state
     */
    fun getStatusSummary(): String {
        val status = permissionStatus.value
        return when {
            status.hasAllPermissions -> "All permissions granted"
            status.hasCriticalMissing -> "Critical permissions missing - app cannot block"
            !status.hasUsageStats -> "Usage statistics unavailable - showing demo data"
            else -> "Some features may be limited"
        }
    }
    
    /**
     * Check if blocking functionality is available
     */
    fun canBlock(): Boolean {
        return permissionStatus.value.hasBasicFunctionality
    }
    
    /**
     * Check if real usage statistics are available
     */
    fun hasRealUsageStats(): Boolean {
        return permissionStatus.value.hasUsageStats
    }
}