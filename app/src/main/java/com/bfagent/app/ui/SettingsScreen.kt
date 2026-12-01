package com.bfagent.app.ui

import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.bfagent.app.AgentViewModel
import com.bfagent.app.ui.theme.GlassCard
import com.bfagent.app.ui.theme.GlassColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(vm: AgentViewModel) {
    val ctx = LocalContext.current
    var apiKey by remember { mutableStateOf(vm.settings.apiKey) }
    var endpoint by remember { mutableStateOf(vm.settings.endpoint) }
    var model by remember { mutableStateOf(vm.settings.model) }
    var showKey by remember { mutableStateOf(false) }
    var endpointMenu by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<String?>(null) }
    var testing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val alarm = ctx.getSystemService(AlarmManager::class.java)
    val needsExactPermission = Build.VERSION.SDK_INT >= 31 &&
        (alarm?.canScheduleExactAlarms() == false)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("تنظیمات", style = MaterialTheme.typography.titleLarge, color = Color.White)

        GlassCard {
            Text("کلید API (GLM)", style = MaterialTheme.typography.titleSmall, color = Color.White)
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("مثلاً a1b2c3….xyz", color = GlassColors.textDim) },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Text(
                            if (showKey) "پنهان" else "نمایش",
                            color = GlassColors.primary,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GlassColors.primary,
                    unfocusedBorderColor = GlassColors.border,
                    cursorColor = GlassColors.primary,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )
            Text(
                "کلید رایگان: در سایت open.bigmodel.cn ثبت‌نام کن و از بخش API Keys کلید بگیر؛ مدل glm-4-flash رایگان است. کلید فقط روی گوشی خودت ذخیره می‌شود.",
                style = MaterialTheme.typography.labelSmall,
                color = GlassColors.textDim,
            )
        }

        GlassCard {
            Text("آدرس سرویس (Endpoint)", style = MaterialTheme.typography.titleSmall, color = Color.White)
            OutlinedTextField(
                value = endpoint,
                onValueChange = { endpoint = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { endpointMenu = true }) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "انتخاب", tint = GlassColors.textDim)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GlassColors.primary,
                    unfocusedBorderColor = GlassColors.border,
                    cursorColor = GlassColors.primary,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )
            DropdownMenu(expanded = endpointMenu, onDismissRequest = { endpointMenu = false }, containerColor = Color(0xFF1B2340)) {
                DropdownMenuItem(
                    text = { Text("BigModel (رایگان glm-4-flash)", color = Color.White) },
                    onClick = { endpoint = com.bfagent.app.glm.GlmClient.DEFAULT_ENDPOINT; endpointMenu = false },
                )
                DropdownMenuItem(
                    text = { Text("Z.ai", color = Color.White) },
                    onClick = { endpoint = com.bfagent.app.glm.GlmClient.ZAI_ENDPOINT; endpointMenu = false },
                )
            }
        }

        GlassCard {
            Text("نام مدل", style = MaterialTheme.typography.titleSmall, color = Color.White)
            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                modifier = Modifier.fillMaxWidth(),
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { model = "glm-4-flash" },
                    label = { Text("glm-4-flash (رایگان)") },
                )
                AssistChip(
                    onClick = { model = "glm-4.5-flash" },
                    label = { Text("glm-4.5-flash") },
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    vm.saveSettings(apiKey, endpoint, model)
                    Toast.makeText(ctx, "ذخیره شد ✓", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(14.dp),
            ) { Text("ذخیرهٔ تنظیمات") }
            OutlinedButton(
                onClick = {
                    if (apiKey.isBlank()) {
                        Toast.makeText(ctx, "اول کلید API را وارد کن", Toast.LENGTH_SHORT).show()
                    } else {
                        testing = true
                        testResult = null
                        scope.launch {
                            vm.testConnection(apiKey, endpoint, model) { result ->
                                testResult = result
                                testing = false
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                enabled = !testing,
            ) { Text(if (testing) "در حال تست…" else "تست اتصال") }
        }

        testResult?.let { result ->
            Surface(
                color = GlassColors.surfaceStrong,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(result, color = Color.White, modifier = Modifier.padding(12.dp))
            }
        }

        if (needsExactPermission) {
            GlassCard {
                Text("یادآوری دقیق", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text(
                    "برای اینکه هشدارها دقیقاً سر ساعت بزنند، این مجوز را بدهید (اندروید ۱۲ به بالا).",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassColors.textDim,
                )
                OutlinedButton(onClick = {
                    try {
                        ctx.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:com.bfagent.app"))
                        )
                    } catch (e: Exception) {
                        Toast.makeText(ctx, "صفحهٔ تنظیمات یافت نشد", Toast.LENGTH_SHORT).show()
                    }
                }, shape = RoundedCornerShape(12.dp)) { Text("دادن اجازه") }
            }
        }
    }
}
