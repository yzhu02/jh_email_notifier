package com.jh.model;

import com.jh.commons.json.JsonConvertableBean;

public class NotiTypedSaleOrder extends JsonConvertableBean {

	public static enum NotiType {
		CONFIRMED,
		REVISED;
	}

   private SaleOrder saleOrder;
   private NotiType notiType;

   public SaleOrder getSaleOrder() {
      return this.saleOrder;
   }

   public void setSaleOrder(SaleOrder saleOrder) {
      this.saleOrder = saleOrder;
   }

   public NotiType getNotiType() {
      return this.notiType;
   }

   public void setNotiType(NotiType notiType) {
      this.notiType = notiType;
   }
}
