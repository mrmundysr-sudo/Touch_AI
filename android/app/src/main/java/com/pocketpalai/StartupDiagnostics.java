package com.pocketpal;

import android.app.ActivityManager;
import android.app.Application;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.os.Build;
import android.os.Process;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Local, opt-in-to-copy startup diagnostics. Never uploads a report. */
public final class StartupDiagnostics {
  private static final String FILE = "touch-ai-startup-crash.txt";
  private StartupDiagnostics() {}

  public static boolean isDiagnosticsProcess(Context context) {
    if (Build.VERSION.SDK_INT >= 28) {
      return (context.getPackageName() + ":diagnostics").equals(Application.getProcessName());
    }
    ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
    if (manager != null && manager.getRunningAppProcesses() != null) {
      for (ActivityManager.RunningAppProcessInfo process : manager.getRunningAppProcesses()) {
        if (process.pid == Process.myPid()) {
          return (context.getPackageName() + ":diagnostics").equals(process.processName);
        }
      }
    }
    return false;
  }

  public static void install(Context context) {
    if (isDiagnosticsProcess(context)) return;
    final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
    Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
      try {
        String report = "Touch AI 0.1.1 startup diagnostic\nAndroid " + Build.VERSION.RELEASE
            + " / " + Build.MANUFACTURER + " " + Build.MODEL
            + "\nThread: " + thread.getName() + "\n\n" + Log.getStackTraceString(error);
        byte[] bytes = report.substring(0, Math.min(report.length(), 48000))
            .getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream output = new FileOutputStream(new File(context.getFilesDir(), FILE))) {
          output.write(bytes);
          output.getFD().sync();
        }
      } catch (Throwable ignored) {
        // Recording must never replace Android's original crash handling.
      } finally {
        if (previous != null) previous.uncaughtException(thread, error);
        else {
          Process.killProcess(Process.myPid());
          System.exit(10);
        }
      }
    });
  }

  public static void beginAttempt(Context context) {
    new File(context.getFilesDir(), FILE).delete();
    context.getSharedPreferences("startup-diagnostics", Context.MODE_PRIVATE).edit()
        .putLong("attempt", System.currentTimeMillis()).commit();
  }

  public static String report(Context context) {
    File file = new File(context.getFilesDir(), FILE);
    try {
      if (file.isFile()) {
        try (java.io.FileInputStream input = new java.io.FileInputStream(file)) {
          byte[] bytes = new byte[(int) Math.min(file.length(), 64000)];
          int count = 0;
          int read;
          while (count < bytes.length && (read = input.read(bytes, count, bytes.length - count)) > 0) {
            count += read;
          }
          return new String(bytes, 0, count, StandardCharsets.UTF_8);
        }
      }
      long attempt = context.getSharedPreferences("startup-diagnostics", Context.MODE_PRIVATE)
          .getLong("attempt", 0);
      if (attempt == 0 || Build.VERSION.SDK_INT < 30) return "";
      ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
      if (manager == null) return "";
      List<ApplicationExitInfo> exits = manager.getHistoricalProcessExitReasons(
          context.getPackageName(), 0, 12);
      for (ApplicationExitInfo exit : exits) {
        if (context.getPackageName().equals(exit.getProcessName())
            && exit.getTimestamp() >= attempt
            && (exit.getReason() == ApplicationExitInfo.REASON_CRASH
                || exit.getReason() == ApplicationExitInfo.REASON_CRASH_NATIVE
                || exit.getReason() == ApplicationExitInfo.REASON_ANR)) {
          return "Touch AI 0.1.1 startup diagnostic\nAndroid " + Build.VERSION.RELEASE
              + " / " + Build.MANUFACTURER + " " + Build.MODEL
              + "\nAndroid exit reason: " + exit.getReason()
              + "\nStatus: " + exit.getStatus()
              + "\nDescription: " + exit.getDescription()
              + "\nNo Java stack trace was captured. A native crash may need a system bug report.";
        }
      }
    } catch (Exception error) {
      return "Could not read startup report: " + error.getClass().getSimpleName();
    }
    return "";
  }
}
