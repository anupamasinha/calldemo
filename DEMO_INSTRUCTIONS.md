# Call UI Builder - Demo Instructions

## 🎯 Demo Mode

This demo version shows the CallUIBuilder functionality without requiring actual call permissions or services. Perfect for testing and demonstration!

## 🕒 How It Works

### Call Button Behavior:
1. **Click Call Button** → Starts a local timer
2. **Shows "Calling..." for 2 seconds** → Simulates connection
3. **Switches to "Call in progress"** → Timer starts counting
4. **Hangup Button appears** → Call button hides
5. **Click Hangup** → Stops timer and resets UI

### Timer Display:
- Duration shows in **MM:SS** format (e.g., 01:23)
- Updates every second during "call"
- Resets to 00:00 when call ends

## 🎨 Demo UI Configurations

### 1. Default UI
- Full-featured interface
- Name input field
- All controls (mic, speaker, call, hangup)
- Status labels

### 2. Minimal UI
- Essential features only
- No status labels
- No mic/speaker buttons
- Quick call functionality

### 3. Incoming UI
- Simulates incoming call from "John Doe"
- Answer/Decline buttons
- Pre-filled caller name

### 4. Active UI
- Light theme
- Simulates ongoing call with "Alice Smith" 
- Shows 2:05 duration
- All audio controls enabled

## 🎛️ Interactive Features

### Mic Toggle:
- **Blue** = Microphone active
- **Gray** = Microphone muted
- Click to toggle state
- Toast message confirms action

### Speaker Toggle:
- **Orange** = Speaker on
- **Gray** = Speaker off (earpiece)
- Click to toggle state
- Toast message confirms action

## ⚡ Quick Demo Steps

1. **Launch app** → See default call UI
2. **Enter name** → Type any caller name
3. **Tap green call button** → Timer starts
4. **Watch duration count** → Updates every second
5. **Try mic/speaker** → Toggle buttons change color
6. **Tap red hangup** → Timer stops, UI resets
7. **Switch UI styles** → Use bottom buttons

## 🔄 Switch Between Styles

Bottom buttons let you test different configurations:
- **Default** → Full-featured interface
- **Minimal** → Simple call only
- **Incoming** → Incoming call simulation  
- **Active** → Ongoing call simulation

## 🎯 Testing Features

### What You Can Test:
✅ **UI Layout** - All button positions and sizing  
✅ **Color Themes** - Dark/light theme switching  
✅ **Button States** - Active/inactive visual feedback  
✅ **Timer Functionality** - Duration counting and formatting  
✅ **State Management** - Call states (idle → calling → active)  
✅ **User Interactions** - All button clicks and responses  
✅ **Text Customization** - Different labels and hints  
✅ **Responsive Design** - Works on different screen sizes  

### Demo Limitations:
❌ No actual audio calls  
❌ No real microphone/speaker control  
❌ No foreground service (not needed for demo)  
❌ No call notifications  

## 🛠️ For Developers

This demo showcases the **CallUIBuilder pattern** capabilities:

```kotlin
// The timer demo uses simple local state
private var callStartTime = 0L
private var isCallActive = false
private var timerHandler = Handler(Looper.getMainLooper())

// Instead of service calls, uses local methods
.onCallPressed { name -> startDemoCall(name) }
.onHangupPressed { endDemoCall() }
```

To integrate with real calling:
1. Uncomment service integration code
2. Replace demo methods with actual call service methods
3. Add required permissions to manifest
4. Handle audio routing and call states

## 📱 Perfect For:

- **UI/UX Testing** - Visual design validation
- **Demo Presentations** - Showcasing call interface  
- **Development** - Testing builder configurations
- **Training** - Understanding builder pattern usage
- **Prototyping** - Rapid UI iteration

---

**Ready to test?** Just run the app and start clicking! 🚀
