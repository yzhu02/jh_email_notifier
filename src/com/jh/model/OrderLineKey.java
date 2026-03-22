package com.jh.model;

public class OrderLineKey {
   private String orderId;
   private Integer lineId;

   public OrderLineKey() {
   }

   public OrderLineKey(String orderId, Integer lineId) {
      this.orderId = orderId;
      this.lineId = lineId;
   }

   public String getOrderId() {
      return this.orderId;
   }

   public void setOrderId(String orderId) {
      this.orderId = orderId;
   }

   public Integer getLineId() {
      return this.lineId;
   }

   public void setLineId(Integer lineId) {
      this.lineId = lineId;
   }

   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      } else if (obj == this) {
         return true;
      } else if (!(obj instanceof OrderLineKey)) {
         return false;
      } else {
         OrderLineKey that = (OrderLineKey)obj;
         return this.orderId.equals(that.orderId) && this.lineId.equals(that.lineId);
      }
   }

   public int hashCode() {
      return (this.orderId + "-" + this.lineId).hashCode();
   }
}
