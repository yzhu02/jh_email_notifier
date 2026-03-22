package com.jh.conf;

import com.jh.commons.utils.StringUtils;
import java.io.File;

public abstract class JhDirUtils {
   public static final String DIR_NAME_CONF = "conf";
   public static final String DIR_NAME_TEMPL = "templ";

   public static String getHomeDir() {
      return System.getProperty("JH_EMN_HOME");
   }

   public static String getRootDir() {
      String dir = getHomeDir();
      if (StringUtils.isNotEmpty(dir)) {
         return dir;
      } else {
         dir = System.getProperty("user.dir");
         if (dir.endsWith("bin")) {
            dir = dir.substring(0, dir.length() - 4);
         }

         return dir;
      }
   }

   public static String getConfDir() {
      return getDirOf("conf");
   }

   public static String getTemplDir() {
      return getDirOf("templ");
   }

   private static String getDirOf(String dirName) {
      return getRootDir() + File.separator + dirName;
   }
}
