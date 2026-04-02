package com.juscelino.receituarioapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class MedicationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val tipoAlerta = intent.getStringExtra("TIPO_ALERTA") ?: "DOSE"
        
        if (tipoAlerta == "PRE_DOSE") {
            // Apenas notificação simples, sem Foreground Service / Som em loop
            showPreDoseNotification(context, intent.getStringExtra("MEDICAMENTO_NOME") ?: "Medicamento")
        } else {
            // Alerta crítico da dose real
            val serviceIntent = Intent(context, com.juscelino.receituarioapp.service.MedicationService::class.java).apply {
                putExtra("MEDICAMENTO_ID", intent.getStringExtra("MEDICAMENTO_ID"))
                putExtra("MEDICAMENTO_NOME", intent.getStringExtra("MEDICAMENTO_NOME"))
                putExtra("UR_SOM", intent.getStringExtra("UR_SOM"))
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }
    }

    private fun showPreDoseNotification(context: Context, nome: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "PreDoseChannel"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(channelId, "Avisos Antecipados", android.app.NotificationManager.IMPORTANCE_DEFAULT)
            nm.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Aviso Antecipado: $nome")
            .setContentText("Daqui a pouco é hora da sua dose.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        nm.notify(nome.hashCode(), builder.build())
    }
}
