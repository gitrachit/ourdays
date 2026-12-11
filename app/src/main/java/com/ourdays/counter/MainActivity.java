package com.ourdays.counter;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView names, since, days, dayLabel, clock, ymd, totals, next;
    private View panel;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            render();
            handler.postDelayed(this, 1000 - (System.currentTimeMillis() % 1000));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        names = findViewById(R.id.names);
        since = findViewById(R.id.since);
        days = findViewById(R.id.days);
        dayLabel = findViewById(R.id.dayLabel);
        clock = findViewById(R.id.clock);
        ymd = findViewById(R.id.ymd);
        totals = findViewById(R.id.totals);
        next = findViewById(R.id.next);
        panel = findViewById(R.id.editPanel);

        findViewById(R.id.editToggle).setOnClickListener(v -> {
            boolean show = panel.getVisibility() != View.VISIBLE;
            panel.setVisibility(show ? View.VISIBLE : View.GONE);
            if (show) {
                ScrollView sv = findViewById(R.id.scroll);
                sv.post(() -> sv.smoothScrollTo(0, panel.getBottom()));
            }
        });
        findViewById(R.id.addWidget).setOnClickListener(v -> pinWidget(LoveWidget.class));
        findViewById(R.id.addWideWidget).setOnClickListener(v -> pinWidget(LoveWideWidget.class));
    }

    private void pinWidget(Class<?> cls) {
        AppWidgetManager mgr = getSystemService(AppWidgetManager.class);
        if (mgr != null && mgr.isRequestPinAppWidgetSupported()) {
            mgr.requestPinAppWidget(new ComponentName(this, cls), null, null);
        } else {
            Toast.makeText(this, "Long-press your home screen → Widgets → Our Days", Toast.LENGTH_LONG).show();
        }
    }

    private void render() {
        LocalDateTime start = Love.start(this), now = LocalDateTime.now();
        names.setText(Love.names(this));
        since.setText(Love.sinceText(start));

        long secs = Duration.between(start, now).getSeconds();
        long d = Love.days(start, now);
        days.setText(Love.num(d));
        dayLabel.setText(d == 1 ? "day together" : "days together");
        clock.setText(String.format(Locale.US, "%02d h  %02d m  %02d s", (secs % 86400) / 3600, (secs % 3600) / 60, secs % 60));

        long[] b = Love.breakdown(start, now);
        StringBuilder sb = new StringBuilder();
        if (b[0] > 0) sb.append(Love.plural(b[0], "year")).append("  ·  ");
        sb.append(Love.plural(b[1], "month")).append("  ·  ").append(Love.plural(b[2], "day"));
        ymd.setText(sb.toString());

        totals.setText(Love.num(d / 7) + " weeks   ·   " + Love.num(secs / 3600) + " hours\n"
                + Love.num(secs / 60) + " minutes   ·   " + Love.num(secs) + " seconds");
        next.setText(Love.nextLine(start, now));
    }

    @Override protected void onResume() { super.onResume(); handler.post(tick); LoveWidget.updateAll(this); }
    @Override protected void onPause() { super.onPause(); handler.removeCallbacks(tick); }
}
