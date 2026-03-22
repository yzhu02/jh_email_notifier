package com.jh.db;

import com.jh.commons.sql.OrderBy;
import com.jh.model.Notification;
import com.jh.model.Notification.Status;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class NotificationDAO {
   private static Logger logger = Logger.getLogger(NotificationDAO.class.getName());
   private Connection connection;

   public NotificationDAO(Connection connection) {
      this.connection = connection;
   }

   public List<Notification> loadPendings() throws SQLException {
      List<Notification> notifications = new ArrayList<>();
      StringBuilder sbQry = (new StringBuilder("SELECT DISTINCT ")).append("name").append(",").append("ref_id").append(",").append("alt_ref_id").append(" FROM ").append("tq_notification").append(" WHERE ").append("status").append(" = '").append(Status.PENDING.name()).append("' ");
      logger.info("Loading Notifications ...");
      Statement stmt = this.connection.createStatement();
      Throwable var4 = null;

      try {
         ResultSet rs = stmt.executeQuery(sbQry.toString());
         Throwable var6 = null;

         try {
            while(rs.next()) {
               notifications.add(this.mapToNotification(rs));
            }
         } catch (Throwable var29) {
            var6 = var29;
            throw var29;
         } finally {
            if (rs != null) {
               if (var6 != null) {
                  try {
                     rs.close();
                  } catch (Throwable var28) {
                     var6.addSuppressed(var28);
                  }
               } else {
                  rs.close();
               }
            }

         }
      } catch (Throwable var31) {
         var4 = var31;
         throw var31;
      } finally {
         if (stmt != null) {
            if (var4 != null) {
               try {
                  stmt.close();
               } catch (Throwable var27) {
                  var4.addSuppressed(var27);
               }
            } else {
               stmt.close();
            }
         }

      }

      logger.info("" + notifications.size() + " of Notification loaded.");
      return notifications;
   }

   public List<Notification> loadBy(String name, Status status) throws SQLException {
      List<Notification> notifications = new ArrayList<>();
      StringBuilder sbQry = (new StringBuilder("SELECT DISTINCT ")).append("name").append(",").append("ref_id").append(",").append("alt_ref_id").append(" FROM ").append("tq_notification").append(" WHERE ").append("name").append("=? AND ").append("status").append("=? ");
      logger.info("Loading Notifications ...");
      PreparedStatement pst = this.connection.prepareStatement(sbQry.toString());
      Throwable var6 = null;

      try {
         pst.setString(1, name);
         pst.setString(2, status.name());
         ResultSet rs = pst.executeQuery();
         Throwable var8 = null;

         try {
            while(rs.next()) {
               notifications.add(this.mapToNotification(rs));
            }
         } catch (Throwable var31) {
            var8 = var31;
            throw var31;
         } finally {
            if (rs != null) {
               if (var8 != null) {
                  try {
                     rs.close();
                  } catch (Throwable var30) {
                     var8.addSuppressed(var30);
                  }
               } else {
                  rs.close();
               }
            }

         }
      } catch (Throwable var33) {
         var6 = var33;
         throw var33;
      } finally {
         if (pst != null) {
            if (var6 != null) {
               try {
                  pst.close();
               } catch (Throwable var29) {
                  var6.addSuppressed(var29);
               }
            } else {
               pst.close();
            }
         }

      }

      logger.info("" + notifications.size() + " of Notification loaded.");
      return notifications;
   }

   public List<Notification> loadNameLike(String like, Status status, OrderBy nameOrderBy) throws SQLException {
      List<Notification> notifications = new ArrayList<>();
      StringBuilder sbQry = (new StringBuilder("SELECT DISTINCT ")).append("name").append(",").append("ref_id").append(",").append("alt_ref_id").append(" FROM ").append("tq_notification").append(" WHERE ").append("name").append(" LIKE ? AND ").append("status").append("=? ");
      if (nameOrderBy != null) {
         sbQry.append(" ORDER BY ").append("name").append(" ").append(nameOrderBy.name());
      }

      logger.info("Loading Notifications ...");
      PreparedStatement pst = this.connection.prepareStatement(sbQry.toString());
      Throwable var7 = null;

      try {
         pst.setString(1, like);
         pst.setString(2, status.name());
         ResultSet rs = pst.executeQuery();
         Throwable var9 = null;

         try {
            while(rs.next()) {
               notifications.add(this.mapToNotification(rs));
            }
         } catch (Throwable var32) {
            var9 = var32;
            throw var32;
         } finally {
            if (rs != null) {
               if (var9 != null) {
                  try {
                     rs.close();
                  } catch (Throwable var31) {
                     var9.addSuppressed(var31);
                  }
               } else {
                  rs.close();
               }
            }

         }
      } catch (Throwable var34) {
         var7 = var34;
         throw var34;
      } finally {
         if (pst != null) {
            if (var7 != null) {
               try {
                  pst.close();
               } catch (Throwable var30) {
                  var7.addSuppressed(var30);
               }
            } else {
               pst.close();
            }
         }

      }

      logger.info("" + notifications.size() + " of Notification loaded.");
      return notifications;
   }

   private Notification mapToNotification(ResultSet rs) throws SQLException {
      Notification notification = new Notification();
      notification.setName(rs.getString("name"));
      notification.setRefId(rs.getString("ref_id"));
      notification.setAltRefId(rs.getString("alt_ref_id"));
      return notification;
   }

   public void updateStatusBy(Status newStatus, String name, String refId, String altRefId) throws SQLException {
      StringBuilder sbUpdSql = (new StringBuilder("UPDATE ")).append("tq_notification").append(" SET ").append("status").append("=? ").append(" WHERE ").append("name").append("=? AND ").append("ref_id").append("=? AND ").append("alt_ref_id").append("=? ");
      logger.info("Updating status for Notification ... ");
      PreparedStatement pst = this.connection.prepareStatement(sbUpdSql.toString());
      Throwable var7 = null;

      try {
         pst.setString(1, newStatus.name());
         pst.setString(2, name);
         pst.setString(3, refId);
         pst.setString(4, altRefId);
         int successed = pst.executeUpdate();
         logger.info("Count of Notification updated: " + successed);
      } catch (Throwable var16) {
         var7 = var16;
         throw var16;
      } finally {
         if (pst != null) {
            if (var7 != null) {
               try {
                  pst.close();
               } catch (Throwable var15) {
                  var7.addSuppressed(var15);
               }
            } else {
               pst.close();
            }
         }

      }

   }

   public void save(String name, String refId, String altRefId, Status status) throws SQLException {
      String insertSql = "INSERT INTO tq_notification ( name, ref_id,alt_ref_id,status ) VALUES (?, ?, ?, ?)";
      logger.info("Saving new record for " + name + " with status of " + status + " ... ");
      PreparedStatement pst = this.connection.prepareStatement(insertSql);
      Throwable var7 = null;

      try {
         pst.setString(1, name);
         pst.setString(2, refId);
         pst.setString(3, altRefId);
         pst.setString(4, status.name());
         pst.executeUpdate();
         logger.info("A new record for " + name + " with status of " + status + " saved successfully. ");
      } catch (Throwable var16) {
         var7 = var16;
         throw var16;
      } finally {
         if (pst != null) {
            if (var7 != null) {
               try {
                  pst.close();
               } catch (Throwable var15) {
                  var7.addSuppressed(var15);
               }
            } else {
               pst.close();
            }
         }

      }

   }
}
