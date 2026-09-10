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
import com.example.myapplication.domain.model.TimeUnitType

@Composable
fun TimeUnitDropdown(
    selected: TimeUnitType,
    onSelected: (TimeUnitType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val options = listOf(
        TimeUnitType.MINUTES to "Minutos",
        TimeUnitType.HOURS to "Horas",
        TimeUnitType.DAYS to "Días",
        TimeUnitType.MONTHS to "Meses"
    )

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(options.find { it.first == selected }?.second ?: selected.name)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (unit, label) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        expanded = false
                        onSelected(unit)
                    }
                )
            }
        }
    }
}