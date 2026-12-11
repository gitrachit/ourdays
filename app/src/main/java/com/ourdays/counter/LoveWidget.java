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
        updateAll(ctx);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String a = intent.getAction();
        if (ACTION_TICK.equals(a)
                || Intent.ACTION_TIME_CHANGED.equals(a)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(a)
                || Intent.ACTION_DATE_CHANGED.equals(a)
                || Intent.ACTION_BOOT_COMPLETED.equals(a)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)) {
            updateAll(ctx);
        }
    }

    @Override
    public void onDisabled(Context ctx) { cancelIfUnused(ctx); }

    static int[] ids(Context ctx, Class<?> cls) {
        int[] ids = AppWidgetManager.getInstance(ctx).getAppWidgetIds(new ComponentName(ctx, cls));
        return ids == null ? new int[0] : ids;
    }

    /** Refresh every small and long widget, then book the next day-tick. */
    static void updateAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] small = ids(ctx, LoveWidget.class), wide = ids(ctx, LoveWideWidget.class);
        if (small.length > 0) { RemoteViews v = build(ctx); for (int id : small) mgr.updateAppWidget(id, v); }
        if (wide.length > 0) { RemoteViews v = LoveWideWidget.build(ctx); for (int id : wide) mgr.updateAppWidget(id, v); }
        if (small.length + wide.length > 0) scheduleNext(ctx);
    }

    static void cancelIfUnused(Context ctx) {
        if (ids(ctx, LoveWidget.class).length + ids(ctx, LoveWideWidget.class).length > 0) return;
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (am != null) am.cancel(tickIntent(ctx));
    }

    static RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_love);
        LocalDateTime start = Love.start(ctx), now = LocalDateTime.now();
        v.setTextViewText(R.id.w_names, "together since\n" + start.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale.ENGLISH)));
        if (now.isBefore(start)) {
            long d = Love.days(now, start) + 1;
            v.setTextViewText(R.id.w_days, Love.num(d));
            v.setTextViewText(R.id.w_label, d == 1 ? "day to go ♥" : "days to go ♥");
        } else {
            long d = Love.days(start, now);
            v.setTextViewText(R.id.w_days, Love.num(d));
            v.setTextViewText(R.id.w_label, d == 1 ? "day ♥" : "days ♥");
        }
        Intent open = new Intent(ctx, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.w_root, pi);
        return v;
    }

    /**
     * Refresh years/days exactly when they change (11:53 pm), even if the phone is asleep or in
     * Doze. This is one tiny wake-up per day; hours/minutes/seconds come from the system clock live.
     */
    static void scheduleNext(Context ctx) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        if (am == null) return;
        LocalDateTime next = Love.nextDayTick(Love.start(ctx), LocalDateTime.now());
        long at = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + 500;
        boolean exact = android.os.Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
        try {
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, tickIntent(ctx));
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, tickIntent(ctx));
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, tickIntent(ctx));
        }
    }

    private static PendingIntent tickIntent(Context ctx) {
        Intent i = new Intent(ctx, LoveWidget.class).setAction(ACTION_TICK);
        return PendingIntent.getBroadcast(ctx, 1, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
