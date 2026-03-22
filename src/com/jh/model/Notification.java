package com.jh.model;

import com.jh.commons.json.JsonConvertable;
import com.jh.commons.json.JsonMapper;

public class Notification implements JsonConvertable {

	public static enum Status {
		PENDING,
		SENT,
		NO_ACTION;
	}

   public static final String TABLE_NAME = "tq_notification";
   public static final String COL_NAME = "name";
   public static final String COL_REF_ID = "ref_id";
   public static final String COL_ALT_REF_ID = "alt_ref_id";
   public static final String COL_TIMESTAMP = "timestamp";
   public static final String COL_STATUS = "status";
   public static final String NOTIFICATION_NAME_SALE_ORDER = "SALE_ORDER";
   public static final String NOTIFICATION_NAME_SHIPMENT_READY = "SHIPMENT_READY";
   public static final String NOTIFICATION_NAME_SHIPMENT_ON_WAY = "SHIPMENT_ON_WAY";
   public static final String NOTIFICATION_PAYMENT_REMINDER_PREFIX = "PAYMENT_REMINDER_";

   private String name;
   private String refId;
   private String altRefId;

   public String getName() {
      return this.name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public String getRefId() {
      return this.refId;
   }

   public void setRefId(String refId) {
      this.refId = refId;
   }

   public String getAltRefId() {
      return this.altRefId;
   }

   public void setAltRefId(String altRefId) {
      this.altRefId = altRefId;
   }

   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      } else if (obj == this) {
         return true;
      } else if (!(obj instanceof Notification)) {
         return false;
      } else {
         Notification that = (Notification)obj;
         return this.getName().equals(that.getName()) && this.getRefId().equals(that.getRefId()) && this.getAltRefId().equals(that.getAltRefId());
      }
   }

   @Override
   public int hashCode() {
      return (this.getName() + "-" + this.getRefId() + "-" + this.getAltRefId()).hashCode();
   }

   @Override
   public String toString() {
      return this.toJsonString();
   }

   @Override
   public String toJsonString() {
      return JsonMapper.getInstance().toJsonString(this);
   }
}
