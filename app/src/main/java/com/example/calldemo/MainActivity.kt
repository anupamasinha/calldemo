package com.example.calldemo

import android.Manifest
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.widget.Button
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager

/**
 * MainActivity demonstrating the CallUIBuilder pattern
 * Shows how to create different call UI configurations programmatically
 */
class MainActivity : AppCompatActivity() {
    
    // UI Components
    private lateinit var callUIContainer: FrameLayout
    private lateinit var btnDefaultUI: Button
    private lateinit var btnMinimalUI: Button
    private lateinit var btnIncomingUI: Button
    private lateinit var btnActiveUI: Button
    
    // Current CallUIView instance
    private var currentCallUI: CallUIView? = null
    
    // Service for background call notification
    private var callService: CallService? = null
    private var isServiceBound = false
    
    // Permissions
    private val permissionRequestLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val deniedPermissions = permissions.filter { !it.value }.keys
        if (deniedPermissions.isNotEmpty()) {
            Toast.makeText(
                this,
                "Permissions required for call functionality: ${deniedPermissions.joinToString()}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as CallService.CallServiceBinder
            callService = binder.getService()
            isServiceBound = true
        }
        
        override fun onServiceDisconnected(name: ComponentName?) {
            callService = null
            isServiceBound = false
        }
    }
    
    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                CallService.BROADCAST_CALL_STATE_CHANGED -> {
                    val stateOrdinal = intent.getIntExtra(CallService.EXTRA_CALL_STATE, 0)
                    val callerName = intent.getStringExtra(CallService.EXTRA_CALLER_NAME) ?: ""
                    val serviceState = CallService.CallState.values()[stateOrdinal]
                    val uiState = when (serviceState) {
                        CallService.CallState.IDLE -> CallState.IDLE
                        CallService.CallState.CALLING -> CallState.CALLING
                        CallService.CallState.IN_PROGRESS -> CallState.IN_PROGRESS
                    }
                    currentCallUI?.setCallState(uiState, callerName)
                }
                CallService.BROADCAST_CALL_DURATION_UPDATE -> {
                    val duration = intent.getLongExtra(CallService.EXTRA_DURATION, 0L)
                    currentCallUI?.updateDuration(duration)
                }
                CallService.BROADCAST_MIC_STATE_CHANGED -> {
                    val enabled = intent.getBooleanExtra(CallService.EXTRA_MIC_ENABLED, true)
                    currentCallUI?.setMicEnabled(enabled)
                }
                CallService.BROADCAST_SPEAKER_STATE_CHANGED -> {
                    val enabled = intent.getBooleanExtra(CallService.EXTRA_SPEAKER_ENABLED, false)
                    currentCallUI?.setSpeakerEnabled(enabled)
                }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        initializeViews()
        setupClickListeners()
        checkPermissions()
        
        // Create default call UI
        createDefaultCallUI()
        
        // Bind to CallService for background notifications
        val serviceIntent = Intent(this, CallService::class.java)
        bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE)
    }
    
    private fun initializeViews() {
        callUIContainer = findViewById(R.id.callUIContainer)
      //  btnDefaultUI = findViewById(R.id.btnDefaultUI)
       // btnMinimalUI = findViewById(R.id.btnMinimalUI)
      //  btnIncomingUI = findViewById(R.id.btnIncomingUI)
      //  btnActiveUI = findViewById(R.id.btnActiveUI)
    }
    
    private fun setupClickListeners() {
      //  btnDefaultUI.setOnClickListener { createDefaultCallUI() }
//        btnMinimalUI.setOnClickListener { createMinimalCallUI() }
//        btnIncomingUI.setOnClickListener { createIncomingCallUI() }
//        btnActiveUI.setOnClickListener { createActiveCallUI() }
    }
    
    /**
     * Example: Default Call UI with all features
     */
    private fun createDefaultCallUI() {
        currentCallUI = this.callUIBuilder()
            .darkTheme()
            .showDuration(true)
            .showStatusLabels(true)
            .enableMicControl(true)
            .enableSpeakerControl(true)
            .onCallPressed { callerName ->
                startDemoCall(callerName)
            }
            .onHangupPressed {
                endDemoCall()
            }
            .onMicToggle { isEnabled ->
                toggleMicDemo(isEnabled)
            }
            .onSpeakerToggle { isEnabled ->
                toggleSpeakerDemo(isEnabled)
            }
            .onStateChanged { state, callerName ->
                Toast.makeText(this, "Call state: $state", Toast.LENGTH_SHORT).show()
            }
            .buildAndAttach(callUIContainer)
            
        // Explicitly ensure initial IDLE state
        currentCallUI?.setCallState(CallState.IDLE, "")
    }
    
    /**
     * Example: Minimal Call UI with only essential features
     */
    private fun createMinimalCallUI() {
        currentCallUI = this.callUIBuilder()
            .darkTheme()
            .essentialElementsOnly() // Uses new method
            .hideControlButtons() // Hide mic and speaker buttons
            .showOnlyButtons(CallUIButton.CALL, CallUIButton.HANGUP) // Show only call buttons
            .hideDurationTimer() // Hide timer for ultra-minimal look
            .callerNameHint("Quick call")
            .onCallPressed { callerName ->
                startDemoCall(if (callerName.isEmpty()) "Unknown" else callerName)
            }
            .onHangupPressed {
                endDemoCall()
            }
            .buildAndAttach(callUIContainer)
            
        // Explicitly ensure initial IDLE state
        currentCallUI?.setCallState(CallState.IDLE, "")
    }
    
    /**
     * Example: Incoming Call UI configuration
     */
    private fun createIncomingCallUI() {
        currentCallUI = this.callUIBuilder()
            .darkTheme()
            .incomingCallUI()
            .callerNameHint("")
            .initialCallStatus("Incoming Call from John")
            .callButtonColor(R.color.call_green)
            .hangupButtonColor(R.color.call_red)
            .onCallPressed { _ ->
                // Answer call
                startDemoCall("John Doe")
            }
            .onHangupPressed {
                // Reject call
                endDemoCall()
                Toast.makeText(this, "Call rejected", Toast.LENGTH_SHORT).show()
            }
            .onMicToggle { isEnabled ->
                toggleMicDemo(isEnabled)
            }
            .onSpeakerToggle { isEnabled ->
                toggleSpeakerDemo(isEnabled)
            }
            .buildAndAttach(callUIContainer)
            
        // Set incoming call state
        currentCallUI?.setCallerName("John Doe")
        currentCallUI?.setCallState(CallState.CALLING, "John Doe")
    }
    
    /**
     * Example: Active Call UI configuration with custom visibility
     */
    private fun createActiveCallUI() {
        currentCallUI = this.callUIBuilder()
            .lightTheme()
            .allElements() // Show all elements
            .hideNameInput() // Hide name input during active call
            .configureButtons { // Use DSL for button configuration
                hideCall() // No call button during active call
                showHangup()
                showMic()
                showSpeaker()
            }
            .showButtonLabels() // Show status labels
            .showDurationTimer() // Show live timer
            .inProgressText("Call in progress with Alice")
            .micTexts("Muted", "Unmuted")
            .speakerTexts("Speaker On", "Speaker Off")
            .onHangupPressed {
                endDemoCall()
            }
            .onMicToggle { isEnabled ->
                toggleMicDemo(isEnabled)
            }
            .onSpeakerToggle { isEnabled ->
                toggleSpeakerDemo(isEnabled)
            }
            .buildAndAttach(callUIContainer)
            
        // Set active call state
        currentCallUI?.setCallerName("Alice Smith")
        currentCallUI?.setCallState(CallState.IN_PROGRESS, "Alice Smith")
        currentCallUI?.updateDuration(125000) // 2:05
    }
    
    private fun checkPermissions() {
        val permissionsNeeded = mutableListOf<String>()
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.RECORD_AUDIO)
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.MODIFY_AUDIO_SETTINGS)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        if (permissionsNeeded.isNotEmpty()) {
            permissionRequestLauncher.launch(permissionsNeeded.toTypedArray())
        }
    }
    
    /**
     * Call methods using both UI updates and background service
     */
    private fun startDemoCall(callerName: String) {
        val displayName = callerName.ifEmpty { "Unknown" }
        
        // Start the service (let the service handle foreground promotion)
        val intent = Intent(this, CallService::class.java).apply {
            action = CallService.ACTION_START_CALL
            putExtra(CallService.EXTRA_CALLER_NAME, displayName)
        }
        
        // Always use startService to avoid foreground service restrictions
        startService(intent)
        
        Toast.makeText(this, "Call started with $displayName", Toast.LENGTH_SHORT).show()
    }
    
    private fun endDemoCall() {
        // End the background service
        val intent = Intent(this, CallService::class.java).apply {
            action = CallService.ACTION_END_CALL
        }
        startService(intent)
        
        Toast.makeText(this, "Call ended", Toast.LENGTH_SHORT).show()
    }
    
    private fun toggleMicDemo(isEnabled: Boolean) {
        // Toggle through service for notification updates
        val intent = Intent(this, CallService::class.java).apply {
            action = CallService.ACTION_TOGGLE_MIC
        }
        startService(intent)
        
        val status = if (isEnabled) "active" else "muted"
        Toast.makeText(this, "Microphone $status", Toast.LENGTH_SHORT).show()
    }
    
    private fun toggleSpeakerDemo(isEnabled: Boolean) {
        // Toggle through service for notification updates
        val intent = Intent(this, CallService::class.java).apply {
            action = CallService.ACTION_TOGGLE_SPEAKER
        }
        startService(intent)
        
        val status = if (isEnabled) "on" else "off"
        Toast.makeText(this, "Speaker $status", Toast.LENGTH_SHORT).show()
    }
    
    override fun onStart() {
        super.onStart()
        // Register broadcast receiver for service updates
        val filter = IntentFilter().apply {
            addAction(CallService.BROADCAST_CALL_STATE_CHANGED)
            addAction(CallService.BROADCAST_CALL_DURATION_UPDATE)
            addAction(CallService.BROADCAST_MIC_STATE_CHANGED)
            addAction(CallService.BROADCAST_SPEAKER_STATE_CHANGED)
        }
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver, filter)
    }
    
    override fun onStop() {
        super.onStop()
        // Unregister broadcast receiver
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Unbind from service
        if (isServiceBound) {
            unbindService(serviceConnection)
            isServiceBound = false
        }
    }
}