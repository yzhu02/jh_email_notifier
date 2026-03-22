package com.jh.commons.utils;

import java.util.Date;
import java.util.concurrent.TimeUnit;

public abstract class DateUtils extends org.apache.commons.lang3.time.DateUtils {
   public static double diff(Date date2, Date date0, TimeUnit tu) {
      if (tu != TimeUnit.NANOSECONDS && tu != TimeUnit.MICROSECONDS) {
         long millsInUnit = 1L;
         if (tu == TimeUnit.SECONDS) {
            millsInUnit = 1000L;
         } else if (tu == TimeUnit.MINUTES) {
            millsInUnit = 60000L;
         } else if (tu == TimeUnit.HOURS) {
            millsInUnit = 3600000L;
         } else if (tu == TimeUnit.DAYS) {
            millsInUnit = 86400000L;
         }

         return (double)(date2.getTime() - date0.getTime()) / (double)millsInUnit;
      } else {
         throw new IllegalArgumentException(tu + " is not supported");
      }
   }
}
