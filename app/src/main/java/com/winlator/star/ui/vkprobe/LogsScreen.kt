package com.winlator.star.ui.vkprobe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winlator.star.core.LogLocation
import java.io.File

private enum class LogSource(val label: String, val prefix: String) {
    AUTO("Auto logcat", "autolog_"),
    DXVM("DXVM", "dxvm_log"),
    MESA("Mesa WSI", "mesa_wsi"),
}

@Composable
fun LogsScreen() {
    val context = LocalContext.current
    var source by remember { mutableStateOf(LogSource.AUTO) }
    var filter by remember { mutableStateOf("") }
    val dir = remember(context, source) {
        when (source) {
            LogSource.AUTO -> LogLocation.resolveAppLogDir(context)
            LogSource.DXVM, LogSource.MESA -> LogLocation.resolveLogDir(context)
        }
    }
    val files = remember(dir, source) {
        dir.listFiles { f -> f.isFile && f.name.startsWith(source.prefix) }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
    val selected: File? = files.firstOrNull()
    val lines = remember(selected, filter) {
        val raw = selected?.readLines(Charsets.UTF_8) ?: emptyList()
        if (filter.isBlank()) raw.takeLast(120) else raw.filter { it.contains(filter, ignoreCase = true) }.takeLast(120)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Logs", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Session diagnostics", fontSize = 11.sp, color = VkProbeColors.Muted)

        VkCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LogSource.entries.forEach { s ->
                    OutlinedButton(
                        onClick = { source = s },
                        modifier = Modifier.weight(1f),
                    ) { Text(s.label, fontSize = 10.sp) }
                }
            }
            selected?.let {
                VkRow("File", it.name)
                VkRow("Size", "${it.length() / 1024} KB")
            } ?: VkRow("File", "none")
        }

        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it },
            label = { Text("Filter lines") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        VkCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Live output", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = {}) { Text("Copy all", fontSize = 10.sp) }
            }
            BasicText(
                text = lines.joinToString("\n").ifBlank { "(no lines)" },
                style = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = VkProbeColors.Text, lineHeight = 13.sp),
            )
        }
    }
}
