package com.example.myapplication.view.timepicker

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.myapplication.domain.model.Recurrence

@Composable
fun RecurrenceDropdown(
    selected: Recurrence,
    onSelected: (Recurrence) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val options = listOf(
        Recurrence.None to "Ninguna",
        Recurrence.Daily to "Diaria",
        Recurrence.Weekly to "Semanal",
        Recurrence.Monthly to "Mensual"
    )

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(options.find { it.first == selected }?.second ?: "Ninguna")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (recurrence, label) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        expanded = false
                        onSelected(recurrence)
                    }
                )
            }
        }
    }
}