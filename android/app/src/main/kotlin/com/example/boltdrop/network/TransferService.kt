package com.example.boltdrop.network

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.boltdrop.R
import com.example.boltdrop.models.FileMetadata
import kotlinx.coroutines.*

class TransferService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var transferManager: FileTransferManager
    private val CHANNEL_ID = "TransferChannel"
    private val NOTIFICATION_ID = 1

    override fun onCreate() {
        super.onCreate()
        transferManager = FileTransferManager(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val receiverIp = intent?.getStringExtra("receiver_ip")
        
        // Using a simpler way to get parcelable for compatibility
        val files = intent?.getParcelableArrayListExtra<FileMetadata>("files")

        if (action == "START_SEND" && receiverIp != null && files != null) {
            startForeground(NOTIFICATION_ID, createNotification("Preparing transfer...", 0))
            
            serviceScope.launch {
                for (file in files) {
                    transferManager.sendFile(file, receiverIp)
                }
                stopForeground(true)
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private fun createNotification(content: String, progress: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("BoltDrop Transfer")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setProgress(100, progress, false)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(content: String, progress: Int) {
        val notification = createNotification(content, progress)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "File Transfers",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
