package com.winlator.star.ui.vkprobe

import android.app.Activity
import android.widget.Toast
import com.winlator.star.container.ContainerManager
import com.winlator.star.container.Shortcut
import com.winlator.star.ui.screens.launchShortcutNow
import java.io.File

data class AioResult(
    val backend: String,
    val avg: String,
    val min: String,
    val low1: String,
    val state: String,
)

object AioRunner {
    private const val AIO_DIR = ".wine/drive_c/AIO Graphics Test v2"
    private const val RESULTS_DIR = "$AIO_DIR/AIO Results/Benchmark"
    private const val EXE = "AIO-Graphics-Test-64bit.exe"

    fun run(activity: Activity, backend: String?) {
        val container = ContainerManager(activity).getContainers().firstOrNull()
        if (container == null) {
            Toast.makeText(activity, "No container is configured", Toast.LENGTH_SHORT).show()
            return
        }
        val exe = File(File(container.rootDir, AIO_DIR), EXE)
        if (!exe.isFile) {
            Toast.makeText(activity, "AIO Graphics Test is not staged in this container", Toast.LENGTH_SHORT).show()
            return
        }
        val args = if (backend.isNullOrBlank()) "--sweep 15" else "--cube $backend --bench 15 --autoclose 5"
        val desktop = File(activity.filesDir, "vkprobe_aio_${System.currentTimeMillis()}.desktop")
        desktop.writeText(
            "[Desktop Entry]\n" +
                "Type=Application\n" +
                "Name=AIO Graphics Test\n" +
                "Exec=\"${exe.absolutePath}\" $args\n",
        )
        val shortcut = Shortcut(container, desktop)
        launchShortcutNow(activity, shortcut)
    }

    fun results(activity: Activity): List<AioResult> {
        val container = ContainerManager(activity).getContainers().firstOrNull() ?: return emptyList()
        val dir = File(container.rootDir, RESULTS_DIR)
        if (!dir.isDirectory) return emptyList()
        val apis = listOf("vulkan", "gl", "dx12", "dx11", "dx10", "dx9", "dx8", "ddraw2d")
        return apis.map { api ->
            val file = File(dir, "AIO-Graphics-Test_bench_${api}.txt")
            val line = if (file.isFile) file.readLines().firstOrNull { it.contains("|") } else null
            val parts = line?.split('|')?.map { it.trim() } ?: emptyList()
            AioResult(
                backend = api.uppercase(),
                avg = parts.getOrNull(0) ?: "—",
                min = parts.getOrNull(1) ?: "—",
                low1 = parts.getOrNull(3) ?: parts.getOrNull(2) ?: "—",
                state = if (line == null) "idle" else "pass",
            )
        }
    }
}
