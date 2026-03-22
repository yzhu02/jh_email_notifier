package com.jh.emn;

public class ShipmentReadyNotifier extends BaseShipmentNotifier {
   public static final String SHIPMENT_READY_TEMPL_FILE_NAME = "shipment_ready.hbs";

   public ShipmentReadyNotifier() {
      this.templFileName = "shipment_ready.hbs";
      this.notificationName = "SHIPMENT_READY";
      this.subject = "One Shipment is Ready!";
   }
}
