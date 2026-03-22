package com.jh.model;

public class SaleOrder extends AbstractOrder<SaleOrderLine> {
   private String paymentModeName;
   private Integer paymentDays;

   public String getPaymentModeName() {
      return this.paymentModeName;
   }

   public void setPaymentModeName(String paymentModeName) {
      this.paymentModeName = paymentModeName;
   }

   public Integer getPaymentDays() {
      return this.paymentDays;
   }

   public void setPaymentDays(Integer paymentDays) {
      this.paymentDays = paymentDays;
   }
}
