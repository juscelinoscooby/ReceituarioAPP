package com.juscelino.receituarioapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.juscelino.receituarioapp.domain.repository.MedicamentoRepository
import com.juscelino.receituarioapp.domain.scheduler.AlarmScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var repository: MedicamentoRepository
    @Inject lateinit var alarmScheduler: AlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val scope = CoroutineScope(Dispatchers.IO)
            scope.launch {
                val medicamentos = repository.getMedicamentosAtivos().first()
                medicamentos.forEach {
                    alarmScheduler.schedule(it)
                }
            }
        }
    }
}
