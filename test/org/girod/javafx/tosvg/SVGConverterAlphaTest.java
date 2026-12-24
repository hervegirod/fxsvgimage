package org.girod.javafx.tosvg;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javax.xml.parsers.DocumentBuilderFactory;
import org.girod.javafx.svgimage.SVGLoader;
import org.girod.javafx.svgimage.fromjfx.ConverterParameters;
import org.girod.javafx.svgimage.fromjfx.tosvg.SVGConverter;
import org.girod.javafx.svgimage.fromjfx.utils.Utilities;
import org.junit.Test;
import org.w3c.dom.Element;
import static org.junit.Assert.*;

/**
 * Checks that the alpha of translucent colors is exported exactly once.
 */
public class SVGConverterAlphaTest {
   private static final Color FILL = Color.rgb(200, 40, 40, 0.25);
   private static final Color STROKE = Color.rgb(20, 60, 180, 0.73);

   @Test
   public void exportsShapeAlphaOnce() throws Exception {
      Rectangle rectangle = new Rectangle(10, 10, 40, 30);
      rectangle.setFill(FILL);
      rectangle.setStroke(STROKE);
      Element rect = export(rectangle, "rect", 0);
      assertEquals("rgb(200,40,40)", rect.getAttribute("fill"));
      assertEquals("0.25", rect.getAttribute("fill-opacity"));
      assertEquals("rgb(20,60,180)", rect.getAttribute("stroke"));
      assertEquals("0.73", rect.getAttribute("stroke-opacity"));
   }

   @Test
   public void exportsLineAlphaOnce() throws Exception {
      Line line = new Line(5, 5, 40, 5);
      line.setStroke(STROKE);
      Element exported = export(line, "line", 0);
      assertEquals("rgb(20,60,180)", exported.getAttribute("stroke"));
      assertEquals("0.73", exported.getAttribute("opacity"));
   }

   @Test
   public void exportsRegionAlphaOnce() throws Exception {
      Element fill = export(translucentRegion(), "rect", 0);
      assertEquals("rgb(200,40,40)", fill.getAttribute("fill"));
      assertEquals("0.25", fill.getAttribute("fill-opacity"));
      Element border = export(translucentRegion(), "rect", 1);
      assertTrue(border.getAttribute("style").startsWith("stroke:rgb(20,60,180);"));
      assertEquals("0.73", border.getAttribute("stroke-opacity"));
   }

   @Test
   public void translucentRegionRoundTripMatchesJavaFx() throws Exception {
      File file = File.createTempFile("translucent-region", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = translucentRegion();
            convert(region, file);
            SnapshotParameters snapshot = new SnapshotParameters();
            snapshot.setViewport(new Rectangle2D(0, 0, 100, 60));
            WritableImage expected = region.snapshot(snapshot, null);
            WritableImage actual;
            try {
               actual = SVGLoader.load(file).snapshot(snapshot, null);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
            // one pixel inside the fill, one inside the border
            for (int[] point : new int[][]{{50, 30}, {2, 30}}) {
               Color a = expected.getPixelReader().getColor(point[0], point[1]);
               Color b = actual.getPixelReader().getColor(point[0], point[1]);
               assertEquals(a.getRed(), b.getRed(), 0.02);
               assertEquals(a.getGreen(), b.getGreen(), 0.02);
               assertEquals(a.getBlue(), b.getBlue(), 0.02);
               assertEquals(a.getOpacity(), b.getOpacity(), 0.02);
            }
         });
      } finally {
         file.delete();
      }
   }

   @Test
   public void loaderAppliesStrokeOpacityAttribute() throws Exception {
      File file = File.createTempFile("stroke-opacity", ".svg");
      try {
         String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
            + "<rect width=\"10\" height=\"10\" stroke=\"rgb(0,0,0)\" stroke-opacity=\"0.5\"/></svg>";
         Files.write(file.toPath(), svg.getBytes(StandardCharsets.UTF_8));
         JFXInvoker.getInstance().invokeBlocking(() -> {
            try {
               Shape shape = (Shape) SVGLoader.load(file).getChildren().get(0);
               assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), 0.01);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsTranslucentGradientStopsAsRgba() throws Exception {
      Rectangle rectangle = new Rectangle(10, 10, 40, 30);
      rectangle.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
         new Stop(0, FILL), new Stop(1, Color.BLUE)));
      assertEquals("rgba(200,40,40,0.25)", export(rectangle, "stop", 0).getAttribute("stop-color"));
   }

   @Test
   public void convertsDisabledAwareColors() {
      assertEquals("rgba(200,40,40,0.25)", Utilities.convertColor(FILL, false, 0));
      assertEquals("rgb(200,40,40)", Utilities.convertOpaqueColor(FILL));
      assertEquals("rgb(0,0,0)", Utilities.convertOpaqueColor(Color.TRANSPARENT));
   }

   private static Region translucentRegion() {
      Region region = new Region();
      region.resize(100, 60);
      region.setBackground(new Background(new BackgroundFill(FILL, CornerRadii.EMPTY, new Insets(4))));
      region.setBorder(new Border(new BorderStroke(STROKE, BorderStrokeStyle.SOLID, CornerRadii.EMPTY,
         new BorderWidths(4))));
      return region;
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

   private static Element export(Node node, String tag, int index) throws Exception {
      File file = File.createTempFile("alpha", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> convert(node, file));
         return (Element) DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            .getElementsByTagName(tag).item(index);
      } finally {
         file.delete();
      }
   }
}
