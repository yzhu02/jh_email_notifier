package com.jh.model;

import com.github.jknack.handlebars.Handlebars.SafeString;
import com.jh.commons.model.IdentifiableModel;
import java.math.BigDecimal;
import org.apache.commons.lang3.StringUtils;

public abstract class AbstractOrderLine extends IdentifiableModel<OrderLineKey> {
   private String partNo;
   private String customerPartNo;
   private String description;
   private String version;
   private BigDecimal quantity;

   public String getPartNo() {
      return this.partNo;
   }

   public void setPartNo(String partNo) {
      this.partNo = partNo;
   }

   public String getCustomerPartNo() {
      return this.customerPartNo;
   }

   public void setCustomerPartNo(String customerPartNo) {
      this.customerPartNo = customerPartNo;
   }

   public CharSequence getDiffCustPartNo() {
      return (CharSequence)(!StringUtils.equals(this.partNo, this.customerPartNo) && !StringUtils.isEmpty(this.customerPartNo) ? new SafeString(" <br> " + this.customerPartNo) : "");
   }

   public String getDescription() {
      return this.description;
   }

   public void setDescription(String description) {
      this.description = description;
   }

   public String getVersion() {
      return this.version;
   }

   public void setVersion(String version) {
      this.version = version;
   }

   public BigDecimal getQuantity() {
      return this.quantity;
   }

   public void setQuantity(BigDecimal quantity) {
      this.quantity = quantity;
   }
}
