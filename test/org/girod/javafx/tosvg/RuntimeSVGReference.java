package org.girod.javafx.tosvg;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import org.girod.javafx.svgimage.xml.parsers.xmltree.XMLNode;
import org.girod.javafx.svgimage.xml.parsers.xmltree.XMLRoot;
import static org.junit.Assert.*;

/** Supplies font-dependent fixture values from the input scene, never from the exported SVG. */
final class RuntimeSVGReference {
   private RuntimeSVGReference() {
   }

   static void apply(XMLRoot expected, Node source) {
      assertTrue("Only text and labeled controls have font-dependent fixtures",
         source instanceof Text || source instanceof Labeled);
      expected.getAttributes().put("width", number(source.getBoundsInLocal().getMaxX()));
      expected.getAttributes().put("height", number(source.getBoundsInLocal().getMaxY()));

      Text text = source instanceof Text ? (Text) source : (Text) source.lookup(".text");
      assertNotNull("The input control must have a resolved text node", text);
      List<XMLNode> textNodes = find(expected, "text");
      assertEquals(1, textNodes.size());
      XMLNode textNode = textNodes.get(0);
      // The exporter deliberately substitutes Arial for JavaFX's platform-specific System font.
      String family = text.getFont().getFamily();
      if ("System".equals(family)) {
         family = "Arial";
      }
      String style = textNode.getAttributes().get("style")
         .replaceAll("font-size:[^;]+;", "font-size:" + Double.toString(text.getFont().getSize()) + ";")
         .replaceAll("font-family:[^;]+;", "font-family:"
            + java.util.regex.Matcher.quoteReplacement(family) + ";");
      textNode.getAttributes().put("style", style);
      if (source != text) {
         double x = text.getLayoutX() + text.getTranslateX();
         double y = text.getLayoutY() + text.getTranslateY();
         if (x != 0 || y != 0) {
            textNode.getAttributes().put("transform", "translate(" + x + " " + y + ")");
         } else {
            textNode.getAttributes().remove("transform");
         }
         Region control = (Region) source;
         List<XMLNode> rectangles = find(expected, "rect");
         List<BackgroundFill> fills = control.getBackground().getFills();
         assertEquals("The fixture still checks every background layer", fills.size(), rectangles.size());
         for (int i = 0; i < fills.size(); i++) {
            rectangles.get(i).getAttributes().put("width",
               number((int) (control.getWidth() - fills.get(i).getInsets().getRight())));
            rectangles.get(i).getAttributes().put("height",
               number((int) (control.getHeight() - fills.get(i).getInsets().getBottom())));
         }
      }
   }

   private static String number(double value) {
      return String.format(Locale.ROOT, "%.1f", value);
   }

   private static List<XMLNode> find(XMLNode root, String name) {
      List<XMLNode> result = new ArrayList<>();
      if (name.equals(root.getName())) {
         result.add(root);
      }
      for (XMLNode child : root.getChildren()) {
         result.addAll(find(child, name));
      }
      return result;
   }
}
