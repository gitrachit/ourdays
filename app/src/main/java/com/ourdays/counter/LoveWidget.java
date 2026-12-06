package com.ourdays.counter;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class LoveWidget extends AppWidgetProvider {
    static final String ACTION_TICK = "com.ourdays.counter.TICK";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        RemoteViews v = build(ctx);
        for (int id : ids) mgr.updateAppWidget(id, v);
        scheduleNext(ctx);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String a = intent.getAction();
        if (ACTION_TICK.equals(a)
                || Intent.ACTION_TIME_CHANGED.equals(a)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(a)
                || Intent.ACTION_DATE_CHANGED.equals(a)
                || Intent.ACTION_BOOT_COMPLETED.equals(a)) {
            updateAll(ctx);
        }
    }

    @Override
    public void onDisabled(Context ctx) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (am != null) am.cancel(tickIntent(ctx));
    }

    static void updateAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, LoveWidget.class));
        if (ids == null || ids.length == 0) return;
        RemoteViews v = build(ctx);
        for (int id : ids) mgr.updateAppWidget(id, v);
        scheduleNext(ctx);
    }

    static RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_love);
        LocalDateTime start = Love.start(ctx), now = LocalDateTime.now();
        v.setTextViewText(R.id.w_names, Love.names(ctx));
        if (now.isBefore(start)) {
            long d = Love.days(now, start) + 1;
            v.setTextViewText(R.id.w_days, Love.num(d));
            v.setTextViewText(R.id.w_label, d == 1 ? "day to go ♥" : "days to go ♥");
        } else {
            long d = Love.days(start, now);
            v.setTextViewText(R.id.w_days, Love.num(d));
            v.setTextViewText(R.id.w_label, d == 1 ? "day together ♥" : "days together ♥");
        }
        Intent open = new Intent(ctx, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.w_root, pi);
        return v;
    }

    /** Wake the widget the moment the day count changes (11:53 pm by default). */
    static void scheduleNext(Context ctx) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (am == null) return;
        LocalDateTime next = Love.nextDayTick(Love.start(ctx), LocalDateTime.now());
        long at = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + 2000;
        am.setWindow(AlarmManager.RTC, at, 60_000, tickIntent(ctx));
    }

    private static PendingIntent tickIntent(Context ctx) {
        Intent i = new Intent(ctx, LoveWidget.class).setAction(ACTION_TICK);
        return PendingIntent.getBroadcast(ctx, 1, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
