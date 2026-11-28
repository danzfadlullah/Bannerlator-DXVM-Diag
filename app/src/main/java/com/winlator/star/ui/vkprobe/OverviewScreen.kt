package com.winlator.star.ui.vkprobe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OverviewScreen() {
    val scroll = rememberScrollState()
    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("VkProbe", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Wrapper debugger", fontSize = 11.sp, color = VkProbeColors.Muted)

        VkCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Active Wrapper", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                VkStatusPill("Loaded")
            }
            Text("Vulkan Wrapper ICD", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("libvulkan_wrapper.so · v0.2.11", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = VkProbeColors.Muted)
            VkRow("Host GPU", "Mali-G615 MC2")
            VkRow("Host driver", "44.1.0")
            VkRow("Present mode", "MAILBOX")
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            VkCard(Modifier.weight(1f)) {
                Text("DXVK", fontSize = 11.sp, color = VkProbeColors.Muted)
                Text("2.3.1", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("gplasync · D3D9–11", fontSize = 10.sp, color = VkProbeColors.Muted)
            }
            VkCard(Modifier.weight(1f)) {
                Text("VKD3D", fontSize = 11.sp, color = VkProbeColors.Muted)
                Text("2.12", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Proton · D3D12", fontSize = 10.sp, color = VkProbeColors.Muted)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            VkCard(Modifier.weight(1f)) {
                Text("VULKAN API", fontSize = 11.sp, color = VkProbeColors.Muted)
                Text("1.3.128", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("host 1.3.247 · exposed", fontSize = 10.sp, color = VkProbeColors.Muted)
            }
            VkCard(Modifier.weight(1f)) {
                Text("BOX64 / WINE", fontSize = 11.sp, color = VkProbeColors.Muted)
                Text("0.3.1", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Wine 9.2 · wow64", fontSize = 10.sp, color = VkProbeColors.Muted)
            }
        }

        VkCard {
            Text("Debug switches", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            var hud by remember { mutableStateOf(true) }
            var logging by remember { mutableStateOf(true) }
            var validation by remember { mutableStateOf(false) }
            var bcn by remember { mutableStateOf(true) }
            VkSwitch("DXVK HUD overlay", "DXVK_HUD=devinfo,fps", hud) { hud = it }
            VkSwitch("Wrapper call logging", "WRAPPER_LOG_LEVEL=error", logging) { logging = it }
            VkSwitch("Validation layer", "VK_LAYER_KHRONOS_validation", validation) { validation = it }
            VkSwitch("BCn emulation", "WRAPPER_BCN_MODE=fast", bcn) { bcn = it }
        }

        VkCard {
            Text("Required extensions", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("11 exposed · 1 emulated · 1 missing", fontSize = 10.sp, color = VkProbeColors.Muted)
        }

        VkCard {
            Text("Live log", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Column(Modifier.fillMaxWidth().height(150.dp)) {
                BasicText(
                    "I wrapper: loading host ICD vulkan.mali.so\n" +
                        "I dxvk: DXVK v2.3.1-gplasync (Wrapper)\n" +
                        "W dxvk: VK_EXT_transform_feedback emulated\n" +
                        "E dxvk: graphics_pipeline_library not supported\n" +
                        "✓ wrapper: swapchain created 2400x1080 MAILBOX",
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFC9C9D4),
                        lineHeight = 16.sp,
                    ),
                )
            }
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Text("Copy full debug report")
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun VkSwitch(label: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(sub, fontSize = 10.sp, color = VkProbeColors.Muted, fontFamily = FontFamily.Monospace)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VkProbeColors.Red),
        )
    }
}
