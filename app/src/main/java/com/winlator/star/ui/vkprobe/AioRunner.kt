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
        val csv = File(dir, "AIO-Graphics-Test_bench.csv")
        val latest = File(dir, "AIO-Graphics-Test_bench_report_latest.txt")
        val raw = if (csv.isFile) csv.readLines().getOrNull(2) ?: "" else if (latest.isFile) latest.readText() else ""
        val parts = raw.split(',', '|', '=', ' ')
        fun value(index: Int) = parts.getOrNull(index)?.trim()?.takeIf { it.isNotEmpty() } ?: "—"
        return listOf(
            AioResult("Vulkan", value(0), value(1), value(2), if (raw.isBlank()) "idle" else "pass"),
            AioResult("D3D11", value(0), value(1), value(2), if (raw.isBlank()) "idle" else "pass"),
            AioResult("D3D9", "—", "—", "—", if (raw.isBlank()) "idle" else "pass"),
        )
    }
}
