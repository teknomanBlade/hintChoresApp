package com.example.myapplication.view.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.domain.model.ScheduledReminder
import com.example.myapplication.viewmodel.HistoryViewModel
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(vm: HistoryViewModel = koinViewModel()) {
    val reminders by vm.reminders.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Recordatorios Programados",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (reminders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay recordatorios programados")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = reminders,
                    key = { it.workId ?: "local_${it.id}" }
                ) { reminder ->
                    ReminderHistoryItem(
                        reminder = reminder,
                        onCancel = { vm.cancelReminder(reminder) }
                    )
                }
            }
        }
    }
}

@Composable
fun ReminderHistoryItem(reminder: ScheduledReminder, onCancel: () -> Unit) {
    val dateString = if (reminder.scheduledTime > 0L) {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        sdf.format(Date(reminder.scheduledTime))
    } else {
        "Pendiente"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reminder.message, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (reminder.isLegacyWorker) {
                    Text(
                        text = "Detectada en Worker${reminder.workId?.let { " (ID: ${it.take(8)})" } ?: ""}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(text = "Próximo: $dateString", fontSize = 14.sp, color = Color.Gray)
                Text(text = "Recurrencia: ${reminder.recurrence}", fontSize = 14.sp)
            }
            IconButton(onClick = onCancel) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Cancelar", tint = Color.Red)
            }
        }
    }
}