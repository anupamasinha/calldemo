package com.example.calldemo

import android.content.Context
import android.view.ViewGroup
import androidx.core.content.ContextCompat

/**
 * Builder class for creating and configuring CallUIView instances
 * Provides a fluent API for customizing the call interface
 */
class CallUIBuilder(private val context: Context) {
    
    private var config = CallUIConfig()
    private var callUICallbacks: CallUICallbacks? = null
    private var callStateCallback: CallStateCallback? = null
    private var parentView: ViewGroup? = null
    
    // Color configuration methods
    fun backgroundColor(colorRes: Int) = apply {
        config = config.copy(backgroundColor = ContextCompat.getColor(context, colorRes))
    }
    
    fun backgroundColorValue(color: Int) = apply {
        config = config.copy(backgroundColor = color)
    }
    
    fun surfaceColor(colorRes: Int) = apply {
        config = config.copy(surfaceColor = ContextCompat.getColor(context, colorRes))
    }
    
    fun primaryTextColor(colorRes: Int) = apply {
        config = config.copy(primaryTextColor = ContextCompat.getColor(context, colorRes))
    }
    
    fun secondaryTextColor(colorRes: Int) = apply {
        config = config.copy(secondaryTextColor = ContextCompat.getColor(context, colorRes))
    }
    
    fun callButtonColor(colorRes: Int) = apply {
        config = config.copy(callButtonColor = ContextCompat.getColor(context, colorRes))
    }
    
    fun hangupButtonColor(colorRes: Int) = apply {
        config = config.copy(hangupButtonColor = ContextCompat.getColor(context, colorRes))
    }
    
    fun micButtonColor(colorRes: Int) = apply {
        config = config.copy(micButtonColor = ContextCompat.getColor(context, colorRes))
    }
    
    fun speakerButtonColor(colorRes: Int) = apply {
        config = config.copy(speakerButtonColor = ContextCompat.getColor(context, colorRes))
    }
    
    fun disabledButtonColor(colorRes: Int) = apply {
        config = config.copy(disabledButtonColor = ContextCompat.getColor(context, colorRes))
    }
    
    // Text configuration methods
    fun callerNameHint(hint: String) = apply {
        config = config.copy(callerNameHint = hint)
    }
    
    fun callerNameHint(stringRes: Int) = apply {
        config = config.copy(callerNameHint = context.getString(stringRes))
    }
    
    fun initialCallStatus(status: String) = apply {
        config = config.copy(initialCallStatus = status)
    }
    
    fun initialCallStatus(stringRes: Int) = apply {
        config = config.copy(initialCallStatus = context.getString(stringRes))
    }
    
    fun callingText(text: String) = apply {
        config = config.copy(callingText = text)
    }
    
    fun inProgressText(text: String) = apply {
        config = config.copy(inProgressText = text)
    }
    
    fun micTexts(onText: String, offText: String) = apply {
        config = config.copy(micOnText = onText, micOffText = offText)
    }
    
    fun speakerTexts(onText: String, offText: String) = apply {
        config = config.copy(speakerOnText = onText, speakerOffText = offText)
    }
    
    // Behavior configuration methods
    fun allowNameInput(allow: Boolean = true) = apply {
        config = config.copy(allowNameInput = allow)
    }
    
    fun showDuration(show: Boolean = true) = apply {
        config = config.copy(showDuration = show)
    }
    
    fun showStatusLabels(show: Boolean = true) = apply {
        config = config.copy(showStatusLabels = show)
    }
    
    fun enableMicControl(enable: Boolean = true) = apply {
        config = config.copy(enableMicControl = enable)
    }
    
    fun enableSpeakerControl(enable: Boolean = true) = apply {
        config = config.copy(enableSpeakerControl = enable)
    }
    
    // ========== INDIVIDUAL ICON/BUTTON VISIBILITY ==========
    
    /**
     * Show/Hide microphone button icon
     */
    fun showMicButton(show: Boolean = true) = apply {
        config = config.copy(showMicButton = show)
    }
    
    fun hideMicButton() = apply {
        config = config.copy(showMicButton = false)
    }
    
    /**
     * Show/Hide speaker button icon  
     */
    fun showSpeakerButton(show: Boolean = true) = apply {
        config = config.copy(showSpeakerButton = show)
    }
    
    fun hideSpeakerButton() = apply {
        config = config.copy(showSpeakerButton = false)
    }
    
    /**
     * Show/Hide call button icon
     */
    fun showCallButton(show: Boolean = true) = apply {
        config = config.copy(showCallButton = show)
    }
    
    fun hideCallButton() = apply {
        config = config.copy(showCallButton = false)
    }
    
    /**
     * Show/Hide hangup button icon
     */
    fun showHangupButton(show: Boolean = true) = apply {
        config = config.copy(showHangupButton = show)
    }
    
    fun hideHangupButton() = apply {
        config = config.copy(showHangupButton = false)
    }
    
    /**
     * Show/Hide call duration timer
     */
    fun showDurationTimer(show: Boolean = true) = apply {
        config = config.copy(showDuration = show)
    }
    
    fun hideDurationTimer() = apply {
        config = config.copy(showDuration = false)
    }
    
    /**
     * Show/Hide status labels under buttons
     */
    fun showButtonLabels(show: Boolean = true) = apply {
        config = config.copy(showStatusLabels = show)
    }
    
    fun hideButtonLabels() = apply {
        config = config.copy(showStatusLabels = false)
    }
    
    /**
     * Show/Hide caller name input field
     */
    fun showNameInput(show: Boolean = true) = apply {
        config = config.copy(allowNameInput = show)
    }
    
    fun hideNameInput() = apply {
        config = config.copy(allowNameInput = false)
    }
    
    // ========== GROUP VISIBILITY CONTROLS ==========
    
    /**
     * Show/Hide all control buttons (mic, speaker)
     */
    fun showControlButtons(show: Boolean = true) = apply {
        config = config.copy(
            showMicButton = show,
            showSpeakerButton = show
        )
    }
    
    fun hideControlButtons() = apply {
        config = config.copy(
            showMicButton = false,
            showSpeakerButton = false
        )
    }
    
    /**
     * Show/Hide all action buttons (call, hangup)
     */
    fun showActionButtons(show: Boolean = true) = apply {
        config = config.copy(
            showCallButton = show,
            showHangupButton = show
        )
    }
    
    fun hideActionButtons() = apply {
        config = config.copy(
            showCallButton = false,
            showHangupButton = false
        )
    }
    
    /**
     * Show/Hide all buttons
     */
    fun showAllButtons(show: Boolean = true) = apply {
        config = config.copy(
            showMicButton = show,
            showSpeakerButton = show,
            showCallButton = show,
            showHangupButton = show
        )
    }
    
    fun hideAllButtons() = apply {
        config = config.copy(
            showMicButton = false,
            showSpeakerButton = false,
            showCallButton = false,
            showHangupButton = false
        )
    }
    
    /**
     * Show only specific buttons by name
     */
    fun showOnlyButtons(vararg buttons: CallUIButton) = apply {
        // First hide all buttons
        config = config.copy(
            showMicButton = false,
            showSpeakerButton = false,
            showCallButton = false,
            showHangupButton = false
        )
        
        // Then show only specified buttons
        buttons.forEach { button ->
            when (button) {
                CallUIButton.MIC -> config = config.copy(showMicButton = true)
                CallUIButton.SPEAKER -> config = config.copy(showSpeakerButton = true)
                CallUIButton.CALL -> config = config.copy(showCallButton = true)
                CallUIButton.HANGUP -> config = config.copy(showHangupButton = true)
            }
        }
    }
    
    /**
     * Configure button visibility with a lambda
     */
    fun configureButtons(configure: ButtonVisibilityBuilder.() -> Unit) = apply {
        val buttonBuilder = ButtonVisibilityBuilder()
        buttonBuilder.configure()
        
        config = config.copy(
            showMicButton = buttonBuilder.micButton,
            showSpeakerButton = buttonBuilder.speakerButton,
            showCallButton = buttonBuilder.callButton,
            showHangupButton = buttonBuilder.hangupButton
        )
    }
    
    // ========== UI ELEMENT COMBINATIONS ==========
    
    /**
     * Show only essential elements (minimal UI)
     */
    fun essentialElementsOnly() = apply {
        config = config.copy(
            allowNameInput = true,
            showDuration = true,
            showStatusLabels = false,
            showMicButton = false,
            showSpeakerButton = false,
            showCallButton = true,
            showHangupButton = true
        )
    }
    
    /**
     * Show all UI elements (full UI)
     */
    fun allElements() = apply {
        config = config.copy(
            allowNameInput = true,
            showDuration = true,
            showStatusLabels = true,
            showMicButton = true,
            showSpeakerButton = true,
            showCallButton = true,
            showHangupButton = true
        )
    }
    
    // Callback methods
    fun setCallbacks(callbacks: CallUICallbacks) = apply {
        this.callUICallbacks = callbacks
    }
    
    fun setStateCallback(callback: CallStateCallback) = apply {
        this.callStateCallback = callback
    }
    
    // Callback builder methods for convenient inline setup
    fun onCallPressed(action: (String) -> Unit) = apply {
        if (callUICallbacks == null) {
            callUICallbacks = CallUICallbacksBuilder()
        }
        (callUICallbacks as CallUICallbacksBuilder).onCallAction = action
    }
    
    fun onHangupPressed(action: () -> Unit) = apply {
        if (callUICallbacks == null) {
            callUICallbacks = CallUICallbacksBuilder()
        }
        (callUICallbacks as CallUICallbacksBuilder).onHangupAction = action
    }
    
    fun onMicToggle(action: (Boolean) -> Unit) = apply {
        if (callUICallbacks == null) {
            callUICallbacks = CallUICallbacksBuilder()
        }
        (callUICallbacks as CallUICallbacksBuilder).onMicToggleAction = action
    }
    
    fun onSpeakerToggle(action: (Boolean) -> Unit) = apply {
        if (callUICallbacks == null) {
            callUICallbacks = CallUICallbacksBuilder()
        }
        (callUICallbacks as CallUICallbacksBuilder).onSpeakerToggleAction = action
    }
    
    fun onStateChanged(action: (CallState, String) -> Unit) = apply {
        callStateCallback = object : CallStateCallback {
            override fun onCallStateChanged(state: CallState, callerName: String) {
                action(state, callerName)
            }
        }
    }
    
    // Layout parameters
    fun attachTo(parent: ViewGroup) = apply {
        this.parentView = parent
    }
    
    /**
     * Build and return the configured CallUIView
     */
    fun build(): CallUIView {
        val callUIView = CallUIView(context).apply {
            applyConfig(config)
            callUICallbacks?.let { setCallUICallbacks(it) }
            callStateCallback?.let { setCallStateCallback(it) }
        }
        
        // Attach to parent if specified
        parentView?.let { parent ->
            parent.removeAllViews() // Clear existing views
            parent.addView(callUIView)
        }
        
        return callUIView
    }
    
    /**
     * Build and immediately attach to the specified parent
     */
    fun buildAndAttach(parent: ViewGroup): CallUIView {
        return attachTo(parent).build()
    }
    
    /**
     * Create a preset configuration for minimal call UI
     */
    fun minimalUI() = apply {
        allowNameInput(false)
        showStatusLabels(false)
        showMicButton(false)
        showSpeakerButton(false)
    }
    
    /**
     * Create a preset configuration for incoming call UI
     */
    fun incomingCallUI() = apply {
        allowNameInput(false)
        showCallButton(false)
        showHangupButton(true)
        initialCallStatus("Incoming Call")
    }
    
    /**
     * Create a preset configuration for active call UI
     */
    fun activeCallUI() = apply {
        allowNameInput(false)
        showCallButton(false)
        showHangupButton(true)
        enableMicControl(true)
        enableSpeakerControl(true)
    }
    
    /**
     * Apply dark theme colors
     */
    fun darkTheme(): CallUIBuilder {
        backgroundColorValue(ContextCompat.getColor(context, R.color.call_background))
        surfaceColor(R.color.call_surface)
        primaryTextColor(R.color.white)
        secondaryTextColor(R.color.call_gray)
        callButtonColor(R.color.call_green)
        hangupButtonColor(R.color.call_red)
        micButtonColor(R.color.call_blue)
        speakerButtonColor(R.color.call_orange)
        disabledButtonColor(R.color.call_gray)
        return this
    }
    
    /**
     * Apply light theme colors
     */
    fun lightTheme(): CallUIBuilder {
        backgroundColorValue(ContextCompat.getColor(context, R.color.white))
        surfaceColor(R.color.call_light_gray)
        primaryTextColor(R.color.black)
        secondaryTextColor(R.color.call_dark_gray)
        callButtonColor(R.color.call_green)
        hangupButtonColor(R.color.call_red)
        micButtonColor(R.color.call_blue)
        speakerButtonColor(R.color.call_orange)
        disabledButtonColor(R.color.call_gray)
        return this
    }
}

/**
 * Helper class for building callbacks inline
 */
private class CallUICallbacksBuilder : CallUICallbacks {
    var onCallAction: ((String) -> Unit)? = null
    var onHangupAction: (() -> Unit)? = null
    var onMicToggleAction: ((Boolean) -> Unit)? = null
    var onSpeakerToggleAction: ((Boolean) -> Unit)? = null
    
    override fun onCallPressed(callerName: String) {
        onCallAction?.invoke(callerName)
    }
    
    override fun onHangupPressed() {
        onHangupAction?.invoke()
    }
    
    override fun onMicToggle(isEnabled: Boolean) {
        onMicToggleAction?.invoke(isEnabled)
    }
    
    override fun onSpeakerToggle(isEnabled: Boolean) {
        onSpeakerToggleAction?.invoke(isEnabled)
    }
}

/**
 * Helper class for configuring button visibility with DSL syntax
 */
class ButtonVisibilityBuilder {
    var micButton: Boolean = true
    var speakerButton: Boolean = true 
    var callButton: Boolean = true
    var hangupButton: Boolean = true
    
    fun showMic(show: Boolean = true) { micButton = show }
    fun hideMic() { micButton = false }
    
    fun showSpeaker(show: Boolean = true) { speakerButton = show }
    fun hideSpeaker() { speakerButton = false }
    
    fun showCall(show: Boolean = true) { callButton = show }
    fun hideCall() { callButton = false }
    
    fun showHangup(show: Boolean = true) { hangupButton = show }
    fun hideHangup() { hangupButton = false }
    
    fun showAll() {
        micButton = true
        speakerButton = true
        callButton = true  
        hangupButton = true
    }
    
    fun hideAll() {
        micButton = false
        speakerButton = false
        callButton = false
        hangupButton = false
    }
}

/**
 * Extension function for easy builder access
 */
fun Context.callUIBuilder(): CallUIBuilder {
    return CallUIBuilder(this)
}
