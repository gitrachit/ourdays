package com.ourdays.counter;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView names, since, days, dayLabel, clock, ymd, totals, next, pickDate, pickTime;
    private EditText name1, name2;
    private View editPanel;
    private LocalDate selDate;
    private LocalTime selTime;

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
        pickDate = findViewById(R.id.pickDate);
        pickTime = findViewById(R.id.pickTime);
        name1 = findViewById(R.id.name1);
        name2 = findViewById(R.id.name2);
        editPanel = findViewById(R.id.editPanel);

        loadForm();

        findViewById(R.id.editToggle).setOnClickListener(v -> {
            boolean show = editPanel.getVisibility() != View.VISIBLE;
            editPanel.setVisibility(show ? View.VISIBLE : View.GONE);
            if (show) {
                loadForm();
                ScrollView sv = findViewById(R.id.scroll);
                sv.post(() -> sv.smoothScrollTo(0, editPanel.getBottom()));
            }
        });

        pickDate.setOnClickListener(v -> new DatePickerDialog(this,
                (dp, y, m, d) -> { selDate = LocalDate.of(y, m + 1, d); updatePickers(); },
                selDate.getYear(), selDate.getMonthValue() - 1, selDate.getDayOfMonth()).show());

        pickTime.setOnClickListener(v -> new TimePickerDialog(this,
                (tp, h, min) -> { selTime = LocalTime.of(h, min); updatePickers(); },
                selTime.getHour(), selTime.getMinute(), DateFormat.is24HourFormat(this)).show());

        findViewById(R.id.save).setOnClickListener(v -> {
            Love.save(this, name1.getText().toString(), name2.getText().toString(), LocalDateTime.of(selDate, selTime));
            LoveWidget.updateAll(this);
            hideKeyboard();
            editPanel.setVisibility(View.GONE);
            render();
            Toast.makeText(this, "Saved ♥", Toast.LENGTH_SHORT).show();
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

    private void loadForm() {
        LocalDateTime s = Love.start(this);
        selDate = s.toLocalDate();
        selTime = s.toLocalTime();
        name1.setText(Love.name1(this));
        name2.setText(Love.name2(this));
        updatePickers();
    }

    private void updatePickers() {
        pickDate.setText(selDate.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)));
        pickTime.setText(selTime.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)).toLowerCase(Locale.ENGLISH));
    }

    private void hideKeyboard() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        View f = getCurrentFocus();
        if (imm != null && f != null) imm.hideSoftInputFromWindow(f.getWindowToken(), 0);
    }

    private void render() {
        LocalDateTime start = Love.start(this), now = LocalDateTime.now();
        names.setText(Love.names(this));
        since.setText(Love.sinceText(start));

        if (now.isBefore(start)) {
            Duration left = Duration.between(now, start);
            long s = left.getSeconds();
            days.setText(Love.num(s / 86400));
            dayLabel.setText("days to go");
            clock.setText(String.format(Locale.US, "%02d : %02d : %02d", (s % 86400) / 3600, (s % 3600) / 60, s % 60));
            ymd.setText("");
            totals.setText("");
            next.setText("");
            return;
        }

        long d = Love.days(start, now);
        days.setText(Love.num(d));
        dayLabel.setText(d == 1 ? "day together" : "days together");

        long secs = Duration.between(start, now).getSeconds();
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
