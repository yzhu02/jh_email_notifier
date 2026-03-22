package com.jh.commons.utils;

import com.jh.commons.gpi.ExCallable;
import com.jh.commons.gpi.ExInvokable;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class GpiUtils {
   private static Logger logger = Logger.getLogger(GpiUtils.class.getName());

   public static <R> R callSilently(ExCallable<R> caller) {
      return callSilently(caller, (R) null);
   }

   public static <R> R callSilently(ExCallable<R> caller, R defaultValue) {
      try {
         return caller.call();
      } catch (Exception var3) {
         logger.log(Level.WARNING, var3.getMessage(), var3);
         return defaultValue;
      }
   }

   public static void invokeSilently(ExInvokable invoker) {
      try {
         invoker.invoke();
      } catch (Exception var2) {
         logger.log(Level.WARNING, var2.getMessage(), var2);
      }

   }

   public static <T> void setIfNotNull(T target, Consumer<T> setter) {
      if (target != null) {
         setter.accept(target);
      }

   }
}
