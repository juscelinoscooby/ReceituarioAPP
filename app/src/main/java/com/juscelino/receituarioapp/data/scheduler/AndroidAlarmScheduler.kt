package com.juscelino.receituarioapp.data.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.juscelino.receituarioapp.data.local.entity.Medicamento
import com.juscelino.receituarioapp.domain.scheduler.AlarmScheduler
import com.juscelino.receituarioapp.receiver.MedicationReceiver

class AndroidAlarmScheduler(
    private val context: Context
) : AlarmScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(medicamento: Medicamento) {
        val intent = Intent(context, MedicationReceiver::class.java).apply {
            putExtra("MEDICAMENTO_ID", medicamento.id)
            putExtra("MEDICAMENTO_NOME", medicamento.nome)
            putExtra("UR_SOM", medicamento.uriSomAlerta)
            putExtra("TIPO_ALERTA", "DOSE")
        }

        val triggerTime = medicamento.calcularProximaDose()

        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        getPendingIntent(medicamento.id.hashCode(), intent)
                    )
                } else {
                    // Fallback para alarme não exato se a permissão não for concedida
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        getPendingIntent(medicamento.id.hashCode(), intent)
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    getPendingIntent(medicamento.id.hashCode(), intent)
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
            // Fallback de segurança
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                getPendingIntent(medicamento.id.hashCode(), intent)
            )
        }
    }

    override fun schedulePreAlert(medicamento: Medicamento) {
        if (medicamento.avisoAntecipadoMinutos <= 0) return

        val intent = Intent(context, MedicationReceiver::class.java).apply {
            putExtra("MEDICAMENTO_ID", medicamento.id)
            putExtra("MEDICAMENTO_NOME", medicamento.nome)
            putExtra("TIPO_ALERTA", "PRE_DOSE")
        }

        val triggerTime = medicamento.calcularProximaDose() - (medicamento.avisoAntecipadoMinutos * 60 * 1000L)

        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        getPendingIntent(medicamento.id.hashCode() + 1, intent)
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        getPendingIntent(medicamento.id.hashCode() + 1, intent)
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    getPendingIntent(medicamento.id.hashCode() + 1, intent)
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                getPendingIntent(medicamento.id.hashCode() + 1, intent)
            )
        }
    }

    override fun scheduleStockAlert(medicamento: Medicamento) {
        // Implementação futura
    }

    override fun cancel(medicamento: Medicamento) {
        alarmManager.cancel(getPendingIntent(medicamento.id.hashCode(), Intent(context, MedicationReceiver::class.java)))
        alarmManager.cancel(getPendingIntent(medicamento.id.hashCode() + 1, Intent(context, MedicationReceiver::class.java)))
    }

    private fun getPendingIntent(id: Int, intent: Intent): PendingIntent {
        return PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
