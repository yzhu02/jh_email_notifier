package com.jh.model;

import com.jh.commons.model.IdentifiableModel.Named.Emailed;

public class Customer extends Emailed<String> {
   private String address;

   public String getAddress() {
      return this.address;
   }

   public void setAddress(String address) {
      this.address = address;
   }
}
