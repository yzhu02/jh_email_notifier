package com.jh.commons.json;

public abstract class JsonConvertableBean implements JsonConvertable {
   public String toString() {
      return this.toJsonString();
   }

   public String toJsonString() {
      return JsonMapper.getInstance().toJsonString(this);
   }
}
