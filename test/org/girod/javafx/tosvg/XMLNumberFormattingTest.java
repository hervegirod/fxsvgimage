package org.girod.javafx.tosvg;

import java.util.Locale;
import org.girod.javafx.svgimage.fromjfx.tosvg.xml.XMLNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class XMLNumberFormattingTest {
   @Test
   public void formatsAsciiNumbersRegardlessOfDefaultLocale() {
      Locale previous = Locale.getDefault();
      Locale previousFormat = Locale.getDefault(Locale.Category.FORMAT);
      Locale previousDisplay = Locale.getDefault(Locale.Category.DISPLAY);
      try {
         Locale[] locales = {Locale.GERMANY, Locale.forLanguageTag("fa-IR"), Locale.forLanguageTag("ar-EG")};
         for (Locale locale : locales) {
            Locale.setDefault(locale);
            XMLNode exported = new XMLNode("rect");
            exported.addAttribute("float", 2.25f);
            exported.addAttribute("double", 2.25d);
            exported.addAttribute("negative", -60.5d);
            assertEquals(locale.toLanguageTag(), "2.3", exported.getAttributeValue("float"));
            assertEquals(locale.toLanguageTag(), "2.3", exported.getAttributeValue("double"));
            assertEquals(locale.toLanguageTag(), "-60.5", exported.getAttributeValue("negative"));
            org.girod.javafx.svgimage.xml.parsers.xmltree.XMLNode parsed =
               new org.girod.javafx.svgimage.xml.parsers.xmltree.XMLNode("rect");
            parsed.addAttribute("float", 2.25f);
            assertEquals(locale.toLanguageTag(), "2.3", parsed.getAttributeValue("float"));
         }
      } finally {
         Locale.setDefault(previous);
         Locale.setDefault(Locale.Category.FORMAT, previousFormat);
         Locale.setDefault(Locale.Category.DISPLAY, previousDisplay);
      }
   }
}
