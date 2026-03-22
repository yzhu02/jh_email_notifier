package com.jh.emn;

import com.github.jknack.handlebars.Template;
import com.jh.commons.gpi.ArrayKeyedList;
import com.jh.commons.gpi.KeyedList;
import com.jh.commons.misc.Holder;
import com.jh.commons.sql.OrderBy;
import com.jh.commons.utils.StringUtils;
import com.jh.conf.AppConf;
import com.jh.conf.EmailConf;
import com.jh.db.NotificationDAO;
import com.jh.db.ShipOrderPaymentDAO;
import com.jh.email.MailArticle;
import com.jh.email.MailSession;
import com.jh.model.Customer;
import com.jh.model.GroupedShipOrderPayments;
import com.jh.model.Notification;
import com.jh.model.SalesRepre;
import com.jh.model.ShipOrderPayment;
import com.jh.model.Notification.Status;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;

public class PaymentReminderNotifier extends AbstractNotifier<ShipOrderPayment> {
   private static Logger logger = Logger.getLogger(PaymentReminderNotifier.class.getName());
   public static final String PAYMENT_REMINDER_1_TEMPL_FILE_NAME = "payment_reminder_1.hbs";
   public static final String PAYMENT_REMINDER_N_TEMPL_FILE_NAME = "payment_reminder_n.hbs";
   static final String PAYMENT_REMINDER_NAME_1 = "PAYMENT_REMINDER_1";
   private ShipOrderPaymentDAO shipOrderPaymentDAO;
   private Template paymentReminder1Templ;
   private Template paymentReminderNTempl;

   public void initialize(AppConf appConf, EmailConf emailConf, MailSession mailSession, Connection connection, NotificationDAO notificationDAO) throws IOException {
      super.initialize(appConf, emailConf, mailSession, connection, notificationDAO);
      this.shipOrderPaymentDAO = new ShipOrderPaymentDAO(this.connection);
      this.paymentReminder1Templ = this.loadTemplate("payment_reminder_1.hbs");
      this.paymentReminderNTempl = this.loadTemplate("payment_reminder_n.hbs");
   }

   public ProcessResult process() {
      ProcessResult result = new ProcessResult();
      List<Integer> reminderOverdueDays = this.appConf.getPaymentReminderOverdueDays();
      if (CollectionUtils.isEmpty(reminderOverdueDays)) {
         return result;
      } else {
         List<ShipOrderPayment> allUncompletedShipOrderPayments = this.loadUncompletedShipOrderPayments(result);
         if (CollectionUtils.isEmpty(allUncompletedShipOrderPayments)) {
            return result;
         } else {
            Map<Integer, KeyedList<GroupedShipOrderPayments>> groupedByReminderNumMap = new HashMap<>();
            Iterator<ShipOrderPayment> var5 = allUncompletedShipOrderPayments.iterator();

            while(var5.hasNext()) {
               ShipOrderPayment sop = (ShipOrderPayment)var5.next();
               Integer actualOverdueDays = sop.getOverdueDays();
               if (actualOverdueDays >= (Integer)reminderOverdueDays.get(0)) {
                  this.addToMatchedGroup(reminderOverdueDays, actualOverdueDays, groupedByReminderNumMap, sop);
               }
            }

            if (MapUtils.isEmpty(groupedByReminderNumMap)) {
               return result;
            } else {
               List<Notification> historyReminderNotications = this.loadHistoryPaymentReminderNotifications();
               this.filter(groupedByReminderNumMap, historyReminderNotications);
               if (this.isUncompletedShipOrderPaymentsEmpty(groupedByReminderNumMap)) {
                  return result;
               } else {
                  Holder<Boolean> hasSuccess = new Holder<>(false);
                  Holder<Boolean> hasFail = new Holder<>(false);
                  this.process(groupedByReminderNumMap, hasSuccess, hasFail, result);
                  if ((Boolean)hasSuccess.get() && !(Boolean)hasFail.get()) {
                     result.setResultStatus(ResultStatus.COMPLETED);
                  } else if ((Boolean)hasSuccess.get() && (Boolean)hasFail.get()) {
                     result.setResultStatus(ResultStatus.PARTIAL);
                  } else if (!(Boolean)hasSuccess.get() && (Boolean)hasFail.get()) {
                     result.setResultStatus(ResultStatus.FAILED);
                  }

                  return result;
               }
            }
         }
      }
   }

   private void addToMatchedGroup(List<Integer> reminderOverdueDays, Integer actualOverdueDays, Map<Integer, KeyedList<GroupedShipOrderPayments>> groupedByReminderNumMap, ShipOrderPayment sop) {
      for(int i = reminderOverdueDays.size() - 1; i >= 0; --i) {
         Integer idNum = i + 1;
         KeyedList<GroupedShipOrderPayments> groupedShipOrderPayments = groupedByReminderNumMap.get(idNum);
         if (groupedShipOrderPayments == null) {
            groupedShipOrderPayments = new ArrayKeyedList<>();
            groupedByReminderNumMap.put(idNum, groupedShipOrderPayments);
         }

         GroupedShipOrderPayments grouped = null;
         if (actualOverdueDays >= (Integer)reminderOverdueDays.get(i)) {
            grouped = this.findOrAddAsGrouped(groupedShipOrderPayments, sop.getCustomer(), sop.getSalesRepre());
         }

         if (grouped != null) {
            grouped.addShiOrderPayment(sop);
            return;
         }
      }

   }

   private GroupedShipOrderPayments findOrAddAsGrouped(KeyedList<GroupedShipOrderPayments> overdues, Customer customer, SalesRepre salesRepre) {
      GroupedShipOrderPayments grouped = new GroupedShipOrderPayments(customer, salesRepre);
      if (overdues.contains(grouped)) {
         grouped = (GroupedShipOrderPayments)overdues.get(grouped);
      } else {
         overdues.add(grouped);
      }

      return grouped;
   }

   private void filter(Map<Integer, KeyedList<GroupedShipOrderPayments>> groupedByReminderIdMap, List<Notification> historyReminderNotications) {
      if (!MapUtils.isEmpty(groupedByReminderIdMap)) {
         if (!CollectionUtils.isEmpty(historyReminderNotications)) {
            Map<String, Integer> historyMaxByOrderCodeMap = new HashMap<>();
            Iterator<Notification> var4 = historyReminderNotications.iterator();

            while(var4.hasNext()) {
               Notification noti = (Notification)var4.next();
               String reminderName = noti.getName();
               Integer idNum = Integer.valueOf(reminderName.substring("PAYMENT_REMINDER_".length(), reminderName.length()));
               String orderCode = noti.getAltRefId();
               Integer prevMaxIdNum = (Integer)historyMaxByOrderCodeMap.get(orderCode);
               if (prevMaxIdNum == null) {
                  historyMaxByOrderCodeMap.put(orderCode, idNum);
               } else if (idNum > prevMaxIdNum) {
                  historyMaxByOrderCodeMap.put(orderCode, idNum);
               }
            }

            for (Map.Entry<Integer, KeyedList<GroupedShipOrderPayments>> entry : groupedByReminderIdMap.entrySet()) {
               this.filter(entry.getKey(), entry.getValue(), historyMaxByOrderCodeMap);
            }

         }
      }
   }

   private void filter(Integer reminderIdNum, KeyedList<GroupedShipOrderPayments> groupedShipOrderPayments, Map<String, Integer> historyMaxByOrderCodeMap) {
      if (!CollectionUtils.isEmpty(groupedShipOrderPayments)) {
         if (!MapUtils.isEmpty(historyMaxByOrderCodeMap)) {
            Iterator var4 = historyMaxByOrderCodeMap.entrySet().iterator();

            label48:
            while(true) {
               Entry entry;
               Integer maxIdNum;
               do {
                  if (!var4.hasNext()) {
                     return;
                  }

                  entry = (Entry)var4.next();
                  maxIdNum = (Integer)entry.getValue();
               } while(maxIdNum < reminderIdNum);

               String orderCodeToFilterOut = (String)entry.getKey();
               Iterator var8 = groupedShipOrderPayments.iterator();

               while(true) {
                  GroupedShipOrderPayments grouped;
                  do {
                     if (!var8.hasNext()) {
                        continue label48;
                     }

                     grouped = (GroupedShipOrderPayments)var8.next();
                  } while(!CollectionUtils.isNotEmpty(grouped.getShipOrderPayments()));

                  ListIterator listIter = grouped.getShipOrderPayments().listIterator();

                  while(listIter.hasNext()) {
                     ShipOrderPayment sop = (ShipOrderPayment)listIter.next();
                     if (StringUtils.equals(sop.getOrderCode(), orderCodeToFilterOut)) {
                        listIter.remove();
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isUncompletedShipOrderPaymentsEmpty(Map<Integer, KeyedList<GroupedShipOrderPayments>> groupedByReminderNumMap) {
      if (MapUtils.isEmpty(groupedByReminderNumMap)) {
         return true;
      } else {       
         for (Map.Entry<Integer, KeyedList<GroupedShipOrderPayments>> entry : groupedByReminderNumMap.entrySet()) {
            for (GroupedShipOrderPayments grouped : entry.getValue()) {
            	if (CollectionUtils.isNotEmpty(grouped.getShipOrderPayments())) {
            		return false;
            	}
            }
         }

         return true;
      }
   }

   private void process(Map<Integer, KeyedList<GroupedShipOrderPayments>> groupedByReminderNumMap, Holder<Boolean> hasSuccess, Holder<Boolean> hasFail, ProcessResult result) {
      if (!MapUtils.isEmpty(groupedByReminderNumMap)) {
         Iterator var5 = groupedByReminderNumMap.entrySet().iterator();

         for (Map.Entry<Integer, KeyedList<GroupedShipOrderPayments>> entry : groupedByReminderNumMap.entrySet()) {
            KeyedList<GroupedShipOrderPayments> groupedShipOrderPayments = entry.getValue();
            if (!CollectionUtils.isEmpty(groupedShipOrderPayments)) {
               String paymentReminderName = "PAYMENT_REMINDER_" + entry.getKey();
               Template paymentReminderTempl = StringUtils.equals(paymentReminderName, "PAYMENT_REMINDER_1") ? this.paymentReminder1Templ : this.paymentReminderNTempl;
               this.process(groupedShipOrderPayments, paymentReminderTempl, paymentReminderName, hasSuccess, hasFail, result);
            }
         }

      }
   }

   private void process(KeyedList<GroupedShipOrderPayments> overdues, Template paymentReminderTempl, String reminderNoticationName, Holder<Boolean> hasSuccess, Holder<Boolean> hasFail, ProcessResult result) {
      if (!CollectionUtils.isEmpty(overdues)) {
         Iterator<GroupedShipOrderPayments> var7 = overdues.iterator();

         while(var7.hasNext()) {
            GroupedShipOrderPayments grouped = (GroupedShipOrderPayments)var7.next();
            if (!CollectionUtils.isEmpty(grouped.getShipOrderPayments())) {
               if (this.sendEmail(grouped, paymentReminderTempl, reminderNoticationName, result)) {
                  this.savePostNotified(grouped.getShipOrderPayments(), reminderNoticationName);
                  hasSuccess.set(true);
               } else {
                  hasFail.set(true);
               }
            }
         }

      }
   }

   private boolean sendEmail(GroupedShipOrderPayments overdue, Template paymentReminderTempl, String reminderNotificationName, ProcessResult result) {
      String custEmail = overdue.getCustomer().getEmail();
      if (StringUtils.isEmpty(custEmail)) {
         logger.log(Level.WARNING, "The email of " + reminderNotificationName + " is not sent due to no customer email associted. ");
         return false;
      } else {
         MailArticle mailArticle = this.fillAsMailArticle(overdue, paymentReminderTempl, reminderNotificationName);
         if (mailArticle == null) {
            logger.log(Level.WARNING, "The email of " + reminderNotificationName + " is not sent due to empty mail body. ");
            return false;
         } else {
            return this.sendEmail(custEmail, mailArticle, overdue.getSalesRepre().getEmail(), reminderNotificationName, result);
         }
      }
   }

   private MailArticle fillAsMailArticle(GroupedShipOrderPayments overdue, Template paymentReminderTempl, String reminderName) {
      try {
         String subject = StringUtils.equals(reminderName, "PAYMENT_REMINDER_1") ? "Payment Questions?" : "Payment Reminder";
         String body = paymentReminderTempl.apply(this.makeTemplContext(overdue));
         return new MailArticle(subject, body);
      } catch (IOException var6) {
         logger.log(Level.SEVERE, "Failed to apply template for " + reminderName, var6);
         return null;
      }
   }

   private List<ShipOrderPayment> loadUncompletedShipOrderPayments(ProcessResult result) {
      List<ShipOrderPayment> uncompletedShipOrderPayments = null;

      try {
         uncompletedShipOrderPayments = this.shipOrderPaymentDAO.loadUncompletedShipOrderPayments(this.appConf.getPaymentReminderStartDate(), this.appConf.getPaymentReminderMinThreshold());
      } catch (SQLException | IOException var4) {
         logger.log(Level.SEVERE, "Failed to load uncompletedShipOrderPayments", var4);
         result.setDatabaseErrored(true);
         return null;
      }

      logger.info("uncompletedShipOrderPayments is loaded: " + uncompletedShipOrderPayments);
      return uncompletedShipOrderPayments;
   }

   private List<Notification> loadHistoryPaymentReminderNotifications() {
      try {
         return this.notificationDAO.loadNameLike("PAYMENT_REMINDER_%", Status.SENT, OrderBy.DESC);
      } catch (SQLException var2) {
         logger.log(Level.SEVERE, "Failed to load the sent PAYMENT_REMINDER_ notifications.", var2);
         return null;
      }
   }

   private void savePostNotified(List<ShipOrderPayment> shipOrderPayments, String reminderNotificationName) {
      if (!CollectionUtils.isEmpty(shipOrderPayments)) {
         Iterator<ShipOrderPayment> var3 = shipOrderPayments.iterator();

         while(var3.hasNext()) {
            ShipOrderPayment sop = (ShipOrderPayment)var3.next();

            try {
               this.notificationDAO.save(reminderNotificationName, (String)sop.getId(), sop.getOrderCode(), Status.SENT);
            } catch (SQLException var6) {
               logger.log(Level.SEVERE, "Failed to save notification record of " + reminderNotificationName + " for id=" + (String)sop.getId() + " and orderCode=" + sop.getOrderCode(), var6);
            }
         }

      }
   }
}
