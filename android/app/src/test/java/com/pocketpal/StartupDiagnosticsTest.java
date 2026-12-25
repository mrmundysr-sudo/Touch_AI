package com.pocketpal;

import static org.junit.Assert.*;
import android.app.Application;
import android.content.Context;
import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
public class StartupDiagnosticsTest {
  private Context context;
  private Thread.UncaughtExceptionHandler original;

  @Before public void setup() {
    context = RuntimeEnvironment.getApplication();
    original = Thread.getDefaultUncaughtExceptionHandler();
    clear();
  }

  @After public void cleanup() {
    Thread.setDefaultUncaughtExceptionHandler(original);
    clear();
  }

  private void clear() {
    new File(context.getFilesDir(), "touch-ai-startup-crash.txt").delete();
    context.getSharedPreferences("startup-diagnostics", Context.MODE_PRIVATE)
        .edit().clear().commit();
  }

  @Test public void capturesExceptionAndDelegatesOriginalCrashHandling() {
    AtomicBoolean delegated = new AtomicBoolean(false);
    Thread.setDefaultUncaughtExceptionHandler((thread, error) -> delegated.set(true));
    StartupDiagnostics.install(context);
    Thread.getDefaultUncaughtExceptionHandler().uncaughtException(
        Thread.currentThread(), new IllegalStateException("startup-test-marker"));
    String report = StartupDiagnostics.report(context);
    assertTrue(report.contains("startup-test-marker"));
    assertTrue(report.contains("IllegalStateException"));
    assertTrue(delegated.get());
  }

  @Test public void newAttemptRemovesOldReportAndRecordsTimestamp() {
    Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {});
    StartupDiagnostics.install(context);
    Thread.getDefaultUncaughtExceptionHandler().uncaughtException(
        Thread.currentThread(), new IllegalStateException("old-report"));
    StartupDiagnostics.beginAttempt(context);
    assertFalse(new File(context.getFilesDir(), "touch-ai-startup-crash.txt").exists());
    assertTrue(context.getSharedPreferences("startup-diagnostics", Context.MODE_PRIVATE)
        .getLong("attempt", 0) > 0);
  }

  @Test public void freshInstallHasNoReport() {
    assertEquals("", StartupDiagnostics.report(context));
  }
}
