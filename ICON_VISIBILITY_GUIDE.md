# 🎨 CallUI Builder - Complete Icon & Element Visibility Control

Your CallUIBuilder now has **comprehensive show/hide support** for all icons and UI elements! Control every aspect of your call interface with simple, intuitive methods.

## 🎯 **What's New**

### ✅ **Individual Icon Control**
Control each button/icon individually with dedicated methods

### ✅ **Group Visibility Control** 
Show/hide related elements together (control buttons, action buttons, etc.)

### ✅ **Smart Presets**
Ready-to-use configurations for common scenarios

### ✅ **DSL Configuration**
Advanced configuration using Domain Specific Language syntax

### ✅ **Convenience Methods**
Both `show()` and `hide()` methods for every element

---

## 📱 **Individual Icon/Element Control**

### **Button Icons:**
```kotlin
// Microphone button
.showMicButton() / .hideMicButton()
.showMicButton(false) // Same as hide

// Speaker button  
.showSpeakerButton() / .hideSpeakerButton()

// Call button (green)
.showCallButton() / .hideCallButton()

// Hangup button (red)
.showHangupButton() / .hideHangupButton()
```

### **UI Elements:**
```kotlin
// Duration timer (00:00 display)
.showDurationTimer() / .hideDurationTimer()

// Status labels under buttons ("Mic On", "Speaker Off")
.showButtonLabels() / .hideButtonLabels()

// Caller name input field
.showNameInput() / .hideNameInput()
```

---

## 🎛️ **Group Visibility Control**

### **Control Buttons (Mic + Speaker):**
```kotlin
.showControlButtons()    // Show both mic and speaker
.hideControlButtons()    // Hide both mic and speaker
```

### **Action Buttons (Call + Hangup):**
```kotlin
.showActionButtons()     // Show both call and hangup
.hideActionButtons()     // Hide both call and hangup
```

### **All Buttons:**
```kotlin
.showAllButtons()        // Show all 4 buttons
.hideAllButtons()        // Hide all 4 buttons
```

---

## 🎯 **Smart Show-Only Methods**

### **Show Only Specific Buttons:**
```kotlin
// Emergency call - only hangup button
.showOnlyButtons(CallUIButton.HANGUP)

// Basic call - only call and hangup
.showOnlyButtons(CallUIButton.CALL, CallUIButton.HANGUP)

// Active call controls - mic, speaker, hangup
.showOnlyButtons(CallUIButton.MIC, CallUIButton.SPEAKER, CallUIButton.HANGUP)

// All buttons
.showOnlyButtons(CallUIButton.MIC, CallUIButton.SPEAKER, CallUIButton.CALL, CallUIButton.HANGUP)
```

---

## 🔧 **DSL Configuration (Advanced)**

Configure buttons with a clean, readable syntax:

```kotlin
callUIBuilder()
    .configureButtons {
        showMic()      // Show microphone
        hideSpeaker()  // Hide speaker
        showCall()     // Show call button
        hideHangup()   // Hide hangup button
    }
    .build()
```

### **DSL Methods:**
```kotlin
configureButtons {
    showMic() / hideMic()
    showSpeaker() / hideSpeaker() 
    showCall() / hideCall()
    showHangup() / hideHangup()
    showAll()      // Show all buttons
    hideAll()      // Hide all buttons
}
```

---

## 🎨 **Preset Configurations**

### **Essential Elements Only:**
```kotlin
.essentialElementsOnly()
// Shows: name input, duration, call button, hangup button
// Hides: mic, speaker, status labels
```

### **All Elements:**
```kotlin
.allElements()
// Shows: everything (name input, duration, all buttons, labels)
```

---

## 💡 **Usage Examples**

### **1. Emergency Call UI (Red Button Only):**
```kotlin
val emergencyUI = callUIBuilder()
    .darkTheme()
    .showOnlyButtons(CallUIButton.HANGUP)
    .hideNameInput()
    .hideDurationTimer()
    .hideButtonLabels()
    .hangupButtonColor(R.color.call_red)
    .initialCallStatus("Emergency Call")
    .onHangupPressed { endEmergencyCall() }
    .build()
```

### **2. Incoming Call Screen (Answer/Decline):**
```kotlin
val incomingUI = callUIBuilder()
    .darkTheme()
    .showOnlyButtons(CallUIButton.CALL, CallUIButton.HANGUP)
    .hideNameInput()
    .showDurationTimer()
    .hideButtonLabels()
    .callButtonColor(R.color.call_green)  // Answer
    .hangupButtonColor(R.color.call_red)  // Decline
    .build()
```

### **3. Active Call Controls:**
```kotlin
val activeCallUI = callUIBuilder()
    .lightTheme()
    .configureButtons {
        showMic()
        showSpeaker() 
        hideCall()     // No call button during active call
        showHangup()
    }
    .hideNameInput()
    .showDurationTimer()
    .showButtonLabels()
    .build()
```

### **4. Conference Call UI:**
```kotlin
val conferenceUI = callUIBuilder()
    .darkTheme()
    .showControlButtons()    // Mic + Speaker only
    .hideActionButtons()     // No call/hangup during conference
    .showDurationTimer()
    .showButtonLabels()
    .callerNameHint("Conference Room")
    .build()
```

### **5. Audio-Only Mode (No Visual Buttons):**
```kotlin
val audioOnlyUI = callUIBuilder()
    .darkTheme()
    .hideAllButtons()
    .showDurationTimer()
    .hideButtonLabels()
    .hideNameInput()
    .initialCallStatus("Audio Only")
    .build()
```

### **6. Minimal Dialer (Call Button Only):**
```kotlin
val minimalDialer = callUIBuilder()
    .lightTheme()
    .essentialElementsOnly()
    .showOnlyButtons(CallUIButton.CALL)
    .hideDurationTimer()
    .hideButtonLabels()
    .build()
```

### **7. Voice Assistant Mode (Mic Only):**
```kotlin
val voiceAssistantUI = callUIBuilder()
    .darkTheme()
    .showOnlyButtons(CallUIButton.MIC)
    .hideNameInput()
    .hideDurationTimer()
    .showButtonLabels()
    .micTexts("Listening", "Muted")
    .build()
```

### **8. Hands-Free Mode (Speaker Controls):**
```kotlin
val handsFreeUI = callUIBuilder()
    .darkTheme()
    .showControlButtons()  // Mic + Speaker
    .hideActionButtons()   // No call/hangup buttons
    .showDurationTimer()
    .hideNameInput()
    .initialCallStatus("Hands-Free Mode")
    .build()
```

---

## 🔄 **Dynamic Visibility Changes**

You can also change visibility at runtime:

```kotlin
// Get the current CallUIView
val callUI = callUIBuilder().build()

// Change visibility after creation through configuration updates
val newConfig = CallUIConfig(
    showMicButton = false,
    showSpeakerButton = true,
    showCallButton = true,
    showHangupButton = false
)
callUI.applyConfig(newConfig)
```

---

## 📋 **All Available Visibility Methods**

### **Individual Controls:**
- `showMicButton()` / `hideMicButton()`
- `showSpeakerButton()` / `hideSpeakerButton()`  
- `showCallButton()` / `hideCallButton()`
- `showHangupButton()` / `hideHangupButton()`
- `showDurationTimer()` / `hideDurationTimer()`
- `showButtonLabels()` / `hideButtonLabels()`
- `showNameInput()` / `hideNameInput()`

### **Group Controls:**
- `showControlButtons()` / `hideControlButtons()`
- `showActionButtons()` / `hideActionButtons()`
- `showAllButtons()` / `hideAllButtons()`

### **Smart Controls:**
- `showOnlyButtons(CallUIButton...)`
- `configureButtons { ... }`
- `essentialElementsOnly()`
- `allElements()`

---

## 🎯 **Button Types Enum**
```kotlin
enum class CallUIButton {
    MIC,        // Microphone button
    SPEAKER,    // Speaker button
    CALL,       // Call/Answer button (green)
    HANGUP      // Hangup button (red)
}
```

---

## 🚀 **Benefits**

### ✅ **Complete Control**
Show/hide any combination of icons and elements

### ✅ **Clean API**
Intuitive method names with both show() and hide() variants

### ✅ **Flexible Configuration**
Multiple ways to achieve the same result (individual, group, DSL, presets)

### ✅ **Runtime Updates**
Change visibility dynamically as call states change

### ✅ **Use Case Optimized**
Preset configurations for common scenarios

---

## 💡 **Best Practices**

1. **Start with presets** - Use `essentialElementsOnly()` or `allElements()` as base
2. **Use group methods** - `showControlButtons()` instead of individual show calls
3. **Combine approaches** - Mix presets with individual customization
4. **Consider use case** - Match button visibility to call state (incoming, active, etc.)
5. **Test combinations** - Verify UI looks good with your chosen visibility settings

---

Your CallUIBuilder now gives you **complete control** over every icon and UI element! Create exactly the call interface you need for any scenario. 🎨📞✨
