package com.jh.db;

import com.jh.commons.utils.IOUtils;
import com.jh.model.OrderLineKey;
import com.jh.model.ShipOrder;
import com.jh.model.ShipOrderLine;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

public class ShipOrderDAO extends AbstractOrderDAO {
   private static Logger logger = Logger.getLogger(ShipOrderDAO.class.getName());

   public ShipOrderDAO(Connection connection) {
      super(connection);
   }

   public ShipOrder loadById(String orderIdPK, String orderCode) throws IOException, SQLException {
      String qryShipOrder = IOUtils.readAsString("select_ship_order_by_id.sql", ShipOrderDAO.class);
      logger.info("Loading ShipOrder ...");
      ShipOrder shipOrder = null;
      PreparedStatement pst = this.connection.prepareStatement(qryShipOrder);
      Throwable var6 = null;

      try {
         pst.setString(1, orderIdPK);
         pst.setString(2, orderCode);
         ResultSet rs = pst.executeQuery();
         Throwable var8 = null;

         try {
            if (rs.next()) {
               shipOrder = this.mapToShipOrder(rs);
            }
         } catch (Throwable var80) {
            var8 = var80;
            throw var80;
         } finally {
            if (rs != null) {
               if (var8 != null) {
                  try {
                     rs.close();
                  } catch (Throwable var79) {
                     var8.addSuppressed(var79);
                  }
               } else {
                  rs.close();
               }
            }

         }
      } catch (Throwable var82) {
         var6 = var82;
         throw var82;
      } finally {
         if (pst != null) {
            if (var6 != null) {
               try {
                  pst.close();
               } catch (Throwable var76) {
                  var6.addSuppressed(var76);
               }
            } else {
               pst.close();
            }
         }

      }

      if (shipOrder == null) {
         logger.warning("No data of ShipOrder by id '" + orderIdPK + "' loaded.");
         return shipOrder;
      } else {
         String qryShipOrderLines = IOUtils.readAsString("select_ship_order_lines_by_id.sql", ShipOrderDAO.class);
         pst = this.connection.prepareStatement(qryShipOrderLines);
         Throwable var90 = null;

         try {
            pst.setString(1, orderIdPK);
            ResultSet rs = pst.executeQuery();
            Throwable var9 = null;

            try {
               while(rs.next()) {
                  ShipOrderLine orderLine = this.mapToOrderLine(rs);
                  shipOrder.addOrderLine(orderLine);
               }
            } catch (Throwable var84) {
               var9 = var84;
               throw var84;
            } finally {
               if (rs != null) {
                  if (var9 != null) {
                     try {
                        rs.close();
                     } catch (Throwable var78) {
                        var9.addSuppressed(var78);
                     }
                  } else {
                     rs.close();
                  }
               }

            }
         } catch (Throwable var86) {
            var90 = var86;
            throw var86;
         } finally {
            if (pst != null) {
               if (var90 != null) {
                  try {
                     pst.close();
                  } catch (Throwable var77) {
                     var90.addSuppressed(var77);
                  }
               } else {
                  pst.close();
               }
            }

         }

         logger.info("ShipOrder [id=" + orderIdPK + "] is loaded.");
         return shipOrder;
      }
   }

   private ShipOrder mapToShipOrder(ResultSet rs) throws SQLException {
      ShipOrder shipOrder = new ShipOrder();
      shipOrder.setId(rs.getString("salshipicode"));
      shipOrder.setOrderCode(rs.getString("salshipcode"));
      shipOrder.setOutOrderCode(rs.getString("outordercode"));
      shipOrder.setOnboardDate(rs.getDate("onboard_date"));
      this.mapCustomer(shipOrder, rs);
      this.mapSalesRepre(shipOrder, rs);
      return shipOrder;
   }

   private ShipOrderLine mapToOrderLine(ResultSet rs) throws SQLException {
      ShipOrderLine orderLine = new ShipOrderLine();
      String orderId = rs.getString("salshipicode");
      Integer lineId = rs.getInt("idx");
      orderLine.setId(new OrderLineKey(orderId, lineId));
      this.mapOrderLineCommon(orderLine, rs);
      return orderLine;
   }
}
