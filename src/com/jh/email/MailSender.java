package com.jh.email;

import com.jh.commons.utils.StringUtils;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.mail.MessagingException;
import javax.mail.Transport;
import javax.mail.Message.RecipientType;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import org.apache.commons.lang3.ArrayUtils;

public class MailSender {
   private static Logger logger = Logger.getLogger(MailSender.class.getName());

   public void sendTo(MailSession mailSession, String to, String[] cc, String[] bcc, MailArticle mailArticle, ContentType contentType) throws MessagingException {
      this.sendTo(mailSession, new String[]{to}, cc, bcc, mailArticle.getSubject(), mailArticle.getBody(), contentType);
   }

   public void sendTo(MailSession mailSession, String to, String[] cc, String[] bcc, String subject, String body, ContentType contentType) throws MessagingException {
      this.sendTo(mailSession, new String[]{to}, cc, bcc, subject, body, contentType);
   }

   public void sendTo(MailSession mailSession, String[] to, String[] cc, String[] bcc, String subject, String body, ContentType contentType) throws MessagingException {
      this.send(mailSession, mailSession.getUser(), to, cc, bcc, subject, body, contentType);
   }

   public void send(MailSession mailSession, String fromEmail, String[] toEmails, String[] ccEmails, String[] bccEmails, String subject, String body, ContentType contentType) throws MessagingException {
      StringUtils.requireNonEmpty(fromEmail, "The 'from' email address cannot be empty.");
      StringUtils.requireAllNonEmpty(toEmails, "The 'to' email address cannot be empty.");

      try {
         MimeMessage message = this.createMimeMessage(mailSession, fromEmail, toEmails, ccEmails, bccEmails, subject, body, contentType);
         Transport.send(message);
         logger.info("An email is sent to " + ArrayUtils.toString(toEmails) + " successfully. ");
      } catch (MessagingException var10) {
         logger.log(Level.WARNING, "Fail to send email to " + ArrayUtils.toString(toEmails), var10);
         throw var10;
      }
   }

   private MimeMessage createMimeMessage(MailSession mailSession, String fromEmail, String[] toEmails, String[] ccEmails, String[] bccEmails, String subject, String body, ContentType contentType) throws MessagingException {
      MimeMessage message = new MimeMessage(mailSession.getSession());
      message.setFrom(new InternetAddress(fromEmail));
      message.setSubject(subject);
      message.setRecipients(RecipientType.TO, this.createAddrs(toEmails));
      if (ArrayUtils.isNotEmpty(ccEmails)) {
         message.setRecipients(RecipientType.CC, this.createAddrs(ccEmails));
      }

      if (ArrayUtils.isNotEmpty(bccEmails)) {
         message.setRecipients(RecipientType.BCC, this.createAddrs(bccEmails));
      }

      if (contentType == ContentType.TEXT_HTML) {
         message.setContent(body, contentType.getCanonicalName());
      } else {
         message.setText(body);
      }

      message.setSentDate(new Date());
      return message;
   }

   private InternetAddress[] createAddrs(String[] emailAddrs) throws AddressException {
      InternetAddress[] addresses = new InternetAddress[emailAddrs.length];

      for(int i = 0; i < emailAddrs.length; ++i) {
         addresses[i] = new InternetAddress(emailAddrs[i]);
      }

      return addresses;
   }
}
