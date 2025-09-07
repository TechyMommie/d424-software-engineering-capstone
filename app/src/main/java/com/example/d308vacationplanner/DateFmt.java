package com.example.d308vacationplanner;

import java.text.SimpleDateFormat;
import java.util.Locale;

//Helper class created to format date strings
public final class DateFmt {
        //private static final SimpleDateFormat IN_DB = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
        private static final SimpleDateFormat IN_TOSTR  = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
        private static final SimpleDateFormat OUT = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

        public static String format(String raw){
            if(raw == null || raw.trim().isEmpty()) return "";

//            try { return OUT.format(IN_DB.parse(raw)); }
//            catch (Exception ex){return raw;}

            try { return OUT.format(IN_TOSTR.parse(raw)); }
            catch (Exception ex){return raw;}

//            return raw;
        }
}
