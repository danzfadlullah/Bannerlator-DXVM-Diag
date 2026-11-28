package com.winlator.star.ui.vkprobe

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winlator.star.ui.findActivity

private val BACKENDS = listOf("Vulkan", "OpenGL", "D3D12", "D3D11", "D3D10", "D3D9", "D3D8", "DirectDraw")

@Composable
fun AioScreen() {
    val activity = LocalContext.current.findActivity()
    val results = activity?.let { AioRunner.results(it) } ?: emptyList()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("AIO Graphics Test", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Direct container benchmark", fontSize = 11.sp, color = VkProbeColors.Muted)

        VkCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Unattended sweep", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                VkStatusPill("--sweep 15")
            }
            Text("Jalankan 8 backend bergantian, 15 detik tiap, lalu tutup otomatis.", fontSize = 11.sp, color = VkProbeColors.Muted)
            Button(
                onClick = { activity?.let { AioRunner.run(it, null) } },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VkProbeColors.Red),
            ) { Text("▶ Run all backends") }
        }

        VkCard {
            Text("Single backend", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("--cube <api> --bench 15 --autoclose 5", fontSize = 10.sp, color = VkProbeColors.Muted)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BACKENDS.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { backend ->
                            OutlinedButton(
                                onClick = { activity?.let { AioRunner.run(it, backend.lowercase()) } },
                                modifier = Modifier.weight(1f),
                            ) { Text(backend, fontSize = 12.sp) }
                        }
                    }
                }
            }
        }

        VkCard {
            Text("Latest result", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("AIO Results/Benchmark", fontSize = 10.sp, color = VkProbeColors.Green)
            results.forEach { r ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(r.backend, fontSize = 11.sp)
                    Text("${r.avg} / ${r.min} / ${r.low1}", fontSize = 11.sp, color = VkProbeColors.Muted)
                }
            }
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Copy result summary") }
        }
    }
}
