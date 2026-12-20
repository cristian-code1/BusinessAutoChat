package br.com.soberanocapital.businessautochat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Scaffold { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                        Text("SOBERANO CAPITAL", style = MaterialTheme.typography.labelLarge)
                        Text("Business Auto Chat", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(24.dp))
                        Text("Atendimento", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(12.dp))
                        LazyColumn { item {
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Central de conversas")
                                    Text("O aplicativo está instalado como estrutura inicial. Conecte o backend para carregar atendimentos.")
                                }
                            }
                        } }
                    }
                }
            }
        }
    }
}
