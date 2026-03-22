package com.jh.emn;

import com.jh.model.Notification;
import com.jh.model.Notification.Status;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.collections4.CollectionUtils;

public abstract class AbstractPerQueuedNotifier<M> extends AbstractNotifier<M> {
   private static Logger logger = Logger.getLogger(AbstractPerQueuedNotifier.class.getName());

   public ProcessResult process(List<Notification> pendingNotifications) {
      ProcessResult result = new ProcessResult();
      if (CollectionUtils.isEmpty(pendingNotifications)) {
         return result;
      } else {
         boolean hasSuccess = false;
         boolean hasFail = false;
         Iterator<Notification> var5 = pendingNotifications.iterator();

         while(var5.hasNext()) {
            Notification pn = (Notification)var5.next();
            boolean nSucceeded = this.process(pn, result);
            if (nSucceeded) {
               hasSuccess = true;
            } else {
               hasFail = true;
            }
         }

         if (hasSuccess && !hasFail) {
            result.setResultStatus(ResultStatus.COMPLETED);
         } else if (hasSuccess && hasFail) {
            result.setResultStatus(ResultStatus.PARTIAL);
         } else if (!hasSuccess && hasFail) {
            result.setResultStatus(ResultStatus.FAILED);
         }

         return result;
      }
   }

   protected boolean process(Notification pendingNotification, ProcessResult result) {
      M model = this.loadTemplModel(pendingNotification.getRefId(), pendingNotification.getAltRefId(), result);
      if (model == null) {
         return this.updateNotificationStatus(Status.NO_ACTION, this.getNotificationName(), pendingNotification.getRefId(), pendingNotification.getAltRefId(), result);
      } else {
         boolean emailSent = this.sendEmail(model, result);
         return emailSent ? this.updateNotificationStatus(Status.SENT, this.getNotificationName(), pendingNotification.getRefId(), pendingNotification.getAltRefId(), result) : false;
      }
   }

   protected abstract String getNotificationName();

   protected abstract M loadTemplModel(String var1, String var2, ProcessResult var3);

   protected abstract boolean sendEmail(M var1, ProcessResult var2);

   protected boolean updateNotificationStatus(Status newStatus, String name, String refIdPK, String altRefId, ProcessResult result) {
      try {
         this.notificationDAO.updateStatusBy(newStatus, name, refIdPK, altRefId);
         return true;
      } catch (SQLException var7) {
         logger.log(Level.SEVERE, "Failed to update Notification status for name=" + name + " and ref_id=" + refIdPK, var7);
         result.setDatabaseErrored(true);
         return false;
      }
   }
}
