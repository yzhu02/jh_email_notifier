package com.jh.emn;

import com.jh.commons.utils.IOUtils;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;
import java.util.logging.Logger;
import org.apache.commons.lang3.StringUtils;

public class Monopolizer implements Runnable {
   private static Logger logger = Logger.getLogger(Monopolizer.class.getName());
   public static int TIMESTAMP_UPD_FREQUENCE_MINS = 2;
   private static long tsUpdFreqMills;
   static char kvSeparator;
   private String timestampDir = null;
   private String timestampFilePath = null;

   public Monopolizer() {
      this.init();
   }

   public void init() {
      String userHome = System.getProperty("user.home");
      this.timestampDir = userHome + File.separator + ".jh";
      this.timestampFilePath = this.timestampDir + File.separator + ".timestamp";
      File tsDir = new File(this.timestampDir);
      if (!tsDir.exists()) {
         tsDir.mkdirs();
      }

   }

   public void start() {
      this.writeTimestamp();
      Thread t = new Thread(this);
      t.start();
   }

   public void checkMonoLock() {
      if (this.isMonoLocked()) {
         throw new RuntimeException("Another EMN process is running already or resource not released yet. Please wait up to " + TIMESTAMP_UPD_FREQUENCE_MINS + " minutes and try again. ");
      }
   }

   public boolean isMonoLocked() {
      File tsFile = new File(this.timestampFilePath);
      if (!tsFile.exists()) {
         return false;
      } else {
         String timestampStr = null;

         try {
            timestampStr = IOUtils.readAsString(tsFile);
         } catch (IOException var7) {
            var7.printStackTrace();
            return false;
         }

         if (StringUtils.isEmpty(timestampStr)) {
            return false;
         } else {
            long tsMills = Long.valueOf(timestampStr);
            long now = System.currentTimeMillis();
            return now - tsMills <= tsUpdFreqMills + 100L;
         }
      }
   }

   public void run() {
      while(true) {
         Thread.yield();
         logger.info(this.getClass().getSimpleName() + " is running...");

         try {
            Thread.sleep(tsUpdFreqMills);
         } catch (InterruptedException var2) {
            var2.printStackTrace();
         }

         this.writeTimestamp();
      }
   }

   private void writeTimestamp() {
      try {
         FileWriter w = new FileWriter(this.timestampFilePath);
         Throwable var2 = null;

         try {
            w.write(Long.toString((new Date()).getTime()));
         } catch (Throwable var12) {
            var2 = var12;
            throw var12;
         } finally {
            if (w != null) {
               if (var2 != null) {
                  try {
                     w.close();
                  } catch (Throwable var11) {
                     var2.addSuppressed(var11);
                  }
               } else {
                  w.close();
               }
            }

         }
      } catch (IOException var14) {
         var14.printStackTrace();
      }

   }

   static {
      tsUpdFreqMills = (long)(TIMESTAMP_UPD_FREQUENCE_MINS * 60 * 1000);
      kvSeparator = ':';
   }
}
