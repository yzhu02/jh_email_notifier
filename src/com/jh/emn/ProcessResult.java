package com.jh.emn;

public class ProcessResult {
   private ResultStatus resultStatus = null;
   private boolean databaseErrored = false;
   private boolean mailErrored = false;

   public ResultStatus getResultStatus() {
      return this.resultStatus;
   }

   public void setResultStatus(ResultStatus resultStatus) {
      this.resultStatus = resultStatus;
   }

   public boolean isDatabaseErrored() {
      return this.databaseErrored;
   }

   public void setDatabaseErrored(boolean databaseErrored) {
      this.databaseErrored = databaseErrored;
   }

   public boolean isMailErrored() {
      return this.mailErrored;
   }

   public void setMailErrored(boolean mailErrored) {
      this.mailErrored = mailErrored;
   }
}
