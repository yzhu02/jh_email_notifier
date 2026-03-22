package com.jh.commons.misc;

public class Holder<T> {
   private T holdee;

   public Holder() {
   }

   public Holder(T holdee) {
      this.holdee = holdee;
   }

   public T get() {
      return this.holdee;
   }

   public void set(T holdee) {
      this.holdee = holdee;
   }
}
