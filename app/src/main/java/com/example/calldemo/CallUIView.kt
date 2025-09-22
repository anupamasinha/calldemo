package com.example.calldemo

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.concurrent.TimeUnit

/**
 * Custom Call UI View that encapsulates all call interface functionality
 */
class CallUIView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    // UI Components
    private lateinit var etCallerName: EditText
    private lateinit var tvCallStatus: TextView
    private lateinit var tvCallDuration: TextView
    private lateinit var fabMicToggle: FloatingActionButton
    private lateinit var fabSpeakerToggle: FloatingActionButton
    private lateinit var fabCallAnswer: FloatingActionButton
    private lateinit var fabHangup: FloatingActionButton
    private lateinit var tvMicStatus: TextView
    private lateinit var tvSpeakerStatus: TextView

    // State
    private var currentCallState = CallState.IDLE
    private var isMicEnabled = true
    private var isSpeakerEnabled = false
    private var config = CallUIConfig()
    
    // Callbacks
    private var callUICallbacks: CallUICallbacks? = null
    private var callStateCallback: CallStateCallback? = null

    init {
        initializeView()
    }

    private fun initializeView() {
        // Inflate the layout
        val inflater = LayoutInflater.from(context)
        inflater.inflate(R.layout.call_ui_layout, this, true)
        
        // Initialize views
        etCallerName = findViewById(R.id.etCallerName)
        tvCallStatus = findViewById(R.id.tvCallStatus)
        tvCallDuration = findViewById(R.id.tvCallDuration)
        fabMicToggle = findViewById(R.id.fabMicToggle)
        fabSpeakerToggle = findViewById(R.id.fabSpeakerToggle)
        fabCallAnswer = findViewById(R.id.fabCallAnswer)
        fabHangup = findViewById(R.id.fabHangup)
        tvMicStatus = findViewById(R.id.tvMicStatus)
        tvSpeakerStatus = findViewById(R.id.tvSpeakerStatus)
        
        setupClickListeners()
        updateUI()
        
        // Ensure initial IDLE state is properly applied
        updateCallState()
    }

    private fun setupClickListeners() {
        fabCallAnswer.setOnClickListener {
            val callerName = etCallerName.text.toString().trim()
//            if (callerName.isEmpty() && config.allowNameInput) {
//                Toast.makeText(context, "Please enter caller name", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
            callUICallbacks?.onCallPressed(callerName)
        }

        fabHangup.setOnClickListener {
            callUICallbacks?.onHangupPressed()
        }

        fabMicToggle.setOnClickListener {
            if (config.enableMicControl) {
                isMicEnabled = !isMicEnabled
                updateMicState()
                callUICallbacks?.onMicToggle(isMicEnabled)
            }
        }

        fabSpeakerToggle.setOnClickListener {
            if (config.enableSpeakerControl) {
                isSpeakerEnabled = !isSpeakerEnabled
                updateSpeakerState()
                callUICallbacks?.onSpeakerToggle(isSpeakerEnabled)
            }
        }
    }

    /**
     * Apply configuration to the UI
     */
    fun applyConfig(newConfig: CallUIConfig) {
        config = newConfig
        updateUI()
        updateColors()
        updateTexts()
        updateVisibility()
    }

    private fun updateUI() {
        updateCallState()
        updateMicState()
        updateSpeakerState()
    }

    private fun updateColors() {
        // Background colors
        config.backgroundColor?.let { 
            setBackgroundColor(it)
        }
        
        config.surfaceColor?.let { color ->
            etCallerName.setBackgroundColor(color)
        }
        
        // Text colors
        config.primaryTextColor?.let { color ->
            tvCallDuration.setTextColor(color)
        }
        
        config.secondaryTextColor?.let { color ->
            tvCallStatus.setTextColor(color)
            etCallerName.setTextColor(color)
        }
        
        // Button colors
        config.callButtonColor?.let { color ->
            fabCallAnswer.backgroundTintList = ColorStateList.valueOf(color)
        }
        
        config.hangupButtonColor?.let { color ->
            fabHangup.backgroundTintList = ColorStateList.valueOf(color)
        }
    }

    private fun updateTexts() {
        config.callerNameHint?.let { 
            etCallerName.hint = it 
        }
        
        config.initialCallStatus?.let { 
            tvCallStatus.text = it 
        }
        
        updateStatusLabels()
    }

    private fun updateVisibility() {
       // etCallerName.visibility = if (config.allowNameInput) View.VISIBLE else View.GONE
        tvCallDuration.visibility = if (config.showDuration) View.VISIBLE else View.GONE
        tvMicStatus.visibility = if (config.showStatusLabels) View.VISIBLE else View.GONE
        tvSpeakerStatus.visibility = if (config.showStatusLabels) View.VISIBLE else View.GONE
        fabMicToggle.visibility = if (config.showMicButton) View.VISIBLE else View.GONE
        fabSpeakerToggle.visibility = if (config.showSpeakerButton) View.VISIBLE else View.GONE
        fabCallAnswer.visibility = if (config.showCallButton) View.VISIBLE else View.GONE
        fabHangup.visibility = if (config.showHangupButton) View.VISIBLE else View.GONE
    }

    /**
     * Update call state
     */
    fun setCallState(state: CallState, callerName: String = "") {
        currentCallState = state
        callStateCallback?.onCallStateChanged(state, callerName)
        updateCallState(callerName)
    }

    private fun updateCallState(callerName: String = "") {
        when (currentCallState) {
            CallState.IDLE -> {
                tvCallStatus.text = config.initialCallStatus ?: context.getString(R.string.call)
                fabCallAnswer.visibility = if (config.showCallButton) View.VISIBLE else View.GONE
                fabHangup.visibility = View.GONE
             //   etCallerName.isEnabled = true
            }
            CallState.CALLING -> {
                tvCallStatus.text = config.callingText ?: context.getString(R.string.outgoing_call)
                fabCallAnswer.visibility = View.GONE
                fabHangup.visibility = if (config.showHangupButton) View.VISIBLE else View.GONE
                etCallerName.isEnabled = false
                if (callerName.isNotEmpty()) {
                  //  etCallerName.setText(callerName)
                }
            }
            CallState.IN_PROGRESS -> {
                tvCallStatus.text = config.inProgressText ?: context.getString(R.string.call_in_progress)
                fabCallAnswer.visibility = View.GONE
                fabHangup.visibility = if (config.showHangupButton) View.VISIBLE else View.GONE
               // etCallerName.isEnabled = false
            }
        }
    }

    /**
     * Update call duration display
     */
    fun updateDuration(duration: Long) {
        if (config.showDuration) {
            val minutes = TimeUnit.MILLISECONDS.toMinutes(duration)
            val seconds = TimeUnit.MILLISECONDS.toSeconds(duration) % 60
            tvCallDuration.text = String.format("%02d:%02d", minutes, seconds)
        }
    }

    /**
     * Set microphone state
     */
    fun setMicEnabled(enabled: Boolean) {
        isMicEnabled = enabled
        updateMicState()
    }

    private fun updateMicState() {
        val micColor = if (isMicEnabled) {
            config.micButtonColor ?: ContextCompat.getColor(context, R.color.call_blue)
        } else {
            config.disabledButtonColor ?: ContextCompat.getColor(context, R.color.call_gray)
        }
        
        fabMicToggle.setImageResource(if (isMicEnabled) R.drawable.ic_mic_on else R.drawable.ic_mic_off)
        fabMicToggle.backgroundTintList = ColorStateList.valueOf(micColor)
        
        val statusText = if (isMicEnabled) {
            config.micOnText ?: context.getString(R.string.mic_on)
        } else {
            config.micOffText ?: context.getString(R.string.mic_off)
        }
        
        tvMicStatus.text = statusText
        tvMicStatus.setTextColor(micColor)
    }

    /**
     * Set speaker state
     */
    fun setSpeakerEnabled(enabled: Boolean) {
        isSpeakerEnabled = enabled
        updateSpeakerState()
    }

    private fun updateSpeakerState() {
        val speakerColor = if (isSpeakerEnabled) {
            config.speakerButtonColor ?: ContextCompat.getColor(context, R.color.call_orange)
        } else {
            config.disabledButtonColor ?: ContextCompat.getColor(context, R.color.call_gray)
        }
        
        fabSpeakerToggle.setImageResource(if (isSpeakerEnabled) R.drawable.ic_speaker_on else R.drawable.ic_speaker_off)
        fabSpeakerToggle.backgroundTintList = ColorStateList.valueOf(speakerColor)
        
        val statusText = if (isSpeakerEnabled) {
            config.speakerOnText ?: context.getString(R.string.speaker_on)
        } else {
            config.speakerOffText ?: context.getString(R.string.speaker_off)
        }
        
        tvSpeakerStatus.text = statusText
        tvSpeakerStatus.setTextColor(speakerColor)
    }

    private fun updateStatusLabels() {
        updateMicState()
        updateSpeakerState()
    }

    /**
     * Set callback for UI interactions
     */
    fun setCallUICallbacks(callbacks: CallUICallbacks) {
        this.callUICallbacks = callbacks
    }

    /**
     * Set callback for call state changes
     */
    fun setCallStateCallback(callback: CallStateCallback) {
        this.callStateCallback = callback
    }

    /**
     * Get current caller name
     */
    fun getCallerName(): String = etCallerName.text.toString().trim()

    /**
     * Set caller name
     */
    fun setCallerName(name: String) {
        etCallerName.setText(name)
    }

    /**
     * Get current call state
     */
    fun getCallState(): CallState = currentCallState

    /**
     * Check if mic is enabled
     */
    fun isMicEnabled(): Boolean = isMicEnabled

    /**
     * Check if speaker is enabled
     */
    fun isSpeakerEnabled(): Boolean = isSpeakerEnabled
}
