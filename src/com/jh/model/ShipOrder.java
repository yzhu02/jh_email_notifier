package com.jh.model;

import java.util.Date;

public class ShipOrder extends AbstractOrder<ShipOrderLine> {
   private Date onboardDate;

   public Date getOnboardDate() {
      return this.onboardDate;
   }

   public void setOnboardDate(Date onboardDate) {
      this.onboardDate = onboardDate;
   }
}
