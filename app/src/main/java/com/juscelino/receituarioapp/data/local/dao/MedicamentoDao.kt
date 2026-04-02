package com.juscelino.receituarioapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.juscelino.receituarioapp.data.local.entity.Medicamento
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicamentoDao {
    @Query("SELECT * FROM medicamentos WHERE status = 'ATIVO'")
    fun getMedicamentosAtivos(): Flow<List<Medicamento>>

    @Query("SELECT * FROM medicamentos WHERE status = 'FINALIZADO'")
    fun getMedicamentosFinalizados(): Flow<List<Medicamento>>

    @Query("SELECT * FROM medicamentos WHERE id = :id")
    suspend fun getMedicamentoById(id: String): Medicamento?

    @Query("UPDATE medicamentos SET estoqueAtual = :novaQuantidade WHERE id = :id")
    suspend fun atualizarEstoque(id: String, novaQuantidade: Double)

    @Query("UPDATE medicamentos SET status = 'FINALIZADO' WHERE id = :id")
    suspend fun finalizarTratamento(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicamento(medicamento: Medicamento)

    @Update
    suspend fun updateMedicamento(medicamento: Medicamento)

    @Delete
    suspend fun deleteMedicamento(medicamento: Medicamento)
}
