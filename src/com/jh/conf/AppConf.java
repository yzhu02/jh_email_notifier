package com.jh.conf;

import com.jh.commons.utils.GpiUtils;
import com.jh.commons.utils.StringUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import org.apache.commons.lang3.BooleanUtils;

public class AppConf {
   public static final DateFormat DATE_FORMATTER = new SimpleDateFormat("yyyy-MM-dd");
   public static final String APP_CONF_FILE_NAME = "app.properties";
   public static final String PROP_APP_LOGO_URL = "app.logo.url";
   public static final String PROP_APP_POLLING_INTERVAL = "app.polling.interval";
   public static final String PROP_APP_SALE_ORDER_NOTIFIER_ENABLED = "app.sale_order.notifier.enabled";
   public static final String PROP_APP_SHIPMENT_READY_NOTIFIER_ENABLED = "app.shipment_ready.notifier.enabled";
   public static final String PROP_APP_SHIPMENT_ON_WAY_NOTIFIER_ENABLED = "app.shipment_on_way.notifier.enabled";
   public static final String PROP_APP_PAYMENT_REMINDER_NOTIFIER_ENABLED = "app.payment.reminder.notifier.enabled";
   public static final String PROP_APP_PAYMENT_REMINDER_MIN_THRESHOLD = "app.payment.reminder.min_threshold";
   public static final String PROP_APP_PAYMENT_REMINDER_START_DATE = "app.payment.reminder.start_date";
   public static final String PROP_APP_PAYMENT_REMINDER_OVERDUE_DAYS = "app.payment.reminder.overdue_days";
   protected String logoUrl = "http://res.cloudinary.com/dmso7vamn/image/upload/v1476044675/exmek_logo_156_35_i4gleg.png";
   protected int pollingInterval = 3;
   protected boolean saleOrderNotifierEnabled = true;
   protected boolean shipmentReadyNotifierEnabled = true;
   protected boolean shipmentOnWayNotifierEnabled = true;
   protected boolean paymentReminderNotifierEnabled = true;
   protected Double paymentReminderMinThreshold = 100.0D;
   protected Date paymentReminderStartDate = null;
   protected List<Integer> paymentReminderOverdueDays = new ArrayList<>();

   protected AppConf() {
   }

   public static AppConf load() throws IOException {
      AppConf appConf = new AppConf();
      String appConfFilePath = JhDirUtils.getConfDir() + File.separator + "app.properties";
      File appConfFile = new File(appConfFilePath);
      if (appConfFile.exists()) {
         appConf.loadFromFile(appConfFile);
      }

      return appConf;
   }

   protected void loadFromFile(File confFile) throws FileNotFoundException, IOException {
      Properties props = new Properties();
      InputStream inStream = new FileInputStream(confFile);
      Throwable var4 = null;

      try {
         props.load(inStream);
      } catch (Throwable var13) {
         var4 = var13;
         throw var13;
      } finally {
         if (inStream != null) {
            if (var4 != null) {
               try {
                  inStream.close();
               } catch (Throwable var12) {
                  var4.addSuppressed(var12);
               }
            } else {
               inStream.close();
            }
         }

      }

      this.setValuesFrom(props);
   }

   protected void setValuesFrom(Properties props) {
      this.logoUrl = props.getProperty("app.logo.url", "http://res.cloudinary.com/dmso7vamn/image/upload/v1476044675/exmek_logo_156_35_i4gleg.png");
      String propValPollingInterval = props.getProperty("app.polling.interval");
      if (StringUtils.isNotEmpty(propValPollingInterval)) {
         this.pollingInterval = (Integer)GpiUtils.callSilently(() -> {
            return Integer.valueOf(propValPollingInterval.trim());
         });
      }

      this.saleOrderNotifierEnabled = this.asBoolean(props.getProperty("app.sale_order.notifier.enabled"));
      this.shipmentReadyNotifierEnabled = this.asBoolean(props.getProperty("app.shipment_ready.notifier.enabled"));
      this.shipmentOnWayNotifierEnabled = this.asBoolean(props.getProperty("app.shipment_on_way.notifier.enabled"));
      this.paymentReminderNotifierEnabled = this.asBoolean(props.getProperty("app.payment.reminder.notifier.enabled"));
      Double prmt = (Double)GpiUtils.callSilently(() -> {
         return Double.valueOf(props.getProperty("app.payment.reminder.min_threshold", "100.0").trim());
      });
      if (prmt != null) {
         this.paymentReminderMinThreshold = prmt;
      }

      Date prsd = (Date)GpiUtils.callSilently(() -> {
         return DATE_FORMATTER.parse(props.getProperty("app.payment.reminder.start_date", "2017-05-01").trim());
      });
      if (prsd != null) {
         this.paymentReminderStartDate = prsd;
      }

      String strDueDays = props.getProperty("app.payment.reminder.overdue_days", "5,10");
      String[] dueDayStrs = strDueDays.split(",|;");
      this.paymentReminderOverdueDays.clear();
      String[] var7 = dueDayStrs;
      int var8 = dueDayStrs.length;

      for(int var9 = 0; var9 < var8; ++var9) {
         String dueDayStr = var7[var9];
         if (StringUtils.isNotEmpty(dueDayStr)) {
            this.paymentReminderOverdueDays.add(Integer.valueOf(dueDayStr));
         }
      }

      Collections.sort(this.paymentReminderOverdueDays);
   }

   private boolean asBoolean(String strBoolean) {
      return StringUtils.isNotEmpty(strBoolean) ? (Boolean)GpiUtils.callSilently(() -> {
         return BooleanUtils.toBoolean(strBoolean.trim());
      }) : true;
   }

   public String getLogoUrl() {
      return this.logoUrl;
   }

   public int getPollingInterval() {
      return this.pollingInterval;
   }

   public boolean isSaleOrderNotifierEnabled() {
      return this.saleOrderNotifierEnabled;
   }

   public boolean isShipmentReadyNotifierEnabled() {
      return this.shipmentReadyNotifierEnabled;
   }

   public boolean isShipmentOnWayNotifierEnabled() {
      return this.shipmentOnWayNotifierEnabled;
   }

   public boolean isPaymentReminderNotifierEnabled() {
      return this.paymentReminderNotifierEnabled;
   }

   public Double getPaymentReminderMinThreshold() {
      return this.paymentReminderMinThreshold;
   }

   public Date getPaymentReminderStartDate() {
      return this.paymentReminderStartDate;
   }

   public List<Integer> getPaymentReminderOverdueDays() {
      return this.paymentReminderOverdueDays;
   }
}
