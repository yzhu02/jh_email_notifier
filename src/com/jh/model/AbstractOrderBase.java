package com.jh.model;

import com.jh.commons.model.IdentifiableModel;

public abstract class AbstractOrderBase extends IdentifiableModel<String> {
   public static final String DEFAULT_CURRENCY_CODE = "USD";
   private String orderCode;
   private String outOrderCode;
   private Customer customer;
   private SalesRepre salesRepre;

   public String getCurrencyCode() {
      return "USD";
   }

   public String getOrderCode() {
      return this.orderCode;
   }

   public void setOrderCode(String orderCode) {
      this.orderCode = orderCode;
   }

   public String getOutOrderCode() {
      return this.outOrderCode;
   }

   public void setOutOrderCode(String outOrderCode) {
      this.outOrderCode = outOrderCode;
   }

   public Customer getCustomer() {
      return this.customer;
   }

   public void setCustomer(Customer customer) {
      this.customer = customer;
   }

   public SalesRepre getSalesRepre() {
      return this.salesRepre;
   }

   public void setSalesRepre(SalesRepre salesRepre) {
      this.salesRepre = salesRepre;
   }
}
