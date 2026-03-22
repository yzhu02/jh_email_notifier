package com.jh.emn;

import com.jh.commons.utils.GpiUtils;
import com.jh.conf.AppConf;
import java.io.IOException;
import java.sql.SQLException;

public class WorkStarter {
   public static void main(String[] args) throws ClassNotFoundException, IOException, SQLException {
      Monopolizer mono = new Monopolizer();
      mono.checkMonoLock();
      mono.start();
      EmailNotifiers emn = new EmailNotifiers();
      emn.initialize();

      while(true) {
         AppConf appConf = (AppConf)GpiUtils.callSilently(() -> {
            return AppConf.load();
         });
         emn.setAppConf(appConf);
         ProcessResult prResult = emn.process();
         if (prResult.getResultStatus() != ResultStatus.COMPLETED) {
            if (prResult.isDatabaseErrored()) {
               emn.reInitializeDB();
            }

            if (prResult.isMailErrored()) {
               GpiUtils.invokeSilently(() -> {
                  emn.reInitializeMailSession();
               });
            }
         }

         int pollingIntervalMins = appConf.getPollingInterval();
         GpiUtils.invokeSilently(() -> {
            Thread.sleep((long)(pollingIntervalMins * 60 * 1000));
         });
      }
   }
}
