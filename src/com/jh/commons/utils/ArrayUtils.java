package com.jh.commons.utils;

public abstract class ArrayUtils extends org.apache.commons.lang3.ArrayUtils {
   public static String[] trimAll(String[] ss) {
      if (isEmpty(ss)) {
         return ss;
      } else {
         for(int i = 0; i < ss.length; ++i) {
            ss[i] = ss[i].trim();
         }

         return ss;
      }
   }

   public static <T> T[] addNonNull(T[] array, T elem) {
      if (array == null && elem == null) {
         return null;
      } else {
         return elem != null ? add(array, elem) : array;
      }
   }
}
