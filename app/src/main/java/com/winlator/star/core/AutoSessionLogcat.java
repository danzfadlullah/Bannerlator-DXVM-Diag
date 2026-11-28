package com.winlator.star.core;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/**
 * Diagnostic build feature: record the whole game session's own-process logcat
 * to Documents automatically, so the 10-second manual snapshot is not needed.
 *
 * The app can read its own log entries without root by filtering on its PID.
 * The streaming form (logcat -f) is deliberate here: the AHB failure happens
 * seconds into the session, after a one-shot start dump would have run.
 */
public final class AutoSessionLogcat {
    private static final String TAG = "AutoSessionLogcat";
    private static Process process;
    private static File output;

    private AutoSessionLogcat() {}

    public static synchronized void start(Context context) {
        stop();
        try {
            File dir = LogLocation.resolveLogDir(context);
            output = new File(dir, "autolog_" + LogcatCapture.timestamp() + ".log");
            String[] cmd = new String[]{
                    "logcat", "-v", "threadtime",
                    "--pid=" + android.os.Process.myPid(),
                    "-f", output.getAbsolutePath()
            };
            process = Runtime.getRuntime().exec(cmd);
            Log.i(TAG, "auto logcat started: " + output.getAbsolutePath());
        } catch (Exception e) {
            Log.w(TAG, "auto logcat start failed", e);
        }
    }

    public static synchronized void stop() {
        Process p = process;
        File out = output;
        process = null;
        output = null;
        if (p == null) return;
        // Log this BEFORE killing logcat so the line itself lands in the file.
        Log.i(TAG, "auto logcat stopping");
        p.destroy();
        try {
            p.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (out != null && out.isFile()) {
            File tmp = new File(out.getAbsolutePath() + ".tmp");
            try (BufferedReader r = new BufferedReader(new FileReader(out));
                 BufferedWriter w = new BufferedWriter(new FileWriter(tmp))) {
                String line;
                while ((line = r.readLine()) != null) {
                    w.write(LogcatCapture.redact(line));
                    w.write('\n');
                }
                w.write("=== end of auto logcat ===\n");
            } catch (Exception e) {
                Log.w(TAG, "auto logcat finalize failed", e);
            }
            if (tmp.isFile() && !tmp.renameTo(out)) {
                Log.w(TAG, "auto logcat rename failed: " + tmp.getAbsolutePath());
            }
        }
        Log.i(TAG, "auto logcat stopped");
    }
}
