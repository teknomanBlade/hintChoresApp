package com.example.myapplication.view.messages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.viewmodel.MessagesViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMessageScreen(
    messageId: Long,
    onBack: () -> Unit,
    vm: MessagesViewModel = koinViewModel()
) {
    val messages by vm.messages.collectAsState()
    val message = messages.find { it.id == messageId }
    
    var text by remember(message) { mutableStateOf(message?.text ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar mensaje") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            TextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Mensaje") }
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    vm.updateText(messageId, text)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = text.isNotBlank() && text != message?.text
            ) {
                Text("Guardar cambios")
            }
        }
    }
}