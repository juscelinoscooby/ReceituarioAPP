package com.juscelino.receituarioapp.domain.repository

import com.juscelino.receituarioapp.data.local.entity.Medicamento
import kotlinx.coroutines.flow.Flow

interface MedicamentoRepository {
    fun getMedicamentosAtivos(): Flow<List<Medicamento>>
    fun getMedicamentosFinalizados(): Flow<List<Medicamento>>
    suspend fun getMedicamentoById(id: String): Medicamento?
    suspend fun insertMedicamento(medicamento: Medicamento)
    suspend fun updateMedicamento(medicamento: Medicamento)
    suspend fun deleteMedicamento(medicamento: Medicamento)
    suspend fun atualizarEstoque(id: String, novaQuantidade: Double)
    suspend fun finalizarTratamento(id: String)
}
