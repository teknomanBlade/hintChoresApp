package com.example.myapplication.view.recurrence

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.myapplication.domain.model.Recurrence

@Composable
fun RecurrencePicker(
    selected: Recurrence,
    onSelected: (Recurrence) -> Unit
) {
    Column {
        Row { RadioButton(selected == Recurrence.None, { onSelected(Recurrence.None) }); Text("Una vez") }
        Row { RadioButton(selected == Recurrence.Daily, { onSelected(Recurrence.Daily) }); Text("Cada día") }
        Row { RadioButton(selected == Recurrence.Weekly, { onSelected(Recurrence.Weekly) }); Text("Cada semana") }
        Row { RadioButton(selected == Recurrence.Monthly, { onSelected(Recurrence.Monthly) }); Text("Cada mes") }
    }
}