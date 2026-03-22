package com.jh.emn;

import com.github.jknack.handlebars.Context;
import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Template;
import com.jh.commons.utils.ArrayUtils;
import com.jh.commons.utils.IOUtils;
import com.jh.commons.utils.StringUtils;
import com.jh.conf.AppConf;
import com.jh.conf.EmailConf;
import com.jh.conf.JhDirUtils;
import com.jh.db.NotificationDAO;
import com.jh.email.ContentType;
import com.jh.email.MailArticle;
import com.jh.email.MailSender;
import com.jh.email.MailSession;
import com.jh.hb.HandlebarsFactory;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.mail.MessagingException;

public abstract class AbstractNotifier<M> {
   private static Logger logger = Logger.getLogger(AbstractNotifier.class.getName());
   protected AppConf appConf;
   protected EmailConf emailConf;
   protected MailSession mailSession;
   protected Connection connection;
   protected NotificationDAO notificationDAO;

   protected void initialize(AppConf appConf, EmailConf emailConf, MailSession mailSession, Connection connection, NotificationDAO notificationDAO) throws IOException {
      this.appConf = appConf;
      this.emailConf = emailConf;
      this.mailSession = mailSession;
      this.connection = connection;
      this.notificationDAO = notificationDAO;
   }

   public void setAppConf(AppConf appConf) {
      this.appConf = appConf;
   }

   public void setEmailConf(EmailConf emailConf) {
      this.emailConf = emailConf;
   }

   public void setMailSession(MailSession mailSession) {
      this.mailSession = mailSession;
   }

   public void setConnection(Connection connection) {
      this.connection = connection;
   }

   protected Template loadTemplate(String templFileName) throws IOException {
      String templContent = null;
      File templFile = new File(JhDirUtils.getTemplDir() + File.separator + templFileName);
      if (templFile.exists()) {
         templContent = IOUtils.readAsString(templFile);
      } else {
         templContent = IOUtils.readAsString(templFileName, this.getClass());
      }

      if (StringUtils.isEmpty(templContent)) {
         throw new RuntimeException("Failed to load template of " + templFileName);
      } else {
         Handlebars handlebars = HandlebarsFactory.getInstance().getHandlebars();
         Template template = handlebars.compileInline(templContent);
         logger.info("Template " + templFileName + " loaded successfully.");
         return template;
      }
   }

   protected Context makeTemplContext(Object model) {
      Context ctx = Context.newContext(model);
      String logoUrl = this.appConf != null ? this.appConf.getLogoUrl() : "http://res.cloudinary.com/dmso7vamn/image/upload/v1476044675/exmek_logo_156_35_i4gleg.png";
      ctx.data("exmekLogoUrl", logoUrl);
      return ctx;
   }

   protected boolean sendEmail(String custEmail, MailArticle mailArticle, String additionalBcc, String logKey, ProcessResult result) {
      MailSender sender = new MailSender();
      String[] bcc = (String[])ArrayUtils.addNonNull(this.emailConf.getBccRecipients(), additionalBcc);

      try {
         sender.sendTo(this.mailSession, custEmail, this.emailConf.getCcRecipients(), bcc, mailArticle, ContentType.TEXT_HTML);
         return true;
      } catch (MessagingException var9) {
         logger.log(Level.SEVERE, "Failed to send " + logKey + " to " + custEmail, var9);
         result.setMailErrored(true);
         return false;
      }
   }
}
