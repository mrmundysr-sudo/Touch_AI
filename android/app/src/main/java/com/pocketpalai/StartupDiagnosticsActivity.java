package com.pocketpal;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Separate process: this screen does not initialize React Native or model/audio libraries. */
public final class StartupDiagnosticsActivity extends Activity {
  private TextView reportView;
  private Button copyButton;
  private String report = "";

  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    int padding = (int) (20 * getResources().getDisplayMetrics().density);
    layout.setPadding(padding, padding, padding, padding);
    TextView title = new TextView(this);
    title.setText("Touch AI startup check");
    title.setTextSize(24);
    layout.addView(title);
    TextView instructions = new TextView(this);
    instructions.setText("Tap Start Touch AI. If it closes, reopen Touch AI, then tap Copy report and paste it into our chat. Reports stay on this phone unless you copy and share them.");
    instructions.setTextSize(16);
    layout.addView(instructions);
    Button start = new Button(this);
    start.setText("Start Touch AI");
    start.setOnClickListener(view -> {
      StartupDiagnostics.beginAttempt(this);
      refreshReport();
      try {
        startActivity(new Intent().setClassName(getPackageName(), "com.pocketpal.MainActivity"));
      } catch (Exception error) {
        report = "Could not start Touch AI: " + android.util.Log.getStackTraceString(error);
        reportView.setText(report);
        copyButton.setEnabled(true);
      }
    });
    layout.addView(start);
    copyButton = new Button(this);
    copyButton.setText("Copy report");
    copyButton.setOnClickListener(view -> {
      ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
      clipboard.setPrimaryClip(ClipData.newPlainText("Touch AI startup report", report));
      Toast.makeText(this, "Report copied. Paste it into our chat.", Toast.LENGTH_LONG).show();
    });
    layout.addView(copyButton);
    reportView = new TextView(this);
    reportView.setTextIsSelectable(true);
    reportView.setTextSize(14);
    ScrollView scroll = new ScrollView(this);
    scroll.addView(reportView);
    layout.addView(scroll, new LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
    setContentView(layout);
    refreshReport();
  }

  @Override public void onResume() {
    super.onResume();
    refreshReport();
  }

  private void refreshReport() {
    report = StartupDiagnostics.report(this);
    reportView.setText(report.isEmpty()
        ? "No crash report yet. Tap Start Touch AI to run the check." : report);
    copyButton.setEnabled(!report.isEmpty());
  }
}
