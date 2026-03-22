package com.jh.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.apache.commons.collections4.CollectionUtils;

public class GroupedShipOrderPayments extends AbstractCustomerSalesRepreBaseModel {
   private List<ShipOrderPayment> shipOrderPayments;

   public GroupedShipOrderPayments() {
   }

   public GroupedShipOrderPayments(Customer customer, SalesRepre salesRepre) {
      super(customer, salesRepre);
   }

   public List<ShipOrderPayment> getShipOrderPayments() {
      return this.shipOrderPayments;
   }

   public void setShipOrderPayments(List<ShipOrderPayment> shipOrderPayments) {
      this.shipOrderPayments = shipOrderPayments;
   }

   public void addShiOrderPayment(ShipOrderPayment shipOrderPayment) {
      if (this.shipOrderPayments == null) {
         this.shipOrderPayments = new ArrayList<>();
      }

      this.shipOrderPayments.add(shipOrderPayment);
   }

   public String getCurrencyCode() {
      return CollectionUtils.isEmpty(this.shipOrderPayments) ? "" : ((ShipOrderPayment)this.shipOrderPayments.get(0)).getCurrencyCode();
   }

   public BigDecimal getTotalUnpaidAmount() {
      if (CollectionUtils.isEmpty(this.shipOrderPayments)) {
         return BigDecimal.ZERO;
      } else {
         BigDecimal totalUnpaid = BigDecimal.ZERO;

         ShipOrderPayment sop;
         for(Iterator<ShipOrderPayment> var2 = this.shipOrderPayments.iterator(); var2.hasNext(); totalUnpaid = totalUnpaid.add(sop.getUnpaidAmount())) {
            sop = (ShipOrderPayment)var2.next();
         }

         return totalUnpaid;
      }
   }
}
