package org.girod.javafx.tosvg;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javafx.css.CssMetaData;
import javafx.css.SimpleStyleableObjectProperty;
import javafx.css.StyleConverter;
import javafx.css.Styleable;
import javafx.css.StyleableObjectProperty;
import javafx.css.StyleableProperty;
import javafx.scene.Node;
import javafx.scene.effect.Blend;
import javafx.scene.effect.Effect;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.geometry.Insets;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javax.xml.parsers.DocumentBuilderFactory;
import org.girod.javafx.svgimage.SVGLoader;
import org.girod.javafx.svgimage.fromjfx.ConverterParameters;
import org.girod.javafx.svgimage.fromjfx.tosvg.SVGConverter;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import static org.junit.Assert.*;

/**
 * Regressions for spot light export and for regions declaring their own background properties.
 */
public class SVGConverterFixesTest {
   @Test
   public void exportsTheThreeCoordinatesOfASpotLightTarget() throws Exception {
      Document document = export(SVGConverterFixesTest::spotLitRectangle);
      Element spot = (Element) document.getElementsByTagName("feSpotLight").item(0);
      assertEquals("40.75", spot.getAttribute("pointsAtX"));
      assertEquals("50.3", spot.getAttribute("pointsAtY"));
      assertEquals("60.1", spot.getAttribute("pointsAtZ"));
   }

   @Test
   public void reloadsAnExportedSpotLight() throws Exception {
      File file = File.createTempFile("spot-light", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            convert(spotLitRectangle(), file);
            try {
               Node loaded = SVGLoader.load(file).getChildren().get(0);
               Light.Spot light = (Light.Spot) findLighting(loaded.getEffect()).getLight();
               assertEquals(10.25, light.getX(), 0);
               assertEquals(20.4, light.getY(), 0);
               assertEquals(30.2, light.getZ(), 0);
               assertEquals(40.75, light.getPointsAtX(), 0);
               assertEquals(50.3, light.getPointsAtY(), 0);
               assertEquals(60.1, light.getPointsAtZ(), 0);
               assertEquals(0.25, light.getSpecularExponent(), 0);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
      } finally {
         file.delete();
      }
   }

   // Light.Point coordinates were cut to integers as well
   @Test
   public void exportsPointLightCoordinatesAsDecimals() throws Exception {
      Document document = export(() -> {
         Rectangle rectangle = new Rectangle(10, 10, 20, 20);
         rectangle.setEffect(new Lighting(new Light.Point(10.25, 20.4, 30.2, Color.WHITE)));
         return rectangle;
      });
      Element point = (Element) document.getElementsByTagName("fePointLight").item(0);
      assertEquals("10.25", point.getAttribute("x"));
      assertEquals("20.4", point.getAttribute("y"));
      assertEquals("30.2", point.getAttribute("z"));
   }

   // A non-finite light value must not abort the export
   @Test
   public void exportsAnInfiniteLightValue() throws Exception {
      Document document = export(() -> {
         Rectangle rectangle = new Rectangle(10, 10, 20, 20);
         rectangle.setEffect(new Lighting(new Light.Point(Double.POSITIVE_INFINITY, 20, 30, Color.WHITE)));
         return rectangle;
      });
      Element point = (Element) document.getElementsByTagName("fePointLight").item(0);
      assertEquals("Infinity", point.getAttribute("x"));
   }

   // The loader blends the lighting with the source graphic
   private static Lighting findLighting(Effect effect) {
      if (effect instanceof Lighting) {
         return (Lighting) effect;
      }
      if (effect instanceof Blend) {
         Blend blend = (Blend) effect;
         Lighting top = findLighting(blend.getTopInput());
         return top != null ? top : findLighting(blend.getBottomInput());
      }
      return null;
   }

   private static Node spotLitRectangle() {
      Light.Spot light = new Light.Spot(10.25, 20.4, 30.2, 0.25, Color.WHITE);
      light.setPointsAtX(40.75);
      light.setPointsAtY(50.3);
      light.setPointsAtZ(60.1);
      Rectangle rectangle = new Rectangle(10, 10, 20, 20);
      rectangle.setEffect(new Lighting(light));
      return rectangle;
   }

   // JavaFX does not render such a property itself, only the Background of the Region
   @Test
   public void exportsARegionWithItsOwnBackgroundColorProperty() throws Exception {
      Document document = export(() -> {
         Region region = new CustomRegion();
         region.resize(40, 30);
         region.setBackground(new Background(new BackgroundFill(Color.GREEN, CornerRadii.EMPTY, Insets.EMPTY)));
         return region;
      });
      assertEquals(1, document.getElementsByTagName("rect").getLength());
      assertEquals("rgb(0,128,0)", ((Element) document.getElementsByTagName("rect").item(0)).getAttribute("fill"));
   }

   private static Document export(java.util.function.Supplier<Node> supplier) throws Exception {
      File file = File.createTempFile("fixes", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> convert(supplier.get(), file));
         return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
      } finally {
         file.delete();
      }
   }

   private static void convert(Node node, File file) {
      ConverterParameters parameters = new ConverterParameters();
      parameters.width = 100;
      parameters.height = 60;
      parameters.allowTransformForRoot = false;
      try {
         new SVGConverter(parameters).convert(node, file);
      } catch (Exception ex) {
         throw new RuntimeException(ex);
      }
   }

   public static class CustomRegion extends Region {
      private static final CssMetaData<CustomRegion, Paint> COLOR =
         new CssMetaData<CustomRegion, Paint>("-fx-background-color", StyleConverter.getPaintConverter(), Color.RED) {
         @Override
         public boolean isSettable(CustomRegion region) {
            return true;
         }

         @Override
         public StyleableProperty<Paint> getStyleableProperty(CustomRegion region) {
            return region.color;
         }
      };
      private final StyleableObjectProperty<Paint> color = new SimpleStyleableObjectProperty<>(COLOR, Color.RED);

      @Override
      public List<CssMetaData<? extends Styleable, ?>> getCssMetaData() {
         List<CssMetaData<? extends Styleable, ?>> list = new ArrayList<>(Region.getClassCssMetaData());
         list.add(COLOR);
         return list;
      }
   }
}
