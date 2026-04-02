package com.juscelino.receituarioapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.juscelino.receituarioapp.ui.screens.CadastroMedicamentoScreen
import com.juscelino.receituarioapp.ui.screens.MedicamentoListScreen
import com.juscelino.receituarioapp.ui.screens.GerenciarMedicamentosScreen
import com.juscelino.receituarioapp.ui.screens.SobreScreen
import com.juscelino.receituarioapp.ui.viewmodel.MedicamentoViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val viewModel: MedicamentoViewModel = viewModel()
                var selectedTab by remember { mutableIntStateOf(1) } // 0: Add, 1: List, 2: Manage, 3: About

                // Gerenciamento de Permissões
                RequestPermissions()

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Add, contentDescription = "Adicionar") },
                                label = { Text("Adicionar") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.List, contentDescription = "Meus") },
                                label = { Text("Meus") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "Gerenciar") },
                                label = { Text("Gerenciar") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                icon = { Icon(Icons.Default.Info, contentDescription = "Sobre") },
                                label = { Text("Sobre") }
                            )
                        }
                    }
                ) { padding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (selectedTab) {
                            0 -> CadastroMedicamentoScreen(viewModel = viewModel) {
                                selectedTab = 1
                            }
                            1 -> MedicamentoListScreen(viewModel = viewModel)
                            2 -> GerenciarMedicamentosScreen(viewModel = viewModel)
                            3 -> SobreScreen()
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun RequestPermissions() {
        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val allGranted = permissions.entries.all { it.value }
            if (!allGranted) {
                Toast.makeText(this, "Permissões são necessárias para os alertas funcionarem.", Toast.LENGTH_LONG).show()
            }
        }

        LaunchedEffect(Unit) {
            if (permissionsToRequest.isNotEmpty()) {
                launcher.launch(permissionsToRequest.toTypedArray())
            }
        }
    }
}
