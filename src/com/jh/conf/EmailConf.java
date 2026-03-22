package com.jh.conf;

import com.jh.commons.utils.ArrayUtils;
import com.jh.commons.utils.StringUtils;
import com.jh.email.Protocol;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class EmailConf {
   public static final String EMAIL_CONF_FILE_NAME = "email.properties";
   public static final String PROP_MAIL_HOST = "mail.host";
   public static final String PROP_MAIL_PORT = "mail.port";
   public static final String PROP_MAIL_PROTOCOL = "mail.protocol";
   public static final String PROP_MAIL_USER = "mail.user";
   public static final String PROP_MAIL_PASSWORD = "mail.password";
   public static final String PROP_MAIL_CC = "mail.cc";
   public static final String PROP_MAIL_BCC = "mail.bcc";
   public static final String PROP_MAIL_DEBUG = "mail.debug";
   protected String host = null;
   protected Integer port = null;
   protected Protocol protocol = null;
   protected String user = null;
   protected String password = null;
   protected String[] ccRecipients = null;
   protected String[] bccRecipients = null;
   protected boolean debug = false;

   protected EmailConf() {
   }

   public static EmailConf load() throws IOException {
      EmailConf emailConf = new EmailConf();
      String emailConfFilePath = JhDirUtils.getConfDir() + File.separator + "email.properties";
      File emailConfFile = new File(emailConfFilePath);
      if (!emailConfFile.exists()) {
         throw new FileNotFoundException("Email conf file \"" + emailConfFilePath + "\" does not exist.");
      } else {
         emailConf.loadFromFile(emailConfFile);
         return emailConf;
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
      String propValHost = props.getProperty("mail.host");
      if (StringUtils.isNotEmpty(propValHost)) {
         this.host = propValHost.trim();
      }

      String propValPort = props.getProperty("mail.port");
      if (StringUtils.isNotEmpty(propValPort)) {
         try {
            this.port = Integer.valueOf(propValPort.trim());
         } catch (Exception var12) {
         }
      }

      String propValProtocol = props.getProperty("mail.protocol");
      if (StringUtils.isNotEmpty(propValProtocol)) {
         this.protocol = Protocol.valueOf(propValProtocol.trim());
      }

      String propValUser = props.getProperty("mail.user");
      if (StringUtils.isNotEmpty(propValUser)) {
         this.user = propValUser.trim();
      }

      String propValPwd = props.getProperty("mail.password");
      if (StringUtils.isNotEmpty(propValPwd)) {
         this.password = propValPwd.trim();
      }

      String propValCC = props.getProperty("mail.cc");
      if (StringUtils.isNotEmpty(propValCC)) {
         String[] ccs = ArrayUtils.trimAll(propValCC.split(","));
         this.ccRecipients = ccs;
      }

      String propValBCC = props.getProperty("mail.bcc");
      if (StringUtils.isNotEmpty(propValBCC)) {
         String[] bccs = ArrayUtils.trimAll(propValCC.split(","));
         this.bccRecipients = bccs;
      }

      String propValDebug = props.getProperty("mail.debug");
      if (StringUtils.isNotEmpty(propValDebug)) {
         try {
            this.debug = Boolean.valueOf(propValDebug.trim());
         } catch (Exception var11) {
         }
      }

   }

   public void checkRequired() {
      StringUtils.requireNonEmpty(this.host, "'host' is required but is actually empty.");
      if (this.port == null && this.protocol == null) {
         throw new RuntimeException("Either 'port' or 'protocol' is required but both are actually null.");
      } else {
         StringUtils.requireNonEmpty(this.user, "'user' is required but is actually empty.");
      }
   }

   public String getHost() {
      return this.host;
   }

   public Integer getPort() {
      return this.port;
   }

   public Protocol getProtocol() {
      return this.protocol;
   }

   public String getUser() {
      return this.user;
   }

   public String getPassword() {
      return this.password;
   }

   public String[] getCcRecipients() {
      return this.ccRecipients;
   }

   public String[] getBccRecipients() {
      return this.bccRecipients;
   }

   public boolean isDebug() {
      return this.debug;
   }
}
