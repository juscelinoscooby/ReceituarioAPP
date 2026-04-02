package com.juscelino.receituarioapp.domain.scheduler

import com.juscelino.receituarioapp.data.local.entity.Medicamento

interface AlarmScheduler {
    fun schedule(medicamento: Medicamento)
    fun schedulePreAlert(medicamento: Medicamento)
    fun scheduleStockAlert(medicamento: Medicamento)
    fun cancel(medicamento: Medicamento)
}
