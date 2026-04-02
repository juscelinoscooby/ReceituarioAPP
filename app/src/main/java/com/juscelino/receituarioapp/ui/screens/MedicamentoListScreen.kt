package com.juscelino.receituarioapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.juscelino.receituarioapp.data.local.entity.Medicamento
import com.juscelino.receituarioapp.ui.viewmodel.MedicamentoEvent
import com.juscelino.receituarioapp.ui.viewmodel.MedicamentoViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicamentoListScreen(
    viewModel: MedicamentoViewModel
) {
    val state by viewModel.state.collectAsState()
    val df = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Meus Medicamentos") })
        }
    ) { padding ->
        if (state.medicamentosAtivos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Nenhum medicamento ativo.")
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.medicamentosAtivos) { medicamento ->
                MedicamentoRichItem(
                    medicamento = medicamento,
                    df = df,
                    onCheckDose = { viewModel.onEvent(MedicamentoEvent.MarcarDoseTomada(medicamento)) }
                )
            }
        }
    }
}

@Composable
fun MedicamentoRichItem(
    medicamento: Medicamento,
    df: SimpleDateFormat,
    onCheckDose: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = medicamento.nome, style = MaterialTheme.typography.titleLarge)
                    Text(text = "Dosagem: ${medicamento.dosagem}", style = MaterialTheme.typography.bodyMedium)
                }
                
                // Botão de Check-list para marcar dose
                IconButton(
                    onClick = onCheckDose,
                    colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Marcar como tomada",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))

            InfoRow(label = "Início do Tratamento:", value = df.format(Date(medicamento.timestampInicio)))
            InfoRow(label = "Doses Tomadas:", value = "${medicamento.dosesTomadas}")
            InfoRow(label = "Próxima Dose:", value = df.format(Date(medicamento.proximaDoseFutura()))) 
            InfoRow(label = "Fim do Tratamento:", value = df.format(Date(medicamento.calcularFimTratamento())))
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val progressoEstoque = (medicamento.estoqueAtual / medicamento.quantidadeTotalEmbalagem).toFloat().coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = progressoEstoque,
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (medicamento.estoqueAtual <= medicamento.quantidadeMinimaEstoqueAlerta) Color.Red else MaterialTheme.colorScheme.primary
            )
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Estoque: ${String.format("%.1f", medicamento.estoqueAtual)} / ${medicamento.quantidadeTotalEmbalagem}",
                    style = MaterialTheme.typography.labelSmall
                )
                if (medicamento.estoqueAtual <= medicamento.quantidadeMinimaEstoqueAlerta) {
                    Text(text = "COMPRAR AGORA!", style = MaterialTheme.typography.labelSmall, color = Color.Red, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
    }
}
