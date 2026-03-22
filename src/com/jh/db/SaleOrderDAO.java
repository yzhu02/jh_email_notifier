package com.jh.db;

import com.jh.commons.utils.IOUtils;
import com.jh.model.OrderLineKey;
import com.jh.model.SaleOrder;
import com.jh.model.SaleOrderLine;
import java.io.IOException;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import org.apache.commons.collections4.CollectionUtils;

public class SaleOrderDAO extends AbstractOrderDAO {
   private static Logger logger = Logger.getLogger(SaleOrderDAO.class.getName());

   public SaleOrderDAO(Connection connection) {
      super(connection);
   }

   public List<SaleOrder> loadByIdLike(String orderIdPK, String orderCode) throws IOException, SQLException {
      String qrySalOrder = IOUtils.readAsString("select_sale_orders_by_id_like.sql", SaleOrderDAO.class);
      List<SaleOrder> saleOrders = new ArrayList<>();
      Map<String, SaleOrder> soMap = new HashMap<>();
      logger.info("Loading SaleOrders ...");
      PreparedStatement pst = this.connection.prepareStatement(qrySalOrder);
      Throwable var7 = null;

      try {
         pst.setString(1, orderIdPK);
         pst.setString(2, orderIdPK + "<%>");
         pst.setString(3, orderCode);
         ResultSet rs = pst.executeQuery();
         Throwable var9 = null;

         try {
            while(rs.next()) {
               SaleOrder so = this.mapToSaleOrder(rs);
               saleOrders.add(so);
               soMap.put(so.getId(), so);
            }
         } catch (Throwable var85) {
            var9 = var85;
            throw var85;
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
      } catch (Throwable var87) {
         var7 = var87;
         throw var87;
      } finally {
         if (pst != null) {
            if (var7 != null) {
               try {
                  pst.close();
               } catch (Throwable var77) {
                  var7.addSuppressed(var77);
               }
            } else {
               pst.close();
            }
         }

      }

      if (CollectionUtils.isEmpty(saleOrders)) {
         logger.warning("No data of SaleOrders by id like '" + orderIdPK + "' loaded.");
         return saleOrders;
      } else {
         String qrySalOrderLines = IOUtils.readAsString("select_sale_order_lines_by_id_like.sql", SaleOrderDAO.class);
         pst = this.connection.prepareStatement(qrySalOrderLines);
         Throwable var91 = null;

         try {
            pst.setString(1, orderIdPK);
            pst.setString(2, orderIdPK + "<%>");
            ResultSet rs = pst.executeQuery();
            Throwable var93 = null;

            try {
               while(rs.next()) {
                  SaleOrderLine orderLine = this.mapToOrderLine(rs);
                  SaleOrder so = (SaleOrder)soMap.get(((OrderLineKey)orderLine.getId()).getOrderId());
                  if (so != null) {
                     so.addOrderLine(orderLine);
                  }
               }
            } catch (Throwable var81) {
               var93 = var81;
               throw var81;
            } finally {
               if (rs != null) {
                  if (var93 != null) {
                     try {
                        rs.close();
                     } catch (Throwable var80) {
                        var93.addSuppressed(var80);
                     }
                  } else {
                     rs.close();
                  }
               }

            }
         } catch (Throwable var83) {
            var91 = var83;
            throw var83;
         } finally {
            if (pst != null) {
               if (var91 != null) {
                  try {
                     pst.close();
                  } catch (Throwable var79) {
                     var91.addSuppressed(var79);
                  }
               } else {
                  pst.close();
               }
            }

         }

         logger.info("" + saleOrders.size() + " of SaleOrder loaded.");
         return saleOrders;
      }
   }

   private SaleOrder mapToSaleOrder(ResultSet rs) throws SQLException {
      SaleOrder saleOrder = new SaleOrder();
      saleOrder.setId(rs.getString("salordicode"));
      saleOrder.setOrderCode(rs.getString("salordcode"));
      saleOrder.setOutOrderCode(rs.getString("outordercode"));
      saleOrder.setPaymentModeName(rs.getString("paymode_name"));
      saleOrder.setPaymentDays(rs.getInt("fdatenum"));
      this.mapCustomer(saleOrder, rs);
      this.mapSalesRepre(saleOrder, rs);
      return saleOrder;
   }

   private SaleOrderLine mapToOrderLine(ResultSet rs) throws SQLException {
      SaleOrderLine orderLine = new SaleOrderLine();
      String orderId = rs.getString("salordicode");
      Integer lineId = rs.getInt("idx");
      orderLine.setId(new OrderLineKey(orderId, lineId));
      this.mapOrderLineCommon(orderLine, rs);
      orderLine.setUnitPrice(rs.getBigDecimal("upric_p").setScale(2, RoundingMode.HALF_UP));
      orderLine.setDueDate(rs.getDate("consigndate"));
      return orderLine;
   }
}
