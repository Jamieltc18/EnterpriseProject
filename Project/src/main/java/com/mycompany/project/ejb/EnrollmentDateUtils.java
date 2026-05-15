package com.mycompany.project.ejb;

import java.util.Calendar;
import java.util.Date;

/**
 * Calendar-day arithmetic for payment deadlines and timer scheduling.
 */
public final class EnrollmentDateUtils {

    private EnrollmentDateUtils() {
    }

    public static Date startOfDay(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /** trainingStartDate minus {@code days} calendar days, at start of day. */
    public static Date addCalendarDays(Date base, int days) {
        Calendar c = Calendar.getInstance();
        c.setTime(startOfDay(base));
        c.add(Calendar.DAY_OF_MONTH, days);
        return c.getTime();
    }

    /**
     * Days from today (start of day) until the cancellation deadline (training start minus 21 days).
     * Negative if the deadline has passed.
     */
    public static int daysUntilCancellationDeadline(Date trainingStartDate) {
        Date deadline = addCalendarDays(trainingStartDate, -21);
        Date today = startOfDay(new Date());
        long ms = deadline.getTime() - today.getTime();
        return (int) (ms / (24L * 60L * 60L * 1000L));
    }
}
