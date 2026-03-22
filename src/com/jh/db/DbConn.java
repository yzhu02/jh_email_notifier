package com.jh.db;

import com.jh.commons.utils.StringUtils;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

public class DbConn {
   private static Logger logger = Logger.getLogger(DbConn.class.getName());

   public static Connection getConnection(String host, Integer port, String serviceInstanceName, String dbName, String user, String pwd) throws ClassNotFoundException, SQLException {
      return getConnByJtdsDriver(host, port, serviceInstanceName, dbName, user, pwd);
   }

   static Connection getConnByJtdsDriver(String host, Integer port, String serviceInstanceName, String dbName, String user, String pwd) throws ClassNotFoundException, SQLException {
      Class.forName("net.sourceforge.jtds.jdbc.Driver");
      String connUrl = makeJtdsConnUrl(host, port, serviceInstanceName, dbName);
      Connection conn = DriverManager.getConnection(connUrl, user, pwd);
      logger.info("DB connected: " + connUrl);
      return conn;
   }

   static String makeJtdsConnUrl(String host, Integer port, String serviceInstanceName, String dbName) {
      StringBuilder sb = new StringBuilder("jdbc:jtds:sqlserver://");
      sb.append(host);
      if (port != null) {
         sb.append(":").append(port);
      }

      sb.append("/").append(dbName);
      if (StringUtils.isNotEmpty(serviceInstanceName)) {
         sb.append(";instance=").append(serviceInstanceName);
      }

      return sb.toString();
   }

   static Connection getConnByMsSqlDriver(String host, Integer port, String serviceInstanceName, String dbName, String user, String pwd) throws ClassNotFoundException, SQLException {
      Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
      String connUrl = makeMsSqlConnUrl(host, port, serviceInstanceName, dbName);
      Connection conn = DriverManager.getConnection(connUrl, user, pwd);
      logger.info("DB connected: " + connUrl);
      return conn;
   }

   static String makeMsSqlConnUrl(String host, Integer port, String serviceInstanceName, String dbName) {
      StringBuilder sb = new StringBuilder("jdbc:sqlserver://");
      sb.append(host);
      if (StringUtils.isNotEmpty(serviceInstanceName)) {
         sb.append("\\").append(serviceInstanceName);
      }

      if (port != null) {
         sb.append(":").append(port);
      }

      sb.append(";database=").append(dbName);
      return sb.toString();
   }
}
