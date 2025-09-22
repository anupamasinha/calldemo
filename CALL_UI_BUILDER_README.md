# CallUIBuilder - Reusable Android Call Interface

A flexible, customizable Android call UI component built with the Builder pattern. Create beautiful call interfaces with minimal code and maximum flexibility.

## 🚀 Features

- **Builder Pattern** - Fluent API for easy configuration
- **Highly Customizable** - Colors, text, behavior, and layout options  
- **Multiple Presets** - Ready-to-use configurations for common scenarios
- **Callback Support** - Handle call actions with simple lambda functions
- **Theme Support** - Built-in dark/light themes with custom color options
- **Accessibility Ready** - Support for screen readers and high contrast modes
- **Foreground Service Integration** - Works seamlessly with Android call services

## 📖 Quick Start

### Basic Usage

```kotlin
// Simple call UI with default settings
val callUI = this.callUIBuilder()
    .darkTheme()
    .onCallPressed { callerName -> 
        startCall(callerName) 
    }
    .onHangupPressed { 
        endCall() 
    }
    .buildAndAttach(containerView)
```

### Advanced Configuration

```kotlin
val callUI = this.callUIBuilder()
    // Theme and colors
    .darkTheme()
    .callButtonColor(R.color.custom_green)
    .hangupButtonColor(R.color.custom_red)
    
    // Text customization
    .callerNameHint("Enter contact name")
    .initialCallStatus("Ready to dial")
    .callingText("Connecting...")
    .inProgressText("Call active")
    
    // Feature toggles
    .showDuration(true)
    .showStatusLabels(true)
    .enableMicControl(true)
    .enableSpeakerControl(true)
    
    // Callbacks
    .onCallPressed { callerName ->
        // Handle call initiation
        Toast.makeText(this, "Calling $callerName", Toast.LENGTH_SHORT).show()
        startCall(callerName)
    }
    .onHangupPressed {
        // Handle call termination
        endCall()
    }
    .onMicToggle { enabled ->
        // Handle mic toggle
        updateMicState(enabled)
    }
    .onSpeakerToggle { enabled ->
        // Handle speaker toggle
        updateSpeakerState(enabled)
    }
    .onStateChanged { state, callerName ->
        // Handle state changes
        logCallState(state, callerName)
    }
    .buildAndAttach(parentContainer)
```

## 🎨 Preset Configurations

### Minimal UI
```kotlin
val minimalUI = callUIBuilder()
    .minimalUI()
    .darkTheme()
    .build()
```

### Incoming Call
```kotlin
val incomingCallUI = callUIBuilder()
    .incomingCallUI()
    .initialCallStatus("Incoming Call")
    .build()
```

### Active Call
```kotlin
val activeCallUI = callUIBuilder()
    .activeCallUI()
    .inProgressText("Call in progress")
    .build()
```

## 🎛️ Configuration Options

### Colors
- `backgroundColor(colorRes)` / `backgroundColorValue(color)` - Set background color
- `surfaceColor(colorRes)` - Input field background
- `primaryTextColor(colorRes)` - Main text color (duration, caller name)
- `secondaryTextColor(colorRes)` - Secondary text (status, hints)
- `callButtonColor(colorRes)` - Green call button color
- `hangupButtonColor(colorRes)` - Red hangup button color
- `micButtonColor(colorRes)` - Microphone button color
- `speakerButtonColor(colorRes)` - Speaker button color
- `disabledButtonColor(colorRes)` - Disabled state color

### Text Customization
- `callerNameHint(text)` - Placeholder text for name input
- `initialCallStatus(text)` - Status text when idle
- `callingText(text)` - Text shown while connecting
- `inProgressText(text)` - Text shown during active call
- `micTexts(onText, offText)` - Labels for mic states
- `speakerTexts(onText, offText)` - Labels for speaker states

### Behavior Control
- `allowNameInput(Boolean)` - Show/hide caller name input
- `showDuration(Boolean)` - Show/hide call duration timer
- `showStatusLabels(Boolean)` - Show/hide mic/speaker status labels
- `enableMicControl(Boolean)` - Enable/disable mic toggle functionality
- `enableSpeakerControl(Boolean)` - Enable/disable speaker toggle functionality

### Button Visibility
- `showMicButton(Boolean)` - Show/hide microphone button
- `showSpeakerButton(Boolean)` - Show/hide speaker button
- `showCallButton(Boolean)` - Show/hide call button
- `showHangupButton(Boolean)` - Show/hide hangup button

## 🔧 Callback Interface

```kotlin
interface CallUICallbacks {
    fun onCallPressed(callerName: String)
    fun onHangupPressed()
    fun onMicToggle(isEnabled: Boolean)
    fun onSpeakerToggle(isEnabled: Boolean)
}

interface CallStateCallback {
    fun onCallStateChanged(state: CallState, callerName: String)
}
```

## 🎭 Call States

```kotlin
enum class CallState {
    IDLE,        // Ready to make a call
    CALLING,     // Connecting/dialing
    IN_PROGRESS  // Call is active
}
```

## 💡 Usage Examples

### Conference Call UI
```kotlin
val conferenceUI = callUIBuilder()
    .darkTheme()
    .callerNameHint("Conference Room")
    .initialCallStatus("Conference Call")
    .micTexts("Mute", "Unmute")
    .enableMicControl(true)
    .onCallPressed { _ -> joinConference() }
    .build()
```

### Emergency Call UI
```kotlin
val emergencyUI = callUIBuilder()
    .backgroundColorValue(Color.RED)
    .allowNameInput(false)
    .showMicButton(false)
    .showSpeakerButton(false)
    .initialCallStatus("Emergency")
    .onCallPressed { _ -> callEmergencyServices() }
    .build()
```

### VoIP Call UI
```kotlin
val voipUI = callUIBuilder()
    .lightTheme()
    .callerNameHint("VoIP Call")
    .callingText("Connecting via internet...")
    .micTexts("Muted", "Active")
    .onCallPressed { name -> startVoIPCall(name) }
    .build()
```

## 🔄 Runtime Updates

Update the UI state dynamically:

```kotlin
// Update call state
callUI.setCallState(CallState.IN_PROGRESS, "John Doe")

// Update duration (called every second during active call)
callUI.updateDuration(durationInMillis)

// Update controls
callUI.setMicEnabled(false)
callUI.setSpeakerEnabled(true)

// Set caller name
callUI.setCallerName("Jane Smith")
```

## 🎨 Theming

### Built-in Themes
```kotlin
// Dark theme (default)
callUIBuilder().darkTheme()

// Light theme
callUIBuilder().lightTheme()
```

### Custom Theme
```kotlin
callUIBuilder()
    .backgroundColorValue(customBackgroundColor)
    .primaryTextColor(R.color.custom_primary)
    .secondaryTextColor(R.color.custom_secondary)
    .callButtonColor(R.color.brand_green)
    .hangupButtonColor(R.color.brand_red)
```

## 🔧 Integration with CallService

```kotlin
class MainActivity : AppCompatActivity() {
    private var callUI: CallUIView? = null
    
    private fun setupCallUI() {
        callUI = callUIBuilder()
            .darkTheme()
            .onCallPressed { callerName ->
                // Start foreground service
                val intent = Intent(this, CallService::class.java).apply {
                    action = CallService.ACTION_START_CALL
                    putExtra(CallService.EXTRA_CALLER_NAME, callerName)
                }
                startForegroundService(intent)
            }
            .onHangupPressed {
                // End call service
                val intent = Intent(this, CallService::class.java).apply {
                    action = CallService.ACTION_END_CALL
                }
                startService(intent)
            }
            .buildAndAttach(containerView)
    }
    
    // Update UI when service broadcasts state changes
    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                CallService.BROADCAST_CALL_STATE_CHANGED -> {
                    val state = intent.getIntExtra(CallService.EXTRA_CALL_STATE, 0)
                    val callerName = intent.getStringExtra(CallService.EXTRA_CALLER_NAME) ?: ""
                    callUI?.setCallState(CallState.values()[state], callerName)
                }
                CallService.BROADCAST_CALL_DURATION_UPDATE -> {
                    val duration = intent.getLongExtra(CallService.EXTRA_DURATION, 0L)
                    callUI?.updateDuration(duration)
                }
            }
        }
    }
}
```

## 📱 Responsive Design

The CallUIView automatically adapts to different screen sizes and orientations. All dimensions use dp units and the layout uses ConstraintLayout for optimal flexibility.

## ♿ Accessibility

- Content descriptions for all buttons
- High contrast color options
- Large touch targets (48dp minimum)
- Screen reader compatible
- Keyboard navigation support

## 🔐 Permissions

Required permissions are handled by the parent activity:
- `RECORD_AUDIO` - For microphone access
- `MODIFY_AUDIO_SETTINGS` - For speaker/earpiece control
- `FOREGROUND_SERVICE` - For persistent call service
- `POST_NOTIFICATIONS` - For call notifications (Android 13+)

## 🏗️ Architecture

```
CallUIBuilder
├── CallUIConfig (data class)
├── CallUIView (custom view)
├── CallUICallbacks (interface)
└── CallStateCallback (interface)
```

The builder creates a configuration object that's applied to a custom view. The view handles all UI logic and communicates back through callback interfaces.

## 🚀 Best Practices

1. **Always set callbacks** - Handle user interactions appropriately
2. **Use presets** - Start with `minimalUI()`, `incomingCallUI()`, or `activeCallUI()`
3. **Theme consistently** - Use `darkTheme()` or `lightTheme()` as base
4. **Update state** - Keep UI in sync with actual call state
5. **Handle permissions** - Check audio permissions before showing UI
6. **Test accessibility** - Verify with screen readers and high contrast

---

Built with ❤️ for Android developers who need flexible call interfaces.
