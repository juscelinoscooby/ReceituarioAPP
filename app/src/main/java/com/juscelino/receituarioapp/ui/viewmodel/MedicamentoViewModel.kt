package com.juscelino.receituarioapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juscelino.receituarioapp.data.local.entity.Medicamento
import com.juscelino.receituarioapp.domain.repository.MedicamentoRepository
import com.juscelino.receituarioapp.domain.scheduler.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MedicamentoUiState(
    val medicamentosAtivos: List<Medicamento> = emptyList(),
    val medicamentosFinalizados: List<Medicamento> = emptyList(),
    val isLoading: Boolean = false
)

sealed class MedicamentoEvent {
    data class AddMedicamento(val medicamento: Medicamento) : MedicamentoEvent()
    data class DeleteMedicamento(val medicamento: Medicamento) : MedicamentoEvent()
    data class FinalizarTratamento(val medicationId: String) : MedicamentoEvent()
    data class AtualizarEstoqueManual(val medicationId: String, val novaQuantidade: Double) : MedicamentoEvent()
    data class MarcarDoseTomada(val medicamento: Medicamento) : MedicamentoEvent()
}

@HiltViewModel
class MedicamentoViewModel @Inject constructor(
    private val repository: MedicamentoRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(MedicamentoUiState())
    val state: StateFlow<MedicamentoUiState> = _state.asStateFlow()

    init {
        observeMedicamentos()
    }

    private fun observeMedicamentos() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.getMedicamentosAtivos().collectLatest { list ->
                _state.value = _state.value.copy(
                    medicamentosAtivos = list,
                    isLoading = false
                )
            }
        }
        viewModelScope.launch {
            repository.getMedicamentosFinalizados().collectLatest { list ->
                _state.value = _state.value.copy(
                    medicamentosFinalizados = list
                )
            }
        }
    }

    fun onEvent(event: MedicamentoEvent) {
        when (event) {
            is MedicamentoEvent.AddMedicamento -> {
                viewModelScope.launch {
                    repository.insertMedicamento(event.medicamento)
                    alarmScheduler.schedule(event.medicamento)
                    if (event.medicamento.avisoAntecipadoMinutos > 0) {
                        alarmScheduler.schedulePreAlert(event.medicamento)
                    }
                }
            }
            is MedicamentoEvent.DeleteMedicamento -> {
                viewModelScope.launch {
                    repository.deleteMedicamento(event.medicamento)
                    alarmScheduler.cancel(event.medicamento)
                }
            }
            is MedicamentoEvent.FinalizarTratamento -> {
                viewModelScope.launch {
                    repository.finalizarTratamento(event.medicationId)
                }
            }
            is MedicamentoEvent.AtualizarEstoqueManual -> {
                viewModelScope.launch {
                    repository.atualizarEstoque(event.medicationId, event.novaQuantidade)
                }
            }
            is MedicamentoEvent.MarcarDoseTomada -> {
                viewModelScope.launch {
                    val updatedMed = event.medicamento.copy(
                        dosesTomadas = event.medicamento.dosesTomadas + 1,
                        estoqueAtual = (event.medicamento.estoqueAtual - event.medicamento.quantidadePorDose).coerceAtLeast(0.0)
                    )
                    repository.updateMedicamento(updatedMed)
                    
                    // Re-agendar próximo alarme
                    alarmScheduler.schedule(updatedMed)
                    if (updatedMed.avisoAntecipadoMinutos > 0) {
                        alarmScheduler.schedulePreAlert(updatedMed)
                    }
                }
            }
        }
    }
}
