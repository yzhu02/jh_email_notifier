package com.jh.commons.model;

import com.jh.commons.json.JsonConvertableBean;

public class Pair<F, S> extends JsonConvertableBean {
   private F first;
   private S second;

   public Pair() {
   }

   public Pair(F first, S second) {
      this.first = first;
      this.second = second;
   }

   public F getFirst() {
      return this.first;
   }

   public void setFirst(F first) {
      this.first = first;
   }

   public S getSecond() {
      return this.second;
   }

   public void setSecond(S second) {
      this.second = second;
   }
}
