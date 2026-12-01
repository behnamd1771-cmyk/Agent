package com.bfagent.app.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bfagent.app.AgentViewModel
import com.bfagent.app.data.ChatMessage
import com.bfagent.app.ui.theme.GlassColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(vm: AgentViewModel) {
    val ctx = LocalContext.current
    var input by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val rev = vm.chatRev
    val conv = vm.currentConv()
    val messages = conv?.messages ?: emptyList()

    LaunchedEffect(rev, messages.size) {
        val n = messages.size
        if (n > 0) listState.animateScrollToItem(n - 1)
    }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) input = text
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("ایجنت من", color = Color.White)
                    Text(
                        if (vm.settings.apiKey.isBlank()) "کلید API تنظیم نشده — تب تنظیمات"
                        else "مغز: ${vm.settings.model}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassColors.textDim,
                    )
                }
            },
            actions = {
                IconButton(onClick = { vm.newChat() }) {
                    Icon(Icons.Filled.Add, contentDescription = "گفتگوی جدید", tint = Color.White)
                }
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "تاریخچه", tint = Color.White)
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = Color(0xFF1B2340),
                ) {
                    DropdownMenuItem(
                        text = { Text("گفتگوی جدید", color = Color.White) },
                        onClick = {
                            vm.newChat()
                            menuOpen = false
                        },
                        leadingIcon = { Icon(Icons.Filled.Add, null, tint = GlassColors.primary) },
                    )
                    HorizontalDivider()
                    vm.conversations.forEach { c ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "${c.title}  (${c.messages.size})",
                                    color = if (c.id == vm.currentConvId) GlassColors.primary else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            onClick = {
                                vm.switchConv(c.id)
                                menuOpen = false
                            },
                            trailingIcon = {
                                IconButton(onClick = { vm.deleteConv(c.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = GlassColors.textDim)
                                }
                            },
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(Modifier.weight(1f)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages) { m -> Bubble(m) }
                if (vm.busy) {
                    item {
                        Text(
                            "… در حال فکر کردن",
                            color = GlassColors.textDim,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
                if (messages.isEmpty() && !vm.busy) {
                    item { EmptyHint() }
                }
            }
        }

        Surface(
            color = GlassColors.surface,
            border = BorderStroke(1.dp, GlassColors.border),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp),
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("پیام خود را بنویسید…", color = GlassColors.textDim) },
                    modifier = Modifier.weight(1f),
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        cursorColor = GlassColors.primary,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                IconButton(onClick = {
                    try {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                        }
                        voiceLauncher.launch(intent)
                    } catch (e: Exception) {
                        Toast.makeText(ctx, "تشخیص گفتار روی این دستگاه در دسترس نیست", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Icon(Icons.Filled.Mic, contentDescription = "ورودی صوتی", tint = GlassColors.textDim)
                }
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            vm.send(input.trim())
                            input = ""
                        }
                    },
                    enabled = !vm.busy,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "ارسال",
                        tint = if (vm.busy) GlassColors.textDim else GlassColors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun Bubble(m: ChatMessage) {
    val mine = m.role == "user"
    val time = remember(m.time) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(m.time))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Surface(
            color = if (mine) GlassColors.bubbleMine else GlassColors.surface,
            border = BorderStroke(1.dp, GlassColors.border),
            shape = RoundedCornerShape(
                topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp,
            ),
        ) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                SelectionContainer {
                    Text(m.content, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    time,
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassColors.textDim,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}

@Composable
private fun EmptyHint() {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("👋 سلام!", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Text(
            "هر چیزی می‌خواهی بپرس یا بنویس.\nکارهای روزانه‌ات را هم در تب «کارها» با یادآوری بچین.",
            color = GlassColors.textDim,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
