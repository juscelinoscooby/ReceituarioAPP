package com.juscelino.receituarioapp.data.repository

import com.juscelino.receituarioapp.data.local.dao.MedicamentoDao
import com.juscelino.receituarioapp.data.local.entity.Medicamento
import com.juscelino.receituarioapp.domain.repository.MedicamentoRepository
import kotlinx.coroutines.flow.Flow

class MedicamentoRepositoryImpl(
    private val dao: MedicamentoDao
) : MedicamentoRepository {
    override fun getMedicamentosAtivos(): Flow<List<Medicamento>> = dao.getMedicamentosAtivos()

    override fun getMedicamentosFinalizados(): Flow<List<Medicamento>> = dao.getMedicamentosFinalizados()

    override suspend fun getMedicamentoById(id: String): Medicamento? = dao.getMedicamentoById(id)

    override suspend fun insertMedicamento(medicamento: Medicamento) = dao.insertMedicamento(medicamento)

    override suspend fun updateMedicamento(medicamento: Medicamento) = dao.updateMedicamento(medicamento)

    override suspend fun deleteMedicamento(medicamento: Medicamento) = dao.deleteMedicamento(medicamento)

    override suspend fun atualizarEstoque(id: String, novaQuantidade: Double) = dao.atualizarEstoque(id, novaQuantidade)

    override suspend fun finalizarTratamento(id: String) = dao.finalizarTratamento(id)
}
