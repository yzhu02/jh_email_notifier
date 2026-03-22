package com.jh.conf;

import com.jh.commons.utils.StringUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

public class DbConf {
   public static final String DB_CONF_FILE_NAME = "db.properties";
   public static final String PROP_DB_HOST = "db.host";
   public static final String PROP_DB_PORT = "db.port";
   public static final String PROP_DB_SERVICE_NAME = "db.service_name";
   public static final String PROP_DB_NAME = "db.name";
   public static final String PROP_DB_USER = "db.user";
   public static final String PROP_DB_PASSWORD = "db.password";
   protected String host = "localhost";
   protected Integer port = 1433;
   protected String serviceName = null;
   protected String databaseName;
   protected String user = "sa";
   protected String password = "sa";

   protected DbConf() {
   }

   public static DbConf load() throws IOException {
      DbConf dbConf = new DbConf();
      String dbConfFilePath = JhDirUtils.getConfDir() + File.separator + "db.properties";
      File dbConfFile = new File(dbConfFilePath);
      if (!dbConfFile.exists()) {
         throw new FileNotFoundException("DB conf file \"" + dbConfFilePath + "\" does not exist.");
      } else {
         dbConf.loadFromFile(dbConfFile);
         return dbConf;
      }
   }

   protected void loadFromFile(File confFile) throws FileNotFoundException, IOException {
      Properties props = new Properties();
      InputStream inStream = new FileInputStream(confFile);
      Throwable var4 = null;

      try {
         props.load(inStream);
      } catch (Throwable var13) {
         var4 = var13;
         throw var13;
      } finally {
         if (inStream != null) {
            if (var4 != null) {
               try {
                  inStream.close();
               } catch (Throwable var12) {
                  var4.addSuppressed(var12);
               }
            } else {
               inStream.close();
            }
         }

      }

      this.setValuesFrom(props);
   }

   protected void setValuesFrom(Properties props) {
      String propValHost = props.getProperty("db.host");
      if (StringUtils.isNotEmpty(propValHost)) {
         this.host = propValHost.trim();
      }

      String propValPort = props.getProperty("db.port");
      if (StringUtils.isNotEmpty(propValPort)) {
         try {
            this.port = Integer.valueOf(propValPort.trim());
         } catch (Exception var8) {
         }
      }

      String propValServiceName = props.getProperty("db.service_name");
      if (StringUtils.isNotEmpty(propValServiceName)) {
         this.serviceName = propValServiceName.trim();
      }

      String propValDbName = props.getProperty("db.name");
      if (StringUtils.isNotEmpty(propValDbName)) {
         this.databaseName = propValDbName.trim();
      }

      String propValUser = props.getProperty("db.user");
      if (StringUtils.isNotEmpty(propValUser)) {
         this.user = propValUser.trim();
      }

      String propValPwd = props.getProperty("db.password");
      if (StringUtils.isNotEmpty(propValPwd)) {
         this.password = propValPwd.trim();
      }

   }

   public void checkRequired() {
      StringUtils.requireNonEmpty(this.host, "'host' is required but is actually empty.");
      Objects.requireNonNull(this.port, "'port' is required but is actually null.");
      StringUtils.requireNonEmpty(this.databaseName, "'databaseName' is required but is actually empty.");
      StringUtils.requireNonEmpty(this.user, "'user' is required but is actually empty.");
   }

   public String getHost() {
      return this.host;
   }

   public Integer getPort() {
      return this.port;
   }

   public String getServiceName() {
      return this.serviceName;
   }

   public String getDatabaseName() {
      return this.databaseName;
   }

   public String getUser() {
      return this.user;
   }

   public String getPassword() {
      return this.password;
   }
}
