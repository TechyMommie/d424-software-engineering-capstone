package com.example.d308vacationplanner;

import androidx.annotation.Nullable;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

//Helper class created to format date strings
public final class DateFmt {
        //private static final SimpleDateFormat IN_DB = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
        private static final SimpleDateFormat IN_TOSTR  = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
        private static final SimpleDateFormat OUT = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

    /** UI/display pattern, e.g., 09/27/2025 */
    public static final String PATTERN = "MM/dd/yyyy";



    /** Formats a Date to MM/dd/yyyy; returns empty string for null. */
    public static String format(@Nullable Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(PATTERN, Locale.US).format(date);
    }

    /** Convenience: true if the string is a valid date in PATTERN. */
    public static boolean isValid(@Nullable String text) {
        return parseStrict(text) != null;
    }
        public static String format(String raw){
            if(raw == null || raw.trim().isEmpty()) return "";

//            try { return OUT.format(IN_DB.parse(raw)); }
//            catch (Exception ex){return raw;}

            try { return OUT.format(IN_TOSTR.parse(raw)); }
            catch (Exception ex){return raw;}

//            return raw;
        }

    /** Strict parse; returns null if invalid or empty. */
    @Nullable
    public static Date parseStrict(@Nullable String text) {
        if (text == null) return null;
        String s = text.trim();
        if (s.isEmpty()) return null;

        SimpleDateFormat fmt = new SimpleDateFormat(PATTERN, Locale.US);
        fmt.setLenient(false); // <-- strict (02/31/2025 will fail)
        try {
            return fmt.parse(s);
        } catch (ParseException e) {
            return null;
        }
    }
}

