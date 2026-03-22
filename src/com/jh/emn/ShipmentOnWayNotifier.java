package com.jh.emn;

public class ShipmentOnWayNotifier extends BaseShipmentNotifier {
   public static final String SHIPMENT_ON_WAY_TEMPL_FILE_NAME = "shipment_on_way.hbs";

   public ShipmentOnWayNotifier() {
      this.templFileName = "shipment_on_way.hbs";
      this.notificationName = "SHIPMENT_ON_WAY";
      this.subject = "One Shipment is On the Way!";
   }
}
