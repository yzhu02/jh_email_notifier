package com.jh.emn;

import com.jh.commons.utils.GpiUtils;
import com.jh.conf.AppConf;
import com.jh.conf.DbConf;
import com.jh.conf.EmailConf;
import com.jh.db.DbConn;
import com.jh.db.NotificationDAO;
import com.jh.email.MailSession;
import com.jh.model.Notification;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;

public class EmailNotifiers {
   private static Logger logger = Logger.getLogger(EmailNotifiers.class.getName());
   private AppConf appConf;
   private DbConf dbConf;
   private EmailConf emailConf;
   private Connection connection;
   private MailSession mailSession;
   private SaleOrderNotifier saleOrderNotifier;
   private ShipmentReadyNotifier shipmentReadyNotifier;
   private ShipmentOnWayNotifier shipmentOnWayNotifier;
   private PaymentReminderNotifier paymentReminderNotifier;
   private NotificationDAO notificationDAO;

   public void initialize() throws IOException, ClassNotFoundException, SQLException {
      this.reInitializeDB();
      this.reInitializeMailSession();
      this.notificationDAO = new NotificationDAO(this.connection);
      this.saleOrderNotifier = new SaleOrderNotifier();
      this.saleOrderNotifier.initialize(this.appConf, this.emailConf, this.mailSession, this.connection, this.notificationDAO);
      this.shipmentReadyNotifier = new ShipmentReadyNotifier();
      this.shipmentReadyNotifier.initialize(this.appConf, this.emailConf, this.mailSession, this.connection, this.notificationDAO);
      this.shipmentOnWayNotifier = new ShipmentOnWayNotifier();
      this.shipmentOnWayNotifier.initialize(this.appConf, this.emailConf, this.mailSession, this.connection, this.notificationDAO);
      this.paymentReminderNotifier = new PaymentReminderNotifier();
      this.paymentReminderNotifier.initialize(this.appConf, this.emailConf, this.mailSession, this.connection, this.notificationDAO);
   }

   public void reInitializeDB() throws IOException, ClassNotFoundException, SQLException {
      logger.info("DB Initializing ...");
      this.dbConf = DbConf.load();
      this.dbConf.checkRequired();
      this.connection = DbConn.getConnection(this.dbConf.getHost(), this.dbConf.getPort(), this.dbConf.getServiceName(), this.dbConf.getDatabaseName(), this.dbConf.getUser(), this.dbConf.getPassword());
      GpiUtils.setIfNotNull(this.saleOrderNotifier, (nf) -> {
         nf.setConnection(this.connection);
      });
      GpiUtils.setIfNotNull(this.shipmentReadyNotifier, (nf) -> {
         nf.setConnection(this.connection);
      });
      GpiUtils.setIfNotNull(this.shipmentOnWayNotifier, (nf) -> {
         nf.setConnection(this.connection);
      });
      GpiUtils.setIfNotNull(this.paymentReminderNotifier, (nf) -> {
         nf.setConnection(this.connection);
      });
      logger.info("DB Initialized.");
   }

   public void reInitializeMailSession() throws IOException {
      logger.info("Mail session Initializing ...");
      this.emailConf = EmailConf.load();
      this.emailConf.checkRequired();
      this.mailSession = new MailSession(this.emailConf.getHost(), this.emailConf.getPort(), this.emailConf.getProtocol(), this.emailConf.getUser(), this.emailConf.getPassword(), this.emailConf.isDebug());
      GpiUtils.setIfNotNull(this.saleOrderNotifier, (nf) -> {
         nf.setEmailConf(this.emailConf);
      });
      GpiUtils.setIfNotNull(this.shipmentReadyNotifier, (nf) -> {
         nf.setEmailConf(this.emailConf);
      });
      GpiUtils.setIfNotNull(this.shipmentOnWayNotifier, (nf) -> {
         nf.setEmailConf(this.emailConf);
      });
      GpiUtils.setIfNotNull(this.paymentReminderNotifier, (nf) -> {
         nf.setEmailConf(this.emailConf);
      });
      GpiUtils.setIfNotNull(this.saleOrderNotifier, (nf) -> {
         nf.setMailSession(this.mailSession);
      });
      GpiUtils.setIfNotNull(this.shipmentReadyNotifier, (nf) -> {
         nf.setMailSession(this.mailSession);
      });
      GpiUtils.setIfNotNull(this.shipmentOnWayNotifier, (nf) -> {
         nf.setMailSession(this.mailSession);
      });
      GpiUtils.setIfNotNull(this.paymentReminderNotifier, (nf) -> {
         nf.setMailSession(this.mailSession);
      });
      logger.info("Mail session Initialized.");
   }

   public void setAppConf(AppConf appConf) {
      this.appConf = appConf;
      GpiUtils.setIfNotNull(this.saleOrderNotifier, (nf) -> {
         nf.setAppConf(appConf);
      });
      GpiUtils.setIfNotNull(this.shipmentReadyNotifier, (nf) -> {
         nf.setAppConf(appConf);
      });
      GpiUtils.setIfNotNull(this.shipmentOnWayNotifier, (nf) -> {
         nf.setAppConf(appConf);
      });
      GpiUtils.setIfNotNull(this.paymentReminderNotifier, (nf) -> {
         nf.setAppConf(appConf);
      });
   }

   Connection getConnection() {
      return this.connection;
   }

   MailSession getMailSession() {
      return this.mailSession;
   }

   public ProcessResult process() {
      List<ProcessResult> processResults = new ArrayList<>();
      this.processPerQueued(processResults);
      this.processQueueFree(processResults);
      return this.rollup(processResults);
   }

   private void processPerQueued(List<ProcessResult> processResults) {
      List<Notification> pendingNotifications = null;

      try {
         pendingNotifications = this.notificationDAO.loadPendings();
      } catch (SQLException var5) {
         logger.log(Level.SEVERE, "Failed to load pending notifications", var5);
         ProcessResult prResult = new ProcessResult();
         prResult.setDatabaseErrored(true);
         processResults.add(prResult);
         return;
      }

      if (!CollectionUtils.isEmpty(pendingNotifications)) {
         List<Notification> shipOnWayPendingNotifications;
         if (this.isNotifierEnabled((conf) -> {
            return conf.isSaleOrderNotifierEnabled();
         })) {
            shipOnWayPendingNotifications = pendingNotifications.stream().filter((tn) -> {
               return "SALE_ORDER".equals(tn.getName());
            }).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(shipOnWayPendingNotifications)) {
               processResults.add(this.saleOrderNotifier.process(shipOnWayPendingNotifications));
            }
         }

         if (this.isNotifierEnabled((conf) -> {
            return conf.isShipmentReadyNotifierEnabled();
         })) {
            shipOnWayPendingNotifications = pendingNotifications.stream().filter((tn) -> {
               return "SHIPMENT_READY".equals(tn.getName());
            }).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(shipOnWayPendingNotifications)) {
               processResults.add(this.shipmentReadyNotifier.process(shipOnWayPendingNotifications));
            }
         }

         if (this.isNotifierEnabled((conf) -> {
            return conf.isShipmentOnWayNotifierEnabled();
         })) {
            shipOnWayPendingNotifications = pendingNotifications.stream().filter((tn) -> {
               return "SHIPMENT_ON_WAY".equals(tn.getName());
            }).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(shipOnWayPendingNotifications)) {
               processResults.add(this.shipmentOnWayNotifier.process(shipOnWayPendingNotifications));
            }
         }

      }
   }

   private void processQueueFree(List<ProcessResult> processResults) {
      if (this.isNotifierEnabled((conf) -> {
         return conf.isPaymentReminderNotifierEnabled();
      })) {
         ProcessResult prResult = this.paymentReminderNotifier.process();
         if (prResult != null) {
            processResults.add(prResult);
         }
      }

   }

   private boolean isNotifierEnabled(Function<AppConf, Boolean> confNotifier) {
      return this.appConf == null || (Boolean)confNotifier.apply(this.appConf);
   }

   private ProcessResult rollup(List<ProcessResult> processResults) {
      if (processResults == null) {
         return null;
      } else {
         ProcessResult rolledResult = new ProcessResult();
         Iterator<ProcessResult> var3 = processResults.iterator();

         while(var3.hasNext()) {
            ProcessResult pr = (ProcessResult)var3.next();
            rolledResult.setResultStatus(this.rolledStatus(rolledResult.getResultStatus(), pr.getResultStatus()));
            rolledResult.setDatabaseErrored(rolledResult.isDatabaseErrored() || pr.isDatabaseErrored());
            rolledResult.setMailErrored(rolledResult.isMailErrored() || pr.isMailErrored());
         }

         return rolledResult;
      }
   }

   private ResultStatus rolledStatus(ResultStatus status0, ResultStatus status1) {
      if (status0 == null) {
         return status1;
      } else if (status1 == null) {
         return status0;
      } else {
         return status0.ordinal() < status1.ordinal() ? status1 : status0;
      }
   }
}
