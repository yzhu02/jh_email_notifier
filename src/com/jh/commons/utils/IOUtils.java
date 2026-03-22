package com.jh.commons.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

public abstract class IOUtils extends org.apache.commons.io.IOUtils {
   public static String readAsString(String fileName, Class<?> clazz) throws IOException {
      Function<String, InputStream> f = (fn) -> {
         InputStream inStream = clazz.getResourceAsStream(fn);
         if (inStream == null) {
            inStream = clazz.getClassLoader().getResourceAsStream(fn);
         }

         return inStream;
      };
      return readAsString(fileName, f);
   }

   public static String readAsString(String fileName, Function<String, InputStream> streamResolver) throws IOException {
      InputStream inputStream = (InputStream)streamResolver.apply(fileName);
      Throwable var3 = null;

      String var4;
      try {
         var4 = toString(inputStream, StandardCharsets.UTF_8.name());
      } catch (Throwable var13) {
         var3 = var13;
         throw var13;
      } finally {
         if (inputStream != null) {
            if (var3 != null) {
               try {
                  inputStream.close();
               } catch (Throwable var12) {
                  var3.addSuppressed(var12);
               }
            } else {
               inputStream.close();
            }
         }

      }

      return var4;
   }

   public static String readAsString(File file) throws IOException {
      InputStream inputStream = new FileInputStream(file);
      Throwable var2 = null;

      String var3;
      try {
         var3 = toString(inputStream, StandardCharsets.UTF_8.name());
      } catch (Throwable var12) {
         var2 = var12;
         throw var12;
      } finally {
         if (inputStream != null) {
            if (var2 != null) {
               try {
                  inputStream.close();
               } catch (Throwable var11) {
                  var2.addSuppressed(var11);
               }
            } else {
               inputStream.close();
            }
         }

      }

      return var3;
   }
}
