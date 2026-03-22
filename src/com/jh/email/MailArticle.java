package com.jh.email;

public class MailArticle {
   private String subject;
   private String body;

   public MailArticle() {
   }

   public MailArticle(String subject, String body) {
      this.subject = subject;
      this.body = body;
   }

   public String getSubject() {
      return this.subject;
   }

   public void setSubject(String subject) {
      this.subject = subject;
   }

   public String getBody() {
      return this.body;
   }

   public void setBody(String body) {
      this.body = body;
   }
}
