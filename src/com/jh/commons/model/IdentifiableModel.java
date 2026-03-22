package com.jh.commons.model;

import com.jh.commons.json.JsonConvertable;
import com.jh.commons.json.JsonMapper;

public class IdentifiableModel<T> implements Identifiable<T>, JsonConvertable {
   public static final String PROP_NAME_ID = "id";
 
   private T id;

   public T getId() {
      return this.id;
   }

   public void setId(T id) {
      this.id = id;
   }

   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      } else if (obj == this) {
         return true;
      } else if (!(obj instanceof IdentifiableModel)) {
         return false;
      } else {
         @SuppressWarnings("unchecked")
		IdentifiableModel<T> that = (IdentifiableModel<T>)obj;
         return this.getId().equals(that.getId());
      }
   }

   public int hashCode() {
      return this.id.hashCode();
   }

   public String toString() {
      return this.toJsonString();
   }

   public String toJsonString() {
      return JsonMapper.getInstance().toJsonString(this);
   }


   public static class Named<T> extends IdentifiableModel<T> {
	   private String name;

	   public String getName() {
		   return this.name;
	   }

	   public void setName(String name) {
		   this.name = name;
	   }

	   public static class Emailed<T> extends Named<T> {
		   private String email;

		   public String getEmail() {
			   return this.email;
		   }

		   public void setEmail(String email) {
			   this.email = email;
		   }
	   }
   }

}
