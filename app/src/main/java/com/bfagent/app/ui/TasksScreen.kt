package com.bfagent.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.bfagent.app.AgentViewModel
import com.bfagent.app.data.Task
import com.bfagent.app.ui.theme.GlassColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(vm: AgentViewModel) {
    val ctx = LocalContext.current
    val rev = vm.tasksRev
    var showAdd by remember { mutableStateOf(false) }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    LaunchedEffect(rev) { }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = GlassColors.primary) {
                Icon(Icons.Filled.Add, contentDescription = "کار جدید", tint = Color(0xFF0B1026))
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Text(
                "کارها و یادآوری‌ها",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.padding(16.dp),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val list = vm.tasks
                if (list.isEmpty()) {
                    item {
                        Text(
                            "هنوز کاری اضافه نشده است.\nبا دکمهٔ + یک کار بساز و ساعت یادآوری تعیین کن.",
                            color = GlassColors.textDim,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
                items(list, key = { it.id }) { task ->
                    TaskRow(
                        task = task,
                        onToggle = { vm.toggleTask(task) },
                        onDelete = { vm.deleteTask(task) },
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (showAdd) {
        AddTaskDialog(
            vm = vm,
            onDismiss = { showAdd = false },
            onRequestPermission = {
                if (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
        )
    }
}

@Composable
private fun TaskRow(task: Task, onToggle: () -> Unit, onDelete: () -> Unit) {
    Surface(
        color = GlassColors.surface,
        border = BorderStroke(1.dp, GlassColors.border),
        shape = RoundedCornerShape(18.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = task.done, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    color = if (task.done) GlassColors.textDim else Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                )
                Text(formatDue(task), color = GlassColors.textDim, style = MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = GlassColors.textDim)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTaskDialog(vm: AgentViewModel, onDismiss: () -> Unit, onRequestPermission: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var withReminder by remember { mutableStateOf(true) }
    var daily by remember { mutableStateOf(false) }
    var dateMillis by remember { mutableStateOf<Long?>(null) }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(0) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("کار جدید", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان کار") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GlassColors.primary,
                        unfocusedBorderColor = GlassColors.border,
                        cursorColor = GlassColors.primary,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = withReminder, onCheckedChange = { withReminder = it })
                    Text("یادآوری با هشدار", color = Color.White, modifier = Modifier.padding(start = 8.dp))
                }
                if (withReminder) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showDate = true },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.DateRange, contentDescription = null)
                            Text(" " + dateText(dateMillis))
                        }
                        OutlinedButton(
                            onClick = { showTime = true },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.Schedule, contentDescription = null)
                            Text(" " + timeText(hour, minute))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = daily, onCheckedChange = { daily = it })
                        Text("تکرار هر روز", color = Color.White)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank()) {
                    val due = if (withReminder && dateMillis != null) {
                        combine(dateMillis!!, hour, minute)
                    } else null
                    vm.addTask(title.trim(), due, withReminder && daily)
                    if (due != null) onRequestPermission()
                    onDismiss()
                }
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
        containerColor = Color(0xFF1B2340),
    )

    if (showDate) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dateMillis = dpState.selectedDateMillis
                    showDate = false
                }) { Text("تأیید") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("انصراف") } },
        ) {
            DatePicker(state = dpState)
        }
    }

    if (showTime) {
        val tpState = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    hour = tpState.hour
                    minute = tpState.minute
                    showTime = false
                }) { Text("تأیید") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("انصراف") } },
            text = { TimePicker(state = tpState) },
            containerColor = Color(0xFF1B2340),
        )
    }
}

private fun combine(dateMillis: Long, hour: Int, minute: Int): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = dateMillis }
    val year = utc.get(Calendar.YEAR)
    val month = utc.get(Calendar.MONTH)
    val day = utc.get(Calendar.DAY_OF_MONTH)
    return Calendar.getInstance().apply {
        set(year, month, day, hour, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun dateText(millis: Long?): String =
    if (millis == null) "تاریخ"
    else SimpleDateFormat("yyyy/MM/dd", Locale("fa")).format(Date(millis))

private fun timeText(hour: Int, minute: Int): String =
    String.format(Locale("fa"), "%02d:%02d", hour, minute)

private fun formatDue(task: Task): String {
    if (task.due <= 0L) return "بدون یادآوری"
    val base = SimpleDateFormat("HH:mm  yyyy/MM/dd", Locale("fa")).format(Date(task.due))
    return if (task.repeatDaily) "$base — هر روز" else base
}
