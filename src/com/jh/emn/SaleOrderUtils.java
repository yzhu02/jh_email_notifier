package com.jh.emn;

import com.jh.commons.utils.StringUtils;
import com.jh.model.SaleOrder;
import com.jh.model.SaleOrderLine;
import java.util.List;
import java.util.Objects;

public abstract class SaleOrderUtils {
   public static boolean isSaleOrderChanged(SaleOrder saleOrder0, SaleOrder saleOrder1) {
      if (saleOrder0 == null && saleOrder1 == null) {
         return false;
      } else if (saleOrder0 != null && saleOrder1 != null) {
         if (isOrderLinesChanged(saleOrder0.getOrderLines(), saleOrder1.getOrderLines())) {
            return true;
         } else if (!StringUtils.equals(saleOrder0.getPaymentModeName(), saleOrder1.getPaymentModeName())) {
            return true;
         } else {
            return !Objects.equals(saleOrder0.getPaymentDays(), saleOrder1.getPaymentDays());
         }
      } else {
         return true;
      }
   }

   public static boolean isOrderLinesChanged(List<SaleOrderLine> orderLines0, List<SaleOrderLine> orderLines1) {
      if (orderLines0 == null && orderLines1 == null) {
         return false;
      } else if (orderLines0 != null && orderLines1 != null) {
         if (orderLines0.size() != orderLines1.size()) {
            return true;
         } else {
            for(int i = 0; i < orderLines0.size(); ++i) {
               SaleOrderLine orderLine0 = (SaleOrderLine)orderLines0.get(i);
               SaleOrderLine orderLine1 = (SaleOrderLine)orderLines1.get(i);
               if (isOrderLineChanged(orderLine0, orderLine1)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   public static boolean isOrderLineChanged(SaleOrderLine orderLine0, SaleOrderLine orderLine1) {
      if (orderLine0 == null && orderLine1 == null) {
         return false;
      } else if (orderLine0 != null && orderLine1 != null) {
         if (!StringUtils.equals(orderLine0.getPartNo(), orderLine1.getPartNo())) {
            return true;
         } else if (!StringUtils.equals(orderLine0.getVersion(), orderLine1.getVersion())) {
            return true;
         } else if (!Objects.equals(orderLine0.getQuantity(), orderLine1.getQuantity())) {
            return true;
         } else {
            return !Objects.equals(orderLine0.getUnitPrice(), orderLine1.getUnitPrice());
         }
      } else {
         return true;
      }
   }
}
