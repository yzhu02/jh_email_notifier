package com.jh.model;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractOrder<T extends AbstractOrderLine> extends AbstractOrderBase {
   private List<T> orderLines;

   public List<T> getOrderLines() {
      return this.orderLines;
   }

   public void setOrderLines(List<T> orderLines) {
      this.orderLines = orderLines;
   }

   public void addOrderLine(T orderLine) {
      if (this.orderLines == null) {
         this.orderLines = new ArrayList<>();
      }

      this.orderLines.add(orderLine);
   }
}
