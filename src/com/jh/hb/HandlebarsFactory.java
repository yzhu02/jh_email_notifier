package com.jh.hb;

import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Helper;
import com.github.jknack.handlebars.Handlebars.SafeString;

public class HandlebarsFactory {
   private static HandlebarsFactory factory = new HandlebarsFactory();
   private static Handlebars handlebars = null;

   private HandlebarsFactory() {
   }

   public static HandlebarsFactory getInstance() {
      return factory;
   }

   public Handlebars getHandlebars() {
      if (handlebars == null) {
         handlebars = new Handlebars();
      }

      Helper<Object> hCellAltProp = (ctx, options) -> {
         Integer row = (Integer)options.param(0);
         Integer col = (Integer)options.param(1);
         String name = (String)options.param(2);
         String val0 = (String)options.param(3);
         String val1 = (String)options.param(4);
         String colValue = col % 2 == 0 ? val0 : val1;
         boolean isToBlank = (row + col) % 2 == 0;
         return new SafeString(isToBlank ? "" : name + "=\"" + colValue + "\"");
      };
      handlebars.registerHelper("cellAltProp", hCellAltProp);
      return handlebars;
   }
}
