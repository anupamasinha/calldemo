package com.example.calldemo

/**
 * Callback interfaces for Call UI interactions
 */
interface CallUICallbacks {
    
    /**
     * Called when the call button is pressed
     * @param callerName The name entered in the caller field
     */
    fun onCallPressed(callerName: String)
    
    /**
     * Called when the hangup button is pressed
     */
    fun onHangupPressed()
    
    /**
     * Called when the microphone toggle is pressed
     * @param isEnabled Current state of the microphone
     */
    fun onMicToggle(isEnabled: Boolean)
    
    /**
     * Called when the speaker toggle is pressed
     * @param isEnabled Current state of the speaker
     */
    fun onSpeakerToggle(isEnabled: Boolean)
}

/**
 * Call state callback interface
 */
interface CallStateCallback {
    /**
     * Called when call state changes
     */
    fun onCallStateChanged(state: CallState, callerName: String)
}

/**
 * Call states for the UI
 */
enum class CallState {
    IDLE,
    CALLING, 
    IN_PROGRESS
}

/**
 * Enum for button types in CallUI
 */
enum class CallUIButton {
    MIC,
    SPEAKER, 
    CALL,
    HANGUP
}

/**
 * Configuration class for Call UI customization
 */
data class CallUIConfig(
    // Colors
    val backgroundColor: Int? = null,
    val surfaceColor: Int? = null,
    val primaryTextColor: Int? = null,
    val secondaryTextColor: Int? = null,
    val callButtonColor: Int? = null,
    val hangupButtonColor: Int? = null,
    val micButtonColor: Int? = null,
    val speakerButtonColor: Int? = null,
    val disabledButtonColor: Int? = null,
    
    // Text customization
    val callerNameHint: String? = null,
    val initialCallStatus: String? = null,
    val callingText: String? = null,
    val inProgressText: String? = null,
    val micOnText: String? = null,
    val micOffText: String? = null,
    val speakerOnText: String? = null,
    val speakerOffText: String? = null,
    
    // Behavior settings
    val allowNameInput: Boolean = true,
    val showDuration: Boolean = true,
    val showStatusLabels: Boolean = true,
    val enableMicControl: Boolean = true,
    val enableSpeakerControl: Boolean = true,
    
    // Button visibility
    val showMicButton: Boolean = true,
    val showSpeakerButton: Boolean = true,
    val showCallButton: Boolean = true,
    val showHangupButton: Boolean = true
)
