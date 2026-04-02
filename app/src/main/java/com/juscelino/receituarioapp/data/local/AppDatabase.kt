package com.juscelino.receituarioapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.juscelino.receituarioapp.data.local.dao.MedicamentoDao
import com.juscelino.receituarioapp.data.local.entity.Medicamento

@Database(entities = [Medicamento::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract val medicamentoDao: MedicamentoDao

    companion object {
        const val DATABASE_NAME = "receituario_db"
    }
}
