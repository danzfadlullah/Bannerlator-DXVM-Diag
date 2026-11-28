package com.winlator.star.ui.vkprobe

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winlator.star.contents.WrapperManager

@Composable
fun ConfigScreen() {
    val context = LocalContext.current
    val manager = remember(context) { WrapperManager(context) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) lastImportedId = manager.importWrapper(uri, "DXVM Diag wrapper")
    }
    var autoLog by remember { mutableStateOf(true) }
    var callLog by remember { mutableStateOf(true) }
    var dark by remember { mutableStateOf(true) }
    var lastImportedId by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Pengaturan", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("DXVM Diag configuration", fontSize = 11.sp, color = VkProbeColors.Muted)

        VkSectionTitle("CONTAINER")
        VkCard {
            ConfigField("Wine / Proton", "Wine 9.2 wow64")
            ConfigField("DXVK", "2.3.1 gplasync")
            ConfigField("VKD3D", "2.12")
            ConfigField("DX wrapper", "dxvk+vkd3d")
            ConfigField("Renderer", "Vulkan")
            ConfigField("Resolution", "2400×1080")
            ConfigField("Env vars", "DXVM_WSI_AHB=1 · 14 vars")
        }

        VkSectionTitle("WRAPPER MANAGER")
        VkCard {
            ConfigField("DXVM v0.2.11", "active")
            ConfigField("GameNative wrapper", "libvulkan_wrapper.so")
            ConfigField("Original v0.1", "inactive")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { picker.launch("*/*") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = VkProbeColors.Red),
                ) { Text("＋ Add / Import", fontSize = 11.sp) }
                OutlinedButton(onClick = { lastImportedId?.let { manager.deleteImported(it); lastImportedId = null } }) {
                    Text("－ Remove imported", fontSize = 10.sp)
                }
            }
        }

        VkSectionTitle("PRESET BUNDLE")
        VkCard {
            ConfigField("Preset DXVM Diag", "ready")
            Text("Wine 9.2 + DXVK 2.3.1 + VKD3D 2.12 diunduh otomatis saat container pertama dibuat.", fontSize = 10.sp, color = VkProbeColors.Muted)
        }

        VkSectionTitle("APPLICATION")
        VkCard {
            VkSwitchRow("Auto logcat", "Simpan log tiap sesi ke Documents", autoLog) { autoLog = it }
            VkSwitchRow("Wrapper call logging", "DXVM_CMD_LOG_LEVEL=error", callLog) { callLog = it }
            VkSwitchRow("Dark theme", "VkProbe palette", dark) { dark = it }
            VkRow("About", "DXVM Diag 3.2.2 · com.winlator.bannerdiag")
        }
    }
}

@Composable
private fun ConfigField(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 11.sp, color = VkProbeColors.Muted)
    }
}

@Composable
private fun VkSwitchRow(label: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(sub, fontSize = 10.sp, color = VkProbeColors.Muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VkProbeColors.Red),
        )
    }
}
