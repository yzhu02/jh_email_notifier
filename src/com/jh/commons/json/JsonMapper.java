package com.jh.commons.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonMapper {
   private ObjectMapper objectMapper = new ObjectMapper();
   private static JsonMapper instance = new JsonMapper();

   private JsonMapper() {
   }

   public static JsonMapper getInstance() {
      return instance;
   }

   public String toJsonString(Object bean) {
      try {
         return this.objectMapper.writeValueAsString(bean);
      } catch (JsonProcessingException var3) {
         throw new RuntimeException(var3);
      }
   }
}
