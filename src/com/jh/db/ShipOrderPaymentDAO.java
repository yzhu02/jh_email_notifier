package com.jh.db;

import com.jh.commons.utils.IOUtils;
import com.jh.model.ShipOrderPayment;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;
import org.apache.commons.collections4.CollectionUtils;

public class ShipOrderPaymentDAO extends AbstractOrderDAO {
   private static Logger logger = Logger.getLogger(ShipOrderPaymentDAO.class.getName());

   public ShipOrderPaymentDAO(Connection connection) {
      super(connection);
   }

   public List<ShipOrderPayment> loadUncompletedShipOrderPayments(Date startInvoiceDate, Double minThreshold) throws IOException, SQLException {
      String qry = IOUtils.readAsString("select_uncompleted_ship_order_payments.sql", ShipOrderPaymentDAO.class);
      logger.info("Loading uncompleted ShipOrderPayments ...");
      List<ShipOrderPayment> uncompletedShipOrderPayments = new ArrayList<>();
      PreparedStatement pst = this.connection.prepareStatement(qry);
      Throwable var6 = null;

      try {
         pst.setDate(1, new java.sql.Date(startInvoiceDate.getTime()));
         pst.setDouble(2, minThreshold);
         ResultSet rs = pst.executeQuery();
         Throwable var8 = null;

         try {
            while(rs.next()) {
               ShipOrderPayment shipOrderPayment = this.mapToShipOrderPayment(rs);
               uncompletedShipOrderPayments.add(shipOrderPayment);
            }
         } catch (Throwable var31) {
            var8 = var31;
            throw var31;
         } finally {
            if (rs != null) {
               if (var8 != null) {
                  try {
                     rs.close();
                  } catch (Throwable var30) {
                     var8.addSuppressed(var30);
                  }
               } else {
                  rs.close();
               }
            }

         }
      } catch (Throwable var33) {
         var6 = var33;
         throw var33;
      } finally {
         if (pst != null) {
            if (var6 != null) {
               try {
                  pst.close();
               } catch (Throwable var29) {
                  var6.addSuppressed(var29);
               }
            } else {
               pst.close();
            }
         }

      }

      if (CollectionUtils.isEmpty(uncompletedShipOrderPayments)) {
         logger.info("No uncompleted ShipOrderPayments found.");
         return uncompletedShipOrderPayments;
      } else {
         logger.info("uncompleted ShipOrderPayments is loaded.");
         return uncompletedShipOrderPayments;
      }
   }

   private ShipOrderPayment mapToShipOrderPayment(ResultSet rs) throws SQLException {
      ShipOrderPayment shipOrderPayment = new ShipOrderPayment();
      shipOrderPayment.setId(rs.getString("salshipicode"));
      shipOrderPayment.setOrderCode(rs.getString("salshipcode"));
      shipOrderPayment.setOutOrderCode(rs.getString("outordercode"));
      shipOrderPayment.setExpectedPaymentAmount(rs.getBigDecimal("expected_payment_amount"));
      shipOrderPayment.setPaidAmount(rs.getBigDecimal("paid_amount"));
      shipOrderPayment.setUnpaidAmount(rs.getBigDecimal("unpaid_amount"));
      shipOrderPayment.setInvoiceDate(rs.getDate("invoice_date"));
      shipOrderPayment.setToday(rs.getDate("today"));
      shipOrderPayment.setOverdueDays(rs.getInt("overdue_days"));
      this.mapCustomer(shipOrderPayment, rs);
      this.mapSalesRepre(shipOrderPayment, rs);
      return shipOrderPayment;
   }
}
