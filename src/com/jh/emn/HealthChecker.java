package com.jh.emn;

import com.jh.email.ContentType;
import com.jh.email.MailSender;
import com.jh.email.MailSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;
import java.util.logging.Logger;
import javax.mail.MessagingException;

public class HealthChecker {
   private static Logger logger = Logger.getLogger(HealthChecker.class.getName());

   public static void main(String[] args) throws ClassNotFoundException, IOException, SQLException, MessagingException {
      EmailNotifiers emn = new EmailNotifiers();
      emn.initialize();
      checkDbHealth(emn.getConnection());
      checkEmailHealth(emn.getMailSession());
      logger.info("Health check for DB connecton and email session looks good.");
   }

   static void checkDbHealth(Connection conn) throws SQLException {
      String qry = "SELECT TOP 1 * FROM salorder ";
      Statement stmt = conn.createStatement();
      Throwable var3 = null;

      try {
         ResultSet rs = stmt.executeQuery(qry);
         Throwable var5 = null;

         try {
            if (!rs.next()) {
               throw new RuntimeException("No data loaded from salorder table.");
            }
         } catch (Throwable var28) {
            var5 = var28;
            throw var28;
         } finally {
            if (rs != null) {
               if (var5 != null) {
                  try {
                     rs.close();
                  } catch (Throwable var27) {
                     var5.addSuppressed(var27);
                  }
               } else {
                  rs.close();
               }
            }

         }
      } catch (Throwable var30) {
         var3 = var30;
         throw var30;
      } finally {
         if (stmt != null) {
            if (var3 != null) {
               try {
                  stmt.close();
               } catch (Throwable var26) {
                  var3.addSuppressed(var26);
               }
            } else {
               stmt.close();
            }
         }

      }

      logger.info("DB connection looks good.");
   }

   static void checkEmailHealth(MailSession mailSession) throws MessagingException {
      MailSender sender = new MailSender();
      sender.sendTo(mailSession, "test4yz@gmail.com", (String[])null, (String[])null, "Health Check at " + new Date(), "Here is mail body...", ContentType.TEXT_HTML);
      logger.info("Email session looks good.");
   }
}
