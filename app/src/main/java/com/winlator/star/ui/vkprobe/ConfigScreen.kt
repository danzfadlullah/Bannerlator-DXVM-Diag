package com.winlator.star.ui.vkprobe

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winlator.star.R
import com.winlator.star.container.ContainerManager
import com.winlator.star.contents.ContentProfile
import com.winlator.star.contents.ContentsManager
import com.winlator.star.contents.WrapperManager
import com.winlator.star.core.StringUtils

@Composable
fun ConfigScreen() {
    val context = LocalContext.current
    val containers = remember(context) { ContainerManager(context).getContainers() }
    val container = containers.firstOrNull()
    val manager = remember(context) { WrapperManager(context) }

    var autoLog by remember { mutableStateOf(true) }
    var callLog by remember { mutableStateOf(true) }
    var dark by remember { mutableStateOf(true) }
    var lastImportedId by remember { mutableStateOf<String?>(null) }

    val graphics = remember { mutableStateListOf<String>() }
    val dxwrappers = remember { context.resources.getStringArray(R.array.dxwrapper_entries).toList() }
    val wines = remember { mutableStateListOf<String>() }
    LaunchedEffect(Unit) {
        graphics.clear()
        graphics.addAll(WrapperManager.driverEntries(context, context.resources.getStringArray(R.array.graphics_driver_entries)))
        wines.clear()
        wines.addAll(context.resources.getStringArray(R.array.wine_entries))
        val cm = ContentsManager(context)
        for (p in (cm.getProfiles(ContentProfile.ContentType.CONTENT_TYPE_WINE) ?: emptyList())) wines.add(ContentsManager.getEntryName(p))
        for (p in (cm.getProfiles(ContentProfile.ContentType.CONTENT_TYPE_PROTON) ?: emptyList())) wines.add(ContentsManager.getEntryName(p))
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            lastImportedId = manager.importWrapper(uri, "DXVM Diag wrapper")
            graphics.clear()
            graphics.addAll(WrapperManager.driverEntries(context, context.resources.getStringArray(R.array.graphics_driver_entries)))
        }
    }

    fun saveContainer(block: () -> Unit) {
        if (container == null) {
            Toast.makeText(context, "No container configured", Toast.LENGTH_SHORT).show()
            return
        }
        block()
        container.saveData()
    }

    fun displayFor(id: String, options: List<String>): String =
        options.firstOrNull { StringUtils.parseIdentifier(it) == id } ?: id

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Pengaturan", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("DXVM Diag configuration", fontSize = 11.sp, color = VkProbeColors.Muted)

        VkSectionTitle("CONTAINER")
        VkCard {
            VkSelector(
                label = "Wine / Proton",
                options = wines,
                selected = displayFor(container?.wineVersion ?: "", wines),
                onSelect = { v -> saveContainer { container?.setWineVersion(StringUtils.parseIdentifier(v)) } },
                onHelp = { Toast.makeText(context, "Wine or Proton runtime used by this container", Toast.LENGTH_SHORT).show() },
                onDownload = { Toast.makeText(context, "Install a Wine/Proton profile from the store", Toast.LENGTH_SHORT).show() },
                onSettings = { Toast.makeText(context, "Wine configuration", Toast.LENGTH_SHORT).show() },
            )
            VkSelector(
                label = "Graphics Driver",
                options = graphics,
                selected = displayFor(container?.graphicsDriver ?: "", graphics),
                onSelect = { v -> saveContainer { container?.setGraphicsDriver(StringUtils.parseIdentifier(v)) } },
                onHelp = { Toast.makeText(context, "Wrapper / graphics driver shim", Toast.LENGTH_SHORT).show() },
                onDownload = { picker.launch("*/*") },
                onSettings = { Toast.makeText(context, "Graphics driver configuration", Toast.LENGTH_SHORT).show() },
            )
            VkSelector(
                label = "DX Wrapper",
                options = dxwrappers,
                selected = displayFor(container?.getDXWrapper() ?: "", dxwrappers),
                onSelect = { v -> saveContainer { container?.setDXWrapper(StringUtils.parseIdentifier(v)) } },
                onHelp = { Toast.makeText(context, "DXVK / VKD3D translation layer", Toast.LENGTH_SHORT).show() },
                onDownload = { Toast.makeText(context, "Install DXVK/VKD3D from the component store", Toast.LENGTH_SHORT).show() },
                onSettings = { Toast.makeText(context, "DXVK configuration", Toast.LENGTH_SHORT).show() },
            )
            ConfigField("Renderer", displayFor(container?.getRenderer() ?: "", listOf("OpenGL", "Vulkan", "SurfaceFlinger")))
            ConfigField("Resolution", container?.getScreenSize() ?: "")
            ConfigField("Env vars", container?.getEnvVars() ?: "")
        }

        VkSectionTitle("WRAPPER MANAGER")
        VkCard {
            graphics.forEach { label ->
                val id = StringUtils.parseIdentifier(label)
                ConfigField(label, if (id == container?.graphicsDriver) "active" else "available")
            }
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
private fun VkSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onHelp: () -> Unit,
    onDownload: () -> Unit,
    onSettings: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, fontSize = 10.sp, color = VkProbeColors.Muted)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.weight(1f)) {
                Button(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = VkProbeColors.Panel2),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(selected, fontSize = 12.sp, maxLines = 1)
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontSize = 12.sp) },
                            onClick = { onSelect(option); expanded = false },
                        )
                    }
                }
            }
            IconButton(onClick = onHelp, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Help, contentDescription = "Help", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDownload, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.CloudDownload, contentDescription = "Download", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onSettings, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", modifier = Modifier.size(18.dp))
            }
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
