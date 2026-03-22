package com.jh.email;

import com.jh.commons.utils.StringUtils;
import java.util.Properties;
import java.util.logging.Logger;
import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;

public class MailSession {
   private static Logger logger = Logger.getLogger(MailSession.class.getName());
   private String host;
   private Integer port;
   private Protocol protocol;
   private String user;
   private String password;
   private boolean authRequired;
   private boolean debug;
   private Session session;

   public MailSession(String host, Protocol protocol, String user, String pwd, boolean debug) {
      this(host, protocol.getDefaultPort(), protocol, user, pwd, debug);
   }

   public MailSession(String host, Integer port, String user, String pwd, boolean debug) {
      this(host, port, Protocol.byDefaultPort(port), user, pwd, debug);
   }

   public MailSession(String host, Integer port, Protocol protocol, String user, String pwd, boolean debug) {
      this.authRequired = true;
      this.debug = false;
      this.session = null;
      this.set(host, port, protocol, user, pwd, debug);
      this.initSession();
   }

   void set(String host, Integer port, Protocol protocol, String user, String pwd, boolean debug) {
      StringUtils.requireNonEmpty(host, "'host' is required but empty string is passed.");
      if (port == null && protocol == null) {
         throw new RuntimeException("Either 'port' or 'protocol' is required but both are passed as null.");
      } else {
         StringUtils.requireNonEmpty(user, "'user' is required but empty string is passed.");
         this.host = host;
         if (port == null && protocol != null) {
            port = protocol.getDefaultPort();
         }

         this.port = port;
         if (protocol == null && port != null) {
            protocol = Protocol.byDefaultPort(port);
         }

         this.protocol = protocol;
         this.user = user;
         this.password = pwd;
         this.debug = debug;
      }
   }

   void initSession() {
      Properties props = new Properties();
      props.put("mail.smtp.host", this.host);
      props.put("mail.smtp.port", this.port);
      switch (this.protocol) {
      case SMTP:
    	 break;
      case SMTPS:
         props.put("mail.smtp.ssl.enable", true);
         break;
      case SSL:
         props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
         break;
      case TLS:
         props.put("mail.smtp.starttls.enable", true);
      }

      Authenticator authenticator = null;
      if (this.authRequired) {
         props.put("mail.smtp.auth", true);
         authenticator = new Authenticator() {

        	 @Override
        	 public PasswordAuthentication getPasswordAuthentication() {
        		 return new PasswordAuthentication(user, password);
        	 }
         };
      }

      this.session = Session.getInstance(props, authenticator);
      if (this.debug) {
         this.session.setDebug(this.debug);
      }

      logger.info("Mail session initiated.");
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

   public Session getSession() {
      return this.session;
   }

   public boolean isDebug() {
      return this.debug;
   }
}
