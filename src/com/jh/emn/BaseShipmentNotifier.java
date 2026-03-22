package com.jh.emn;

import com.github.jknack.handlebars.Template;
import com.jh.commons.utils.StringUtils;
import com.jh.conf.AppConf;
import com.jh.conf.EmailConf;
import com.jh.db.NotificationDAO;
import com.jh.db.ShipOrderDAO;
import com.jh.email.MailArticle;
import com.jh.email.MailSession;
import com.jh.model.ShipOrder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BaseShipmentNotifier extends AbstractPerQueuedNotifier<ShipOrder> {
   private static Logger logger = Logger.getLogger(BaseShipmentNotifier.class.getName());
   protected ShipOrderDAO shipOrderDAO;
   protected Template shipmentTempl;
   protected String templFileName;
   protected String notificationName;
   protected String subject;

   public void initialize(AppConf appConf, EmailConf emailConf, MailSession mailSession, Connection connection, NotificationDAO notificationDAO) throws FileNotFoundException, IOException {
      super.initialize(appConf, emailConf, mailSession, connection, notificationDAO);
      this.shipOrderDAO = new ShipOrderDAO(this.connection);
      this.shipmentTempl = this.loadTemplate(this.templFileName);
   }

   protected String getNotificationName() {
      return this.notificationName;
   }

   protected ShipOrder loadTemplModel(String orderId, String orderCode, ProcessResult result) {
      ShipOrder shipOrder = null;

      try {
         shipOrder = this.shipOrderDAO.loadById(orderId, orderCode);
      } catch (SQLException | IOException var6) {
         logger.log(Level.SEVERE, "Failed to load ShipOrder for pending notification.", var6);
         result.setDatabaseErrored(true);
         return null;
      }

      logger.info("ShipOrder loaded: " + shipOrder);
      return shipOrder;
   }

   protected boolean sendEmail(ShipOrder so, ProcessResult result) {
      String soLogKey = this.getNotificationName() + " " + (String)so.getId();
      String custEmail = so.getCustomer().getEmail();
      if (StringUtils.isEmpty(custEmail)) {
         logger.log(Level.WARNING, "The email of " + soLogKey + " is not sent due to no customer email associted. ");
         return false;
      } else {
         MailArticle mailArticle = this.fillAsMailArticle(so);
         if (mailArticle == null) {
            logger.log(Level.WARNING, "The email of " + soLogKey + " is not sent due to empty mail body. ");
            return false;
         } else {
            return this.sendEmail(custEmail, mailArticle, so.getSalesRepre().getEmail(), soLogKey, result);
         }
      }
   }

   private MailArticle fillAsMailArticle(ShipOrder so) {
      try {
         String body = this.shipmentTempl.apply(this.makeTemplContext(so));
         return new MailArticle(this.subject, body);
      } catch (IOException var3) {
         logger.log(Level.SEVERE, "Failed to apply template for ShipOrder " + (String)so.getId(), var3);
         return null;
      }
   }
}
