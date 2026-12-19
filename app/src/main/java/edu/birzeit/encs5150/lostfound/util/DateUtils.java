package edu.birzeit.encs5150.lostfound.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Dates are stored as text: "yyyy-MM-dd HH:mm:ss" (sorts correctly in SQL). */
public class DateUtils {

    public static final String DB_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String DAY_FORMAT = "yyyy-MM-dd";

    private DateUtils() {
    }

    public static String now() {
        return new SimpleDateFormat(DB_FORMAT, Locale.US).format(new Date());
    }

    public static String today() {
        return new SimpleDateFormat(DAY_FORMAT, Locale.US).format(new Date());
    }

    public static String daysAgo(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -days);
        return new SimpleDateFormat(DAY_FORMAT, Locale.US).format(c.getTime());
    }

    public static String dateOf(int year, int month, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
    }

    /** "2026-12-15" -> "15 Dec 2026" */
    public static String prettyDay(String day) {
        if (day == null || day.length() < 10) {
            return day == null ? "" : day;
        }
        try {
            Date d = new SimpleDateFormat(DAY_FORMAT, Locale.US).parse(day.substring(0, 10));
            return new SimpleDateFormat("dd MMM yyyy", Locale.US).format(d);
        } catch (ParseException e) {
            return day;
        }
    }

    /** "2026-12-15 14:05:00" -> "15 Dec 2026, 14:05" */
    public static String prettyDateTime(String dateTime) {
        if (dateTime == null || dateTime.length() < 16) {
            return prettyDay(dateTime);
        }
        return prettyDay(dateTime.substring(0, 10)) + ", " + dateTime.substring(11, 16);
    }

    /** Days between two yyyy-MM-dd dates (b - a), or Integer.MAX_VALUE if one is not valid. */
    public static int daysBetween(String a, String b) {
        try {
            SimpleDateFormat f = new SimpleDateFormat(DAY_FORMAT, Locale.US);
            long ms = f.parse(b.substring(0, 10)).getTime() - f.parse(a.substring(0, 10)).getTime();
            return (int) Math.round(ms / 86400000.0);
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }

    /** Returns {year, month (0-11), day} of a yyyy-MM-dd text, or today. */
    public static int[] split(String day) {
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(new SimpleDateFormat(DAY_FORMAT, Locale.US).parse(day));
        } catch (Exception ignored) {
            // keep today
        }
        return new int[]{c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)};
    }
}
