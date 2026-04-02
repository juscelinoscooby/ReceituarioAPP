package com.juscelino.receituarioapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.juscelino.receituarioapp.data.local.entity.Medicamento
import com.juscelino.receituarioapp.domain.repository.MedicamentoRepository
import com.juscelino.receituarioapp.service.MedicationService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    @Inject lateinit var repository: MedicamentoRepository

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val medicationId = intent.getStringExtra("MEDICAMENTO_ID") ?: return

        when (action) {
            "ACTION_TOMEI" -> {
                val serviceIntent = Intent(context, MedicationService::class.java)
                context.stopService(serviceIntent)

                CoroutineScope(Dispatchers.IO).launch {
                    val med = repository.getMedicamentoById(medicationId)
                    med?.let {
                        val novoEstoque = (it.estoqueAtual - it.quantidadePorDose).coerceAtLeast(0.0)
                        repository.atualizarEstoque(medicationId, novoEstoque)
                        
                        // Verificar se atingiu estoque mínimo para disparar alerta de compra
                        if (novoEstoque <= it.quantidadeMinimaEstoqueAlerta) {
                            showStockAlert(context, it)
                        }
                    }
                }
            }
            "ACTION_SONECA" -> {
                val serviceIntent = Intent(context, MedicationService::class.java)
                context.stopService(serviceIntent)

                val snoozeIntent = Intent(context, MedicationReceiver::class.java).apply {
                    putExtra("MEDICAMENTO_ID", medicationId)
                    putExtra("MEDICAMENTO_NOME", intent.getStringExtra("MEDICAMENTO_NOME"))
                    putExtra("TIPO_ALERTA", "DOSE")
                }
                
                val alarmManager = context.getSystemService(android.app.AlarmManager::class.java)
                val triggerAt = System.currentTimeMillis() + 5 * 60 * 1000
                
                val pIntent = android.app.PendingIntent.getBroadcast(
                    context, medicationId.hashCode() + 500, snoozeIntent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerAt, pIntent)
            }
        }
    }

    private fun showStockAlert(context: Context, medicamento: Medicamento) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val builder = androidx.core.app.NotificationCompat.Builder(context, "StockChannel")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Estoque Baixo: ${medicamento.nome}")
            .setContentText("Restam apenas ${medicamento.estoqueAtual} unidades. Hora de comprar mais!")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel("StockChannel", "Alertas de Estoque", android.app.NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }
        notificationManager.notify(medicamento.id.hashCode() + 2, builder.build())
    }
}
