package com.juscelino.receituarioapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "medicamentos")
data class Medicamento(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val dosagem: String, // ex: "500 MG"
    val timestampInicio: Long,
    val intervaloHoras: Int,
    val quantidadePorDose: Double,
    val duracaoDias: Int,
    val quantidadeTotalEmbalagem: Double,
    val estoqueAtual: Double,
    val quantidadeMinimaEstoqueAlerta: Double,
    val dosesTomadas: Int = 0, // Novo campo para rastrear progresso
    val avisoAntecipadoMinutos: Int = 0,
    val uriSomAlerta: String,
    val status: String = "ATIVO" // ATIVO, FINALIZADO
) {
    fun calcularFimTratamento(): Long {
        return timestampInicio + (duracaoDias * 24 * 60 * 60 * 1000L)
    }

    /**
     * Calcula a próxima dose baseada EXATAMENTE na data/hora de início
     * e na quantidade de doses que já foram marcadas como tomadas.
     */
    fun calcularProximaDose(): Long {
        return timestampInicio + (dosesTomadas * intervaloHoras * 60 * 60 * 1000L)
    }
    
    /**
     * Retorna o mesmo valor de calcularProximaDose() para manter consistência na UI.
     * A próxima dose deve sempre respeitar a matemática: Início + (DosesTomadas * Intervalo)
     */
    fun proximaDoseFutura(): Long {
        return calcularProximaDose()
    }
}
