package com.jh.model;

import java.math.BigDecimal;
import java.util.Date;

public class ShipOrderPayment extends AbstractOrderBase {
   private BigDecimal expectedPaymentAmount;
   private BigDecimal paidAmount;
   private BigDecimal unpaidAmount;
   private Date invoiceDate;
   private Date today;
   private Integer overdueDays;

   public BigDecimal getExpectedPaymentAmount() {
      return this.expectedPaymentAmount;
   }

   public void setExpectedPaymentAmount(BigDecimal expectedPaymentAmount) {
      this.expectedPaymentAmount = expectedPaymentAmount;
   }

   public BigDecimal getPaidAmount() {
      return this.paidAmount;
   }

   public void setPaidAmount(BigDecimal paidAmount) {
      this.paidAmount = paidAmount;
   }

   public BigDecimal getUnpaidAmount() {
      return this.unpaidAmount;
   }

   public void setUnpaidAmount(BigDecimal unpaidAmount) {
      this.unpaidAmount = unpaidAmount;
   }

   public Date getInvoiceDate() {
      return this.invoiceDate;
   }

   public void setInvoiceDate(Date invoiceDate) {
      this.invoiceDate = invoiceDate;
   }

   public Date getToday() {
      return this.today;
   }

   public void setToday(Date today) {
      this.today = today;
   }

   public Integer getOverdueDays() {
      return this.overdueDays;
   }

   public void setOverdueDays(Integer overdueDays) {
      this.overdueDays = overdueDays;
   }
}
