package nl.michiel.updater;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.DateFormat;
import java.util.Date;

public class MainActivity extends Activity {

    private TextView log;
    private Button check;
    private CheckBox auto;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(build());

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        long last = getSharedPreferences(Updater.PREFS, Context.MODE_PRIVATE).getLong("lastRun", 0);
        log.setText(Tracked.ALL.length + " apps gevolgd.\nLaatste check: "
                + (last == 0 ? "nooit" : DateFormat.getDateTimeInstance().format(new Date(last)))
                + "\n");
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private android.view.View build() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView title = new TextView(this);
        title.setText("App Updater");
        title.setTextSize(22);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        check = new Button(this);
        check.setText("Nu controleren");
        check.setOnClickListener(v -> run());
        root.addView(check, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        auto = new CheckBox(this);
        auto.setText("Dagelijks automatisch controleren");
        auto.setChecked(Schedule.enabled(this));
        auto.setOnCheckedChangeListener((b, on) -> Schedule.set(this, on));
        root.addView(auto, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        log = new TextView(this);
        log.setTextSize(13);
        log.setMovementMethod(new ScrollingMovementMethod());
        log.setTextIsSelectable(true);
        scroll.addView(log, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        return root;
    }

    private void run() {
        check.setEnabled(false);
        log.setText("");
        new Thread(() -> {
            Updater.runAll(getApplicationContext(), line -> runOnUiThread(() -> {
                android.util.Log.i("updater", line);
                log.append(line + "\n");
                log.post(() -> {
                    if (log.getParent() instanceof ScrollView) {
                        ((ScrollView) log.getParent()).fullScroll(ScrollView.FOCUS_DOWN);
                    }
                });
            }));
            runOnUiThread(() -> check.setEnabled(true));
        }, "updater").start();
    }
}
