package com.jh.emn;

import com.github.jknack.handlebars.Template;
import com.jh.commons.utils.StringUtils;
import com.jh.conf.AppConf;
import com.jh.conf.EmailConf;
import com.jh.db.NotificationDAO;
import com.jh.db.SaleOrderDAO;
import com.jh.email.MailArticle;
import com.jh.email.MailSession;
import com.jh.model.NotiTypedSaleOrder;
import com.jh.model.SaleOrder;
import com.jh.model.NotiTypedSaleOrder.NotiType;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.collections4.CollectionUtils;

public class SaleOrderNotifier extends AbstractPerQueuedNotifier<NotiTypedSaleOrder> {
   private static Logger logger = Logger.getLogger(SaleOrderNotifier.class.getName());
   public static final String SALE_ORDER_CONFIRMED_TEMPL_FILE_NAME = "sale_order_confirmed.hbs";
   public static final String SALE_ORDER_REVISED_TEMPL_FILE_NAME = "sale_order_revised.hbs";
   private SaleOrderDAO saleOrderDAO;
   private Template saleOrderConfirmedTempl;
   private Template saleOrderRevisedTempl;

   public void initialize(AppConf appConf, EmailConf emailConf, MailSession mailSession, Connection connection, NotificationDAO notificationDAO) throws IOException {
      super.initialize(appConf, emailConf, mailSession, connection, notificationDAO);
      this.saleOrderDAO = new SaleOrderDAO(this.connection);
      this.saleOrderConfirmedTempl = this.loadTemplate("sale_order_confirmed.hbs");
      this.saleOrderRevisedTempl = this.loadTemplate("sale_order_revised.hbs");
   }

   protected String getNotificationName() {
      return "SALE_ORDER";
   }

   protected NotiTypedSaleOrder loadTemplModel(String orderId, String orderCode, ProcessResult result) {
      List<SaleOrder> saleOrdersByIdLike = null;

      try {
         saleOrdersByIdLike = this.saleOrderDAO.loadByIdLike(orderId, orderCode);
      } catch (SQLException | IOException var8) {
         logger.log(Level.SEVERE, "Failed to load SaleOrder by id like of orderId='" + orderId + "' and orderCode='" + orderCode + "'.", var8);
         result.setDatabaseErrored(true);
         return null;
      }

      if (CollectionUtils.isEmpty(saleOrdersByIdLike)) {
         logger.info("No SaleOrder loaded.");
         return null;
      } else {
         NotiTypedSaleOrder ntSaleOrder = null;
         if (saleOrdersByIdLike.size() == 1) {
            ntSaleOrder = new NotiTypedSaleOrder();
            ntSaleOrder.setSaleOrder((SaleOrder)saleOrdersByIdLike.get(0));
            ntSaleOrder.setNotiType(NotiType.CONFIRMED);
            logger.info("A SaleOrder for " + NotiType.CONFIRMED + " is loaded.");
         } else {
            SaleOrder saleOrder0 = (SaleOrder)saleOrdersByIdLike.get(0);
            SaleOrder latestPrevSaleOrder = (SaleOrder)saleOrdersByIdLike.get(saleOrdersByIdLike.size() - 1);
            if (SaleOrderUtils.isSaleOrderChanged(saleOrder0, latestPrevSaleOrder)) {
               ntSaleOrder = new NotiTypedSaleOrder();
               ntSaleOrder.setSaleOrder(saleOrder0);
               ntSaleOrder.setNotiType(NotiType.REVISED);
               logger.info("A SaleOrder for " + NotiType.REVISED + " is loaded.");
            } else {
               logger.info("A SaleOrder is loaded but no action due to no " + NotiType.REVISED + " change detected.");
            }
         }

         return ntSaleOrder;
      }
   }

   protected boolean sendEmail(NotiTypedSaleOrder ntso, ProcessResult result) {
      SaleOrder so = ntso.getSaleOrder();
      String soLogKey = this.getNotificationName() + " " + ntso.getNotiType() + " for " + (String)so.getId() + " / " + so.getOutOrderCode();
      String custEmail = so.getCustomer().getEmail();
      if (StringUtils.isEmpty(custEmail)) {
         logger.log(Level.WARNING, "The email of " + soLogKey + " is not sent due to no customer email associted. ");
         return false;
      } else {
         MailArticle mailArticle = this.fillAsMailArticle(ntso);
         if (mailArticle == null) {
            logger.log(Level.WARNING, "The email of " + soLogKey + " is not sent due to empty mail body. ");
            return false;
         } else {
            return this.sendEmail(custEmail, mailArticle, so.getSalesRepre().getEmail(), soLogKey, result);
         }
      }
   }

   private MailArticle fillAsMailArticle(NotiTypedSaleOrder ntso) {
      SaleOrder so = ntso.getSaleOrder();

      try {
         String subject;
         String body;
         if (ntso.getNotiType() == NotiType.REVISED) {
            subject = "Your Revised Order " + so.getOutOrderCode() + " Was Received";
            body = this.saleOrderRevisedTempl.apply(this.makeTemplContext(so));
            return new MailArticle(subject, body);
         } else {
            subject = "Your Order " + so.getOutOrderCode() + " Was Received";
            body = this.saleOrderConfirmedTempl.apply(this.makeTemplContext(so));
            return new MailArticle(subject, body);
         }
      } catch (IOException var5) {
         logger.log(Level.SEVERE, "Failed to apply template for SaleOrder " + (String)so.getId() + " / " + so.getOutOrderCode(), var5);
         return null;
      }
   }
}
