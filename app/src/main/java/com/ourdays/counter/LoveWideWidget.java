package com.ourdays.counter;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.time.LocalDateTime;

/** The long 4×2 widget: "together since", and years · months · days · hours · mins · secs. */
public class LoveWideWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        LoveWidget.updateAll(ctx);
    }

    @Override
    public void onDisabled(Context ctx) { LoveWidget.cancelIfUnused(ctx); }

    static RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_wide);
        LocalDateTime start = Love.start(ctx), now = LocalDateTime.now();
        v.setTextViewText(R.id.w2_since, Love.sinceText(start));

        long y = 0, m = 0, d = 0;
        if (!now.isBefore(start)) {
            long[] ymd = Love.yearsMonthsDays(start, now);
            y = ymd[0];
            m = ymd[1];
            d = ymd[2];
        }
        v.setTextViewText(R.id.w2_years, Long.toString(y));
        v.setTextViewText(R.id.w2_months, Long.toString(m));
        v.setTextViewText(R.id.w2_days, Long.toString(d));

        // Hours / minutes / seconds tick live: each TextClock runs in a zone shifted by the start time.
        String zone = Love.elapsedZone(start);
        v.setString(R.id.w2_hours, "setTimeZone", zone);
        v.setString(R.id.w2_mins, "setTimeZone", zone);
        v.setString(R.id.w2_secs, "setTimeZone", zone);

        PendingIntent pi = PendingIntent.getActivity(ctx, 0, new Intent(ctx, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.w2_root, pi);
        return v;
    }
}
