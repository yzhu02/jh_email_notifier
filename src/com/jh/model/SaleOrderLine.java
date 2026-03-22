package com.jh.model;

import java.math.BigDecimal;
import java.util.Date;

public class SaleOrderLine extends AbstractOrderLine {
   private BigDecimal unitPrice;
   private Date dueDate;

   public BigDecimal getUnitPrice() {
      return this.unitPrice;
   }

   public void setUnitPrice(BigDecimal unitPrice) {
      this.unitPrice = unitPrice;
   }

   public Date getDueDate() {
      return this.dueDate;
   }

   public void setDueDate(Date dueDate) {
      this.dueDate = dueDate;
   }
}
