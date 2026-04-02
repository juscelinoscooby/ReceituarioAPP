package com.juscelino.receituarioapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.juscelino.receituarioapp.data.local.entity.Medicamento
import com.juscelino.receituarioapp.ui.viewmodel.MedicamentoEvent
import com.juscelino.receituarioapp.ui.viewmodel.MedicamentoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GerenciarMedicamentosScreen(
    viewModel: MedicamentoViewModel
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Gerenciar Tratamentos") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(text = "Tratamentos Ativos", style = MaterialTheme.typography.titleMedium)
            }
            
            items(state.medicamentosAtivos) { medicamento ->
                ManageItem(
                    medicamento = medicamento,
                    onDelete = { viewModel.onEvent(MedicamentoEvent.DeleteMedicamento(medicamento)) },
                    onFinish = { viewModel.onEvent(MedicamentoEvent.FinalizarTratamento(medicamento.id)) },
                    onUpdateStock = { viewModel.onEvent(MedicamentoEvent.AtualizarEstoqueManual(medicamento.id, it)) }
                )
            }

            if (state.medicamentosFinalizados.isNotEmpty()) {
                item {
                    Divider(modifier = Modifier.padding(vertical = 16.dp))
                    Text(text = "Histórico / Finalizados", style = MaterialTheme.typography.titleMedium)
                }
                
                items(state.medicamentosFinalizados) { medicamento ->
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = medicamento.nome, style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = { viewModel.onEvent(MedicamentoEvent.DeleteMedicamento(medicamento)) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remover do Histórico")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManageItem(
    medicamento: Medicamento,
    onDelete: () -> Unit,
    onFinish: () -> Unit,
    onUpdateStock: (Double) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = medicamento.nome, style = MaterialTheme.typography.titleMedium)
            Text(text = "Estoque Atual: ${medicamento.estoqueAtual}", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // Botão "Repor" (Aumenta o estoque em +10 como exemplo de interação rápida)
                TextButton(onClick = { onUpdateStock(medicamento.estoqueAtual + 10) }) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Repor +10")
                }
                
                // Botão "Finalizar"
                TextButton(onClick = onFinish, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Finalizar")
                }

                // Botão "Excluir"
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Excluir")
                }
            }
        }
    }
}
