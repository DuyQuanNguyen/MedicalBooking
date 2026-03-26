package com.example.medicalbooking.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateTimeUtils {

    public static Calendar parseDateTime(String dateTimeStr, String format) {
        try {
            // Define input format
            SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());

            // Parse to Date
            Date date = sdf.parse(dateTimeStr);

            // Extract using Calendar
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            return calendar;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String toString(Calendar calendar, String format) {
        SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());
        return sdf.format(calendar.getTime());
    }
}
