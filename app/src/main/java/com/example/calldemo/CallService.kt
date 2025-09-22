package com.example.calldemo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Binder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import android.widget.RemoteViews
import java.util.concurrent.TimeUnit

class CallService : Service() {
    
    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "call_service_channel"
        
        // Actions
        const val ACTION_START_CALL = "com.example.calldemo.START_CALL"
        const val ACTION_END_CALL = "com.example.calldemo.END_CALL"
        const val ACTION_TOGGLE_MIC = "com.example.calldemo.TOGGLE_MIC"
        const val ACTION_TOGGLE_SPEAKER = "com.example.calldemo.TOGGLE_SPEAKER"
        const val ACTION_RETURN_TO_APP = "com.example.calldemo.RETURN_TO_APP"
        
        // Request codes for pending intents
        private const val REQ_CODE_HANGUP = 100
        private const val REQ_CODE_MIC = 101
        private const val REQ_CODE_SPEAKER = 102
        private const val REQ_CODE_RETURN = 103
        
        // Broadcast actions
        const val BROADCAST_CALL_STATE_CHANGED = "com.example.calldemo.CALL_STATE_CHANGED"
        const val BROADCAST_CALL_DURATION_UPDATE = "com.example.calldemo.CALL_DURATION_UPDATE"
        const val BROADCAST_MIC_STATE_CHANGED = "com.example.calldemo.MIC_STATE_CHANGED"
        const val BROADCAST_SPEAKER_STATE_CHANGED = "com.example.calldemo.SPEAKER_STATE_CHANGED"
        
        // Extra keys
        const val EXTRA_CALL_STATE = "call_state"
        const val EXTRA_CALLER_NAME = "caller_name"
        const val EXTRA_DURATION = "duration"
        const val EXTRA_MIC_ENABLED = "mic_enabled"
        const val EXTRA_SPEAKER_ENABLED = "speaker_enabled"
    }
    
    enum class CallState {
        IDLE, CALLING, IN_PROGRESS
    }
    
    private val binder = CallServiceBinder()
    private lateinit var notificationManager: NotificationManager
    private lateinit var audioManager: AudioManager
    
    // Call state
    private var currentCallState = CallState.IDLE
    private var callerName = ""
    private var callStartTime = 0L
    private var isMicEnabled = true
    private var isSpeakerEnabled = false
    
    // Timer
    private val handler = Handler(Looper.getMainLooper())
    private var durationRunnable: Runnable? = null
    
    inner class CallServiceBinder : Binder() {
        fun getService(): CallService = this@CallService
    }
    
    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        createNotificationChannel()
    }
    
    override fun onBind(intent: Intent?): IBinder {
        return binder
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_CALL -> {
                val name = intent.getStringExtra(EXTRA_CALLER_NAME) ?: ""
                
                // For Android 12+, try to start foreground immediately in onStartCommand
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    try {
                        // Set basic call info for notification
                        callerName = name
                        currentCallState = CallState.CALLING
                        callStartTime = System.currentTimeMillis()
                        // Create and start with simple notification
                        startForeground(NOTIFICATION_ID, createSimpleNotification())
                    } catch (e: Exception) {
                        android.util.Log.w("CallService", "Could not start foreground in onStartCommand: ${e.message}")
                    }
                }
                
                startCall(name)
            }
            ACTION_END_CALL -> {
                endCall()
            }
            ACTION_TOGGLE_MIC -> {
                toggleMic()
                updateNotification()
            }
            ACTION_TOGGLE_SPEAKER -> {
                toggleSpeaker()
                updateNotification()
            }
            ACTION_RETURN_TO_APP -> {
                returnToApp()
            }
        }
        return START_STICKY
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.call_service_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.call_service_channel_description)
                setSound(null, null)
                enableVibration(false)
                setShowBadge(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createBasicNotification(callerName: String): Notification {
        val displayName = if (callerName.isNotEmpty()) callerName else "Unknown"
        
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Starting call...")
            .setContentText(displayName)
            .setSmallIcon(R.drawable.ic_call)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .build()
    }
    
    private fun createSimpleNotification(): Notification {
        // Get current duration
        val duration = if (currentCallState == CallState.IN_PROGRESS && callStartTime > 0) {
            val durationMs = System.currentTimeMillis() - callStartTime
            val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs)
            val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60
            String.format("%02d:%02d", minutes, seconds)
        } else {
            "00:00"
        }
        
        // Set caller name and status
        val displayName = if (callerName.isNotEmpty()) callerName else "Unknown"
        val statusText = when (currentCallState) {
            CallState.CALLING -> getString(R.string.outgoing_call)
            CallState.IN_PROGRESS -> getString(R.string.call_in_progress)
            else -> getString(R.string.call_notification_title)
        }
        
        // Create pending intents for actions
        val hangupIntent = PendingIntent.getService(
            this, REQ_CODE_HANGUP,
            Intent(this, CallService::class.java).setAction(ACTION_END_CALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val micIntent = PendingIntent.getService(
            this, REQ_CODE_MIC,
            Intent(this, CallService::class.java).setAction(ACTION_TOGGLE_MIC),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val speakerIntent = PendingIntent.getService(
            this, REQ_CODE_SPEAKER,
            Intent(this, CallService::class.java).setAction(ACTION_TOGGLE_SPEAKER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Create main app intent
        val mainAppIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("$statusText - $displayName")
            .setContentText("Duration: $duration")
            .setSmallIcon(R.drawable.ic_call)
            .setContentIntent(mainAppIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setColorized(true)
            .setColor(ContextCompat.getColor(this, R.color.call_green))
            .addAction(
                if (isMicEnabled) R.drawable.ic_mic_on else R.drawable.ic_mic_off,
                if (isMicEnabled) "Mute" else "Unmute",
                micIntent
            )
            .addAction(
                if (isSpeakerEnabled) R.drawable.ic_speaker_on else R.drawable.ic_speaker_off,
                if (isSpeakerEnabled) "Earpiece" else "Speaker",
                speakerIntent
            )
            .addAction(
                R.drawable.ic_hangup,
                "Hang Up",
                hangupIntent
            )
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$displayName\n$statusText\nDuration: $duration\n\nTap buttons below to control call"))
            .build()
    }

    private fun createNotification(): Notification {
        // Create collapsed view
        val collapsedView = RemoteViews(packageName, R.layout.notification_call_collapsed)
        
        // Create expanded view
        val expandedView = RemoteViews(packageName, R.layout.notification_call_expanded)
        
        // Set caller name and status
        val displayName = if (callerName.isNotEmpty()) callerName else "Unknown"
        val statusText = when (currentCallState) {
            CallState.CALLING -> getString(R.string.outgoing_call)
            CallState.IN_PROGRESS -> getString(R.string.call_in_progress)
            else -> getString(R.string.call_notification_title)
        }
        
        // Update collapsed view
        collapsedView.setTextViewText(R.id.tvCallerName, displayName)
        collapsedView.setTextViewText(R.id.tvCallStatus, statusText)
        
        // Update expanded view
        expandedView.setTextViewText(R.id.tvCallerNameExp, displayName)
        expandedView.setTextViewText(R.id.tvCallStatusExp, statusText)
        
        // Set duration
        val duration = if (currentCallState == CallState.IN_PROGRESS) {
            val durationMs = System.currentTimeMillis() - callStartTime
            val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs)
            val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60
            String.format("%02d:%02d", minutes, seconds)
        } else {
            "00:00"
        }
        
        collapsedView.setTextViewText(R.id.tvCallDuration, " • $duration")
        expandedView.setTextViewText(R.id.tvCallDurationExp, duration)
        
        // Create pending intents for buttons
        val hangupIntent = PendingIntent.getService(
            this, REQ_CODE_HANGUP,
            Intent(this, CallService::class.java).setAction(ACTION_END_CALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val micIntent = PendingIntent.getService(
            this, REQ_CODE_MIC,
            Intent(this, CallService::class.java).setAction(ACTION_TOGGLE_MIC),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val speakerIntent = PendingIntent.getService(
            this, REQ_CODE_SPEAKER,
            Intent(this, CallService::class.java).setAction(ACTION_TOGGLE_SPEAKER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val returnIntent = PendingIntent.getService(
            this, REQ_CODE_RETURN,
            Intent(this, CallService::class.java).setAction(ACTION_RETURN_TO_APP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Set click listeners for collapsed view
        collapsedView.setOnClickPendingIntent(R.id.btnHangup, hangupIntent)
        
        // Set click listeners for expanded view
        expandedView.setOnClickPendingIntent(R.id.btnHangupExp, hangupIntent)
        expandedView.setOnClickPendingIntent(R.id.btnMicToggle, micIntent)
        expandedView.setOnClickPendingIntent(R.id.btnSpeakerToggle, speakerIntent)
        expandedView.setOnClickPendingIntent(R.id.btnReturnToApp, returnIntent)
        
        // Update mic button state
        val micIcon = if (isMicEnabled) R.drawable.ic_mic_on else R.drawable.ic_mic_off
        val micTint = if (isMicEnabled) R.color.call_blue else R.color.call_gray
        expandedView.setImageViewResource(R.id.btnMicToggle, micIcon)
        
        // Update speaker button state  
        val speakerIcon = if (isSpeakerEnabled) R.drawable.ic_speaker_on else R.drawable.ic_speaker_off
        val speakerTint = if (isSpeakerEnabled) R.color.call_orange else R.color.call_gray
        expandedView.setImageViewResource(R.id.btnSpeakerToggle, speakerIcon)
        
        // Create main app intent for notification tap
        val mainAppIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_call)
            .setContentIntent(mainAppIntent)
            .setCustomContentView(collapsedView)
            .setCustomBigContentView(expandedView)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setColorized(true)
            .setColor(resources.getColor(R.color.call_green, null))
            .build()
    }
    
    fun startCall(name: String) {
        callerName = name
        currentCallState = CallState.CALLING
        callStartTime = System.currentTimeMillis()
        
        try {
            // Update or start foreground service with simple notification
            startForeground(NOTIFICATION_ID, createSimpleNotification())
            android.util.Log.d("CallService", "Started foreground service for call: $name")
        } catch (e: Exception) {
            // If foreground service fails, continue as regular service
            android.util.Log.w("CallService", "Could not start foreground service: ${e.message}")
            // Try to show notification without foreground service
            try {
                notificationManager.notify(NOTIFICATION_ID, createSimpleNotification())
            } catch (ne: Exception) {
                android.util.Log.w("CallService", "Could not show notification: ${ne.message}")
            }
        }
        
        // Simulate connecting after 2 seconds
        handler.postDelayed({
            if (currentCallState == CallState.CALLING) {
                currentCallState = CallState.IN_PROGRESS
                android.util.Log.d("CallService", "Call connected, starting timer")
                startDurationTimer()
                updateNotification()
                broadcastCallStateChange()
            }
        }, 2000)
        
        broadcastCallStateChange()
    }
    
    fun endCall() {
        currentCallState = CallState.IDLE
        callerName = ""
        callStartTime = 0L
        
        stopDurationTimer()
        stopForeground(STOP_FOREGROUND_REMOVE)
        broadcastCallStateChange()
        broadcastDurationUpdate(0)
        
        stopSelf()
    }
    
    fun toggleMic() {
        isMicEnabled = !isMicEnabled
        audioManager.isMicrophoneMute = !isMicEnabled
        broadcastMicStateChange()
    }
    
    fun toggleSpeaker() {
        isSpeakerEnabled = !isSpeakerEnabled
        audioManager.isSpeakerphoneOn = isSpeakerEnabled
        broadcastSpeakerStateChange()
    }
    
    private fun startDurationTimer() {
        stopDurationTimer()
        durationRunnable = object : Runnable {
            override fun run() {
                if (currentCallState == CallState.IN_PROGRESS) {
                    val duration = System.currentTimeMillis() - callStartTime
                    android.util.Log.d("CallService", "Timer update: ${duration}ms")
                    broadcastDurationUpdate(duration)
                    updateNotification() // Update notification with new duration
                    handler.postDelayed(this, 1000)
                }
            }
        }
        handler.post(durationRunnable!!)
    }
    
    private fun stopDurationTimer() {
        durationRunnable?.let {
            handler.removeCallbacks(it)
            durationRunnable = null
        }
    }
    
    private fun updateNotification() {
        try {
            val notification = createSimpleNotification() // Use simpler notification
            notificationManager.notify(NOTIFICATION_ID, notification)
            android.util.Log.d("CallService", "Notification updated successfully")
        } catch (e: Exception) {
            android.util.Log.w("CallService", "Could not update notification: ${e.message}")
        }
    }
    
    private fun broadcastCallStateChange() {
        val intent = Intent(BROADCAST_CALL_STATE_CHANGED).apply {
            putExtra(EXTRA_CALL_STATE, currentCallState.ordinal)
            putExtra(EXTRA_CALLER_NAME, callerName)
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }
    
    private fun broadcastDurationUpdate(duration: Long) {
        val intent = Intent(BROADCAST_CALL_DURATION_UPDATE).apply {
            putExtra(EXTRA_DURATION, duration)
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }
    
    private fun broadcastMicStateChange() {
        val intent = Intent(BROADCAST_MIC_STATE_CHANGED).apply {
            putExtra(EXTRA_MIC_ENABLED, isMicEnabled)
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }
    
    private fun broadcastSpeakerStateChange() {
        val intent = Intent(BROADCAST_SPEAKER_STATE_CHANGED).apply {
            putExtra(EXTRA_SPEAKER_ENABLED, isSpeakerEnabled)
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }
    
    private fun returnToApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }
    
    // Public getters for current state
    fun getCallState() = currentCallState
    fun getCallerName() = callerName
    fun isMicEnabled() = isMicEnabled
    fun isSpeakerEnabled() = isSpeakerEnabled
    fun getCallDuration(): Long {
        return if (currentCallState == CallState.IN_PROGRESS) {
            System.currentTimeMillis() - callStartTime
        } else 0L
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopDurationTimer()
    }
}
