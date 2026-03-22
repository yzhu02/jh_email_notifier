package com.jh.model;

import com.jh.commons.json.JsonConvertableBean;
import java.util.Objects;

public abstract class AbstractCustomerSalesRepreBaseModel extends JsonConvertableBean {
   private Customer customer;
   private SalesRepre salesRepre;

   protected AbstractCustomerSalesRepreBaseModel() {
   }

   protected AbstractCustomerSalesRepreBaseModel(Customer customer, SalesRepre salesRepre) {
      this.customer = customer;
      this.salesRepre = salesRepre;
   }

   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      } else if (obj == this) {
         return true;
      } else if (!(obj instanceof AbstractCustomerSalesRepreBaseModel)) {
         return false;
      } else {
         AbstractCustomerSalesRepreBaseModel that = (AbstractCustomerSalesRepreBaseModel)obj;
         return Objects.equals(this.getCustomer(), that.getCustomer()) && Objects.equals(this.getSalesRepre(), that.getSalesRepre());
      }
   }

   public int hashCode() {
      String compositeId = this.customer != null ? (String)this.customer.getId() : "";
      if (this.salesRepre != null) {
         compositeId = compositeId + "_" + (String)this.salesRepre.getId();
      }

      return compositeId.hashCode();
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
