package com.ourdays.counter;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/** Everything about "our" date: storage and the arithmetic of time together. */
final class Love {
    private Love() {}

    // Defaults: Shiny & Rachit, 21 July 2026, 11:53 pm
    static final String DEFAULT_NAME1 = "Shiny";
    static final String DEFAULT_NAME2 = "Rachit";
    static final LocalDateTime DEFAULT_START = LocalDateTime.of(2026, 7, 21, 23, 53);

    private static final int[] MARKS = {50, 100, 150, 200, 250, 300, 365, 400, 500, 600, 700, 730, 800, 900, 1000,
            1095, 1111, 1200, 1461, 1500, 1826, 2000, 2222, 2500, 3000, 3333, 3650, 4000, 5000, 6000, 7000, 7305,
            8000, 9000, 10000, 11111, 12000, 15000, 20000};

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("love", Context.MODE_PRIVATE);
    }

    static String name1(Context c) { return prefs(c).getString("name1", DEFAULT_NAME1); }
    static String name2(Context c) { return prefs(c).getString("name2", DEFAULT_NAME2); }

    static LocalDateTime start(Context c) {
        String s = prefs(c).getString("start", null);
        if (s == null) return DEFAULT_START;
        try { return LocalDateTime.parse(s); } catch (Exception e) { return DEFAULT_START; }
    }

    static void save(Context c, String n1, String n2, LocalDateTime start) {
        prefs(c).edit()
                .putString("name1", n1.trim())
                .putString("name2", n2.trim())
                .putString("start", start.withSecond(0).withNano(0).toString())
                .apply();
    }

    static String names(Context c) {
        String a = name1(c), b = name2(c);
        if (a.isEmpty() && b.isEmpty()) return "Us";
        if (a.isEmpty()) return b;
        if (b.isEmpty()) return a;
        return a + " & " + b;
    }

    /** Full 24-hour days since the start moment (ticks over at the same time each day). */
    static long days(LocalDateTime start, LocalDateTime now) {
        return Duration.between(start, now).toDays();
    }

    /** Next moment the day count goes up by one. */
    static LocalDateTime nextDayTick(LocalDateTime start, LocalDateTime now) {
        if (now.isBefore(start)) return start;
        return start.plusDays(days(start, now) + 1);
    }

    /** {years, months, days, hours, minutes, seconds} on the calendar since start. */
    static long[] breakdown(LocalDateTime start, LocalDateTime now) {
        long months = ChronoUnit.MONTHS.between(start, now);
        LocalDateTime anchor = start.plusMonths(months);
        Duration d = Duration.between(anchor, now);
        long secs = d.getSeconds();
        return new long[]{months / 12, months % 12, secs / 86400, (secs % 86400) / 3600, (secs % 3600) / 60, secs % 60};
    }

    static String plural(long n, String word) {
        return n + " " + word + (n == 1 ? "" : "s");
    }

    static String num(long n) { return String.format(Locale.getDefault(), "%,d", n); }

    static String sinceText(LocalDateTime start) {
        DateTimeFormatter d = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
        DateTimeFormatter t = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
        return "together since " + start.format(d) + ", " + start.format(t).toLowerCase(Locale.ENGLISH);
    }

    static String ordinal(long n) {
        long v = n % 100;
        if (v >= 11 && v <= 13) return n + "th";
        switch ((int) (n % 10)) {
            case 1: return n + "st";
            case 2: return n + "nd";
            case 3: return n + "rd";
            default: return n + "th";
        }
    }

    private static String when(long n) {
        if (n <= 0) return "today";
        if (n == 1) return "tomorrow";
        return "in " + n + " days";
    }

    /** One gentle line about what's coming next: a month-iversary, anniversary or day milestone. */
    static String nextLine(LocalDateTime start, LocalDateTime now) {
        long days = days(start, now);
        long months = ChronoUnit.MONTHS.between(start, now);
        // celebrating today?
        if (months > 0 && start.plusMonths(months).toLocalDate().equals(now.toLocalDate())) {
            return months % 12 == 0
                    ? "♥ happy " + ordinal(months / 12) + " anniversary ♥"
                    : "♥ " + plural(months, "month") + " today ♥";
        }
        for (int m : MARKS) {
            if (m == days && start.plusDays(m).toLocalDate().equals(now.toLocalDate())) return "♥ day " + num(m) + " today ♥";
        }
        long nextMonth = months + 1;
        long toMonth = ChronoUnit.DAYS.between(now.toLocalDate(), start.plusMonths(nextMonth).toLocalDate());
        long nextMark = -1;
        for (int m : MARKS) if (m > days) { nextMark = m; break; }
        long toMark = nextMark < 0 ? Long.MAX_VALUE
                : ChronoUnit.DAYS.between(now.toLocalDate(), start.plusDays(nextMark).toLocalDate());
        if (toMark < toMonth) return "day " + num(nextMark) + " " + when(toMark);
        String label = nextMonth % 12 == 0 ? ordinal(nextMonth / 12) + " anniversary" : plural(nextMonth, "month");
        return label + " " + when(toMonth);
    }

    /** {full years, days since the last anniversary moment}. */
    static long[] yearsDays(LocalDateTime start, LocalDateTime now) {
        long y = ChronoUnit.YEARS.between(start, now);
        long d = Duration.between(start.plusYears(y), now).toDays();
        return new long[]{y, d};
    }

    /**
     * A clock time zone whose "time of day" equals hours:minutes:seconds since the start moment.
     * Lets the home-screen widget tick every second with a plain TextClock.
     */
    static String elapsedZone(LocalDateTime start) {
        int localOff = ZonedDateTime.now().getOffset().getTotalSeconds();
        int startTod = start.toLocalTime().toSecondOfDay();
        int off = Math.floorMod(localOff - startTod, 86400);
        if (off > 12 * 3600) off -= 86400;
        char sign = off < 0 ? '-' : '+';
        off = Math.abs(off);
        return String.format(Locale.US, "GMT%c%02d:%02d", sign, off / 3600, (off % 3600) / 60);
    }
}
