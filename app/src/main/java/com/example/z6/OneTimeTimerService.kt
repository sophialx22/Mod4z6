package com.example.z6
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class OneTimeTimerService : Service() {

    private val CHANNEL_ID = "timer_channel_6"
    private val NOTIFICATION_ID = 100
    private val SERVICE_ID = 101
    private lateinit var notificationManager: NotificationManager
    private var timerJob: Job? = null
    override fun onCreate() {
        super.onCreate()
        Log.d("TimerService6", "Service created")
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val seconds = intent?.getIntExtra("seconds", 0) ?: 0
        if (seconds <= 0) {
            stopSelf()
            return START_NOT_STICKY
        }
        Log.d("TimerService6", "Timer started for $seconds seconds")
        startTimer(seconds)
        return START_NOT_STICKY
    }

    private fun startTimer(seconds: Int) {
        timerJob = CoroutineScope(Dispatchers.IO).launch {
            delay(seconds * 1000L)
            showCompletionNotification()
            withContext(Dispatchers.Main) {
                stopSelf()
            }
        }
    }

    private fun showCompletionNotification() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Таймер завершён!")
            .setContentText("Время вышло")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Таймер канал",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Канал для уведомлений таймера"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("TimerService6", "Service destroyed")
        timerJob?.cancel()
    }
}