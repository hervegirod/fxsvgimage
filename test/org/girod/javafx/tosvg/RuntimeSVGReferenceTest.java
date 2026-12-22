package org.girod.javafx.tosvg;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;
import static org.junit.Assert.*;

public class RuntimeSVGReferenceTest {
   @Test
   public void rejectsWrongTextFontAndViewport() throws Exception {
      File file = File.createTempFile("text-export-regression", ".svg");
      try {
         SVGConverterTextTest.TextConverterUtils source = new SVGConverterTextTest.TextConverterUtils();
         source.convert(file);
         String original = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
         String[] changed = {
            original.replace("Hello World!", "Wrong text"),
            original.replaceAll("font-size:[^;]+;", "font-size:999.0;"),
            original.replaceAll("font-family:[^;]+;", "font-family:Wrong;"),
            original.replaceFirst("width=\"[^\"]*\"", "width=\"999.0\"")
         };
         for (String mutation : changed) {
            assertNotEquals("The probe must change the exported SVG", original, mutation);
            Files.write(file.toPath(), mutation.getBytes(StandardCharsets.UTF_8));
            assertFalse(source.compareWithRuntimeLayout(getClass().getResource("text.svg"), file));
         }
      } finally {
         file.delete();
      }
   }

   @Test
   public void rejectsWrongButtonBackgroundGeometry() throws Exception {
      File file = File.createTempFile("button-export-regression", ".svg");
      try {
         SVGConverterButtonTest.ButtonConverterUtils source = new SVGConverterButtonTest.ButtonConverterUtils();
         source.convert(file);
         String original = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
         int rectangle = original.indexOf("<rect");
         assertTrue("The exported button must have background rectangles", rectangle >= 0);
         String mutation = original.substring(0, rectangle)
            + original.substring(rectangle).replaceFirst("width=\"[^\"]*\"", "width=\"999.0\"");
         assertNotEquals(original, mutation);
         Files.write(file.toPath(), mutation.getBytes(StandardCharsets.UTF_8));
         assertFalse(source.compareWithRuntimeLayout(getClass().getResource("button.svg"), file));
      } finally {
         file.delete();
      }
   }
}
