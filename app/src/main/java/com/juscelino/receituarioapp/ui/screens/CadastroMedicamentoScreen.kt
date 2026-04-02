package com.juscelino.receituarioapp.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.juscelino.receituarioapp.data.local.entity.Medicamento
import com.juscelino.receituarioapp.ui.viewmodel.MedicamentoEvent
import com.juscelino.receituarioapp.ui.viewmodel.MedicamentoViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroMedicamentoScreen(
    viewModel: MedicamentoViewModel,
    onNavigateBack: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var dosagem by remember { mutableStateOf("") }
    var qtdPorDose by remember { mutableStateOf("1.0") }
    var intervalo by remember { mutableStateOf("8") }
    var duracaoDias by remember { mutableStateOf("7") }
    var qtdTotal by remember { mutableStateOf("20") }
    var qtdMinimaAlerta by remember { mutableStateOf("5") }
    var avisoAntecipado by remember { mutableStateOf("0") }
    var soundUri by remember { mutableStateOf("") }

    // Estados para Data e Hora
    val calendar = remember { Calendar.getInstance() }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    
    // Atualizar UI quando calendar mudar
    var calendarTick by remember { mutableIntStateOf(0) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = calendar.timeInMillis
    )
    val timePickerState = rememberTimePickerState(
        initialHour = calendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(Calendar.MINUTE)
    )

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    val soundPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { soundUri = it.toString() }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        // IMPORTANTE: DatePicker retorna milisegundos em UTC. 
                        // Precisamos converter para o fuso local corretamente.
                        val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = millis
                        }
                        calendar.set(Calendar.YEAR, utcCalendar.get(Calendar.YEAR))
                        calendar.set(Calendar.MONTH, utcCalendar.get(Calendar.MONTH))
                        calendar.set(Calendar.DAY_OF_MONTH, utcCalendar.get(Calendar.DAY_OF_MONTH))
                        calendarTick++
                    }
                    showDatePicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    calendar.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    calendar.set(Calendar.MINUTE, timePickerState.minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    calendarTick++
                    showTimePicker = false
                }) { Text("OK") }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TimePicker(state = timePickerState)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Adicionar Medicamento", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome do Medicamento (Ex: Amoxicilina)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = dosagem,
            onValueChange = { dosagem = it },
            label = { Text("Dosagem (Ex: 500 MG)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = qtdPorDose,
                onValueChange = { qtdPorDose = it },
                label = { Text("Qtd/Dose") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = intervalo,
                onValueChange = { intervalo = it },
                label = { Text("Intervalo (h)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = duracaoDias,
                onValueChange = { duracaoDias = it },
                label = { Text("Duração (dias)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = avisoAntecipado,
                onValueChange = { avisoAntecipado = it },
                label = { Text("Aviso Prévio (m)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Text(text = "Gestão de Estoque", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = qtdTotal,
                onValueChange = { qtdTotal = it },
                label = { Text("Total Embalagem") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = qtdMinimaAlerta,
                onValueChange = { qtdMinimaAlerta = it },
                label = { Text("Mínimo Alerta") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        // Uso do calendarTick para forçar recomposição
        key(calendarTick) {
            Text(text = "Início do Tratamento", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedCard(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(text = dateFormat.format(calendar.time))
                    }
                }
                OutlinedCard(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(text = timeFormat.format(calendar.time))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { soundPickerLauncher.launch("audio/*") }, modifier = Modifier.fillMaxWidth()) {
            Text(text = if (soundUri.isEmpty()) "Selecionar Som de Alerta" else "Som Selecionado")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val medicamento = Medicamento(
                    nome = nome,
                    dosagem = dosagem,
                    timestampInicio = calendar.timeInMillis,
                    intervaloHoras = intervalo.toIntOrNull() ?: 8,
                    quantidadePorDose = qtdPorDose.toDoubleOrNull() ?: 1.0,
                    duracaoDias = duracaoDias.toIntOrNull() ?: 7,
                    quantidadeTotalEmbalagem = qtdTotal.toDoubleOrNull() ?: 20.0,
                    estoqueAtual = qtdTotal.toDoubleOrNull() ?: 20.0,
                    quantidadeMinimaEstoqueAlerta = qtdMinimaAlerta.toDoubleOrNull() ?: 5.0,
                    avisoAntecipadoMinutos = avisoAntecipado.toIntOrNull() ?: 0,
                    uriSomAlerta = soundUri
                )
                viewModel.onEvent(MedicamentoEvent.AddMedicamento(medicamento))
                onNavigateBack()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = nome.isNotBlank() && dosagem.isNotBlank()
        ) {
            Text(text = "Salvar Medicamento")
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
