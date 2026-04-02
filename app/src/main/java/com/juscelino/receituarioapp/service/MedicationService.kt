package com.juscelino.receituarioapp.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.juscelino.receituarioapp.receiver.NotificationActionReceiver

class MedicationService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private val CHANNEL_ID = "MedicationAlertChannel"

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val medicationId = intent?.getStringExtra("MEDICAMENTO_ID")
        val medicationName = intent?.getStringExtra("MEDICAMENTO_NOME") ?: "Medicamento"
        val soundUri = intent?.getStringExtra("UR_SOM")

        createNotificationChannel()

        val tomeiIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = "ACTION_TOMEI"
            putExtra("MEDICAMENTO_ID", medicationId)
        }
        val pTomei = PendingIntent.getBroadcast(this, 101, tomeiIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val sonecaIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = "ACTION_SONECA"
            putExtra("MEDICAMENTO_ID", medicationId)
            putExtra("MEDICAMENTO_NOME", medicationName)
            putExtra("UR_SOM", soundUri)
        }
        val pSoneca = PendingIntent.getBroadcast(this, 102, sonecaIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Hora de Tomar: $medicationName")
            .setContentText("Clique para registrar ou adiar.")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .addAction(0, "TOMEI", pTomei)
            .addAction(0, "SONECA (5 min)", pSoneca)
            .build()

        startForeground(1, notification)

        // Reproduzir som em loop
        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer().apply {
                    if (!soundUri.isNullOrEmpty()) {
                        setDataSource(applicationContext, Uri.parse(soundUri))
                    }
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    isLooping = true
                    prepare()
                    start()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alertas Críticos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para alarmes de medicação com som em loop"
                setSound(null, null)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
