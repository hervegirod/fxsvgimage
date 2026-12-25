package org.girod.javafx.tosvg;

import java.io.File;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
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
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.shape.StrokeType;
import javax.xml.parsers.DocumentBuilderFactory;
import org.girod.javafx.svgimage.SVGLoader;
import org.girod.javafx.svgimage.fromjfx.ConverterParameters;
import org.girod.javafx.svgimage.fromjfx.tosvg.SVGConverter;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import static org.junit.Assert.*;

/**
 * Compares JavaFX rendering with the reloaded export of Regions whose corners or border sides differ.
 */
public class SVGConverterRegionSidesTest {
   private static final CornerRadii MIXED = new CornerRadii(24, 4, 16, 0, false);

   @Test
   public void backgroundsWithDifferentCornersMatchJavaFx() throws Exception {
      CornerRadii elliptic = new CornerRadii(30, 12, 8, 20, 14, 24, 4, 4, false, false, false, false, false, false, false, false);
      assertMatches(() -> region(new BackgroundFill(Color.GREEN, MIXED, Insets.EMPTY), null));
      assertMatches(() -> region(new BackgroundFill(Color.GREEN, elliptic, new Insets(3)), null));
   }

   @Test
   public void uniformStrokeWithDifferentCornersMatchesJavaFx() throws Exception {
      assertMatches(() -> region(null, new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, MIXED, new BorderWidths(4))));
   }

   // Percentage radii on a non square Region, which JavaFX 23 and later do not stroke as circles
   @Test
   public void percentageRadiiMatchJavaFx() throws Exception {
      for (double percentage : new double[]{0.25, 0.5}) {
         CornerRadii radii = new CornerRadii(percentage, true);
         assertMatches(() -> region(null, new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, radii, new BorderWidths(4),
            new Insets(8))));
         assertMatches(() -> region(null, new BorderStroke(Color.BLACK, BorderStrokeStyle.DASHED, radii, new BorderWidths(3))));
         assertMatches(() -> region(new BackgroundFill(Color.GREEN, radii, new Insets(8)), null));
         assertMatches(() -> region(null, sides(radii, new BorderWidths(4), BorderStrokeStyle.SOLID)));
      }
   }

   @Test
   public void differentSidesWithSquareCornersMatchJavaFx() throws Exception {
      assertMatches(() -> region(null, sides(CornerRadii.EMPTY, new BorderWidths(2, 4, 8, 12), BorderStrokeStyle.SOLID)));
      assertMatches(() -> region(null, sides(CornerRadii.EMPTY, new BorderWidths(4), BorderStrokeStyle.DASHED)));
      assertMatches(() -> region(null, new BorderStroke(Color.RED, Color.GREEN, Color.BLUE, Color.BLACK,
         BorderStrokeStyle.SOLID, BorderStrokeStyle.DASHED, BorderStrokeStyle.DOTTED, BorderStrokeStyle.SOLID,
         CornerRadii.EMPTY, new BorderWidths(0.1, 0.05, 0.1, 0.05, true, true, true, true), new Insets(2, 3, 4, 5))));
   }

   @Test
   public void differentSidesWithRoundedCornersMatchJavaFx() throws Exception {
      assertMatches(() -> region(null, sides(new CornerRadii(16), new BorderWidths(6), BorderStrokeStyle.SOLID)));
      assertMatches(() -> region(null, sides(MIXED, new BorderWidths(2, 4, 8, 6), BorderStrokeStyle.SOLID)));
      assertMatches(() -> region(null, sides(new CornerRadii(16), new BorderWidths(4), BorderStrokeStyle.DASHED)));
      assertMatches(() -> region(null, sides(new CornerRadii(16), new BorderWidths(4), BorderStrokeStyle.DOTTED)));
      for (StrokeType type : new StrokeType[]{StrokeType.CENTERED, StrokeType.OUTSIDE}) {
         BorderStrokeStyle style = new BorderStrokeStyle(type, StrokeLineJoin.MITER, StrokeLineCap.BUTT, 10, 0, null);
         assertMatches(() -> region(null, sides(new CornerRadii(12), new BorderWidths(4), style)));
      }
   }

   // Corners with a single zero radius do not take the square branch: JavaFX strokes one path per
   // side unless the radii are uniform and the top left horizontal radius is 0
   @Test
   public void sidesWithZeroRadiusCornersMatchJavaFx() throws Exception {
      CornerRadii oneCorner = new CornerRadii(12, 0, 0, 0, 0, 0, 0, 0, false, false, false, false,
         false, false, false, false);
      assertMatches(() -> region(null, sides(oneCorner, new BorderWidths(2, 4, 8, 6), BorderStrokeStyle.SOLID)));
      CornerRadii allCorners = new CornerRadii(12, 0, 0, 12, 12, 0, 0, 12, false, false, false, false,
         false, false, false, false);
      assertMatches(() -> region(null, sides(allCorners, new BorderWidths(2, 4, 8, 6), BorderStrokeStyle.SOLID)));
   }

   @Test
   public void bordersWithCustomLineJoinsMatchJavaFx() throws Exception {
      for (StrokeLineJoin join : new StrokeLineJoin[]{StrokeLineJoin.ROUND, StrokeLineJoin.BEVEL}) {
         BorderStrokeStyle style = new BorderStrokeStyle(StrokeType.CENTERED, join, StrokeLineCap.BUTT, 10, 0, null);
         assertMatches(() -> region(null, new BorderStroke(Color.BLACK, style, CornerRadii.EMPTY, new BorderWidths(10))));
      }
   }

   // The pixel comparison re-renders with this project's loader, so a bug shared by the exporter and
   // the loader would pass unnoticed; the exact markup pins the path and the dash pattern down
   @Test
   public void exportsExactSidePathMarkup() throws Exception {
      Supplier<Region> supplier = () -> region(null,
         sides(new CornerRadii(16), new BorderWidths(4), BorderStrokeStyle.SOLID));
      File file = File.createTempFile("side-path", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> export(supplier.get(), file));
         Element path = (Element) DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            .getElementsByTagName("path").item(0);
         assertEquals("M6.7,6.7 A16.0,16.0 0 0 1 18.0,2.0 L82.0,2.0 A16.0,16.0 0 0 1 93.3,6.7",
            path.getAttribute("d"));
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsExactDashArrayMarkup() throws Exception {
      Supplier<Region> supplier = () -> region(null,
         sides(CornerRadii.EMPTY, new BorderWidths(5), BorderStrokeStyle.DASHED));
      File file = File.createTempFile("dash-array", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> export(supplier.get(), file));
         Element line = (Element) DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            .getElementsByTagName("line").item(0);
         assertEquals("stroke:rgb(255,0,0);stroke-width:5.0;fill:none;stroke-dasharray:10.0,10.0;stroke-dashoffset:6.0;",
            line.getAttribute("style"));
      } finally {
         file.delete();
      }
   }

   // A border on a custom -fx-shape strokes the outline only; SVG fills a path black by default
   @Test
   public void exportsShapeBorderStrokeOnly() throws Exception {
      Supplier<Region> supplier = () -> shapeRegion();
      File file = File.createTempFile("shape-border", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> export(supplier.get(), file));
         Element path = (Element) DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            .getElementsByTagName("path").item(0);
         assertEquals("M10,10 L90,10 L50,70 Z", path.getAttribute("d"));
         assertEquals("stroke:rgb(0,0,0);stroke-width:3.0;fill:none;", path.getAttribute("style"));
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsOnlyVisibleSides() throws Exception {
      Supplier<Region> supplier = () -> region(null, new BorderStroke(Color.RED, Color.GREEN, Color.BLUE, null,
         BorderStrokeStyle.SOLID, BorderStrokeStyle.NONE, BorderStrokeStyle.SOLID, BorderStrokeStyle.NONE,
         CornerRadii.EMPTY, new BorderWidths(6), Insets.EMPTY));
      assertMatches(supplier);
      File file = File.createTempFile("visible-sides", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> export(supplier.get(), file));
         Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
         assertEquals(2, document.getElementsByTagName("rect").getLength());
      } finally {
         file.delete();
      }
   }

   @Test
   public void comparisonRejectsAWrongExport() throws Exception {
      File file = File.createTempFile("wrong-export", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            export(region(null, sides(MIXED, new BorderWidths(6), BorderStrokeStyle.SOLID)), file);
            Region other = region(null, new BorderStroke(Color.RED, BorderStrokeStyle.SOLID, MIXED, new BorderWidths(6)));
            assertNotEquals(0, countDifferentPixels(other, file));
         });
      } finally {
         file.delete();
      }
   }

   private static void assertMatches(Supplier<Region> supplier) throws Exception {
      File file = File.createTempFile("region-sides", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = supplier.get();
            export(region, file);
            assertEquals(0, countDifferentPixels(region, file));
         });
      } finally {
         file.delete();
      }
   }

   private static void export(Region region, File file) {
      ConverterParameters parameters = new ConverterParameters();
      parameters.width = 100;
      parameters.height = 60;
      parameters.allowTransformForRoot = false;
      try {
         new SVGConverter(parameters).convert(region, file);
      } catch (Exception ex) {
         throw new RuntimeException(ex);
      }
   }

   // Count the pixels which differ by more than antialiasing does
   private static int countDifferentPixels(Region region, File file) {
      SnapshotParameters snapshot = new SnapshotParameters();
      snapshot.setViewport(new Rectangle2D(-5, -5, 110, 70));
      WritableImage expected = region.snapshot(snapshot, null);
      WritableImage actual;
      try {
         actual = SVGLoader.load(file).snapshot(snapshot, null);
      } catch (Exception ex) {
         throw new RuntimeException(ex);
      }
      int count = 0;
      for (int y = 0; y < 70; y++) {
         for (int x = 0; x < 110; x++) {
            int p = expected.getPixelReader().getArgb(x, y);
            int q = actual.getPixelReader().getArgb(x, y);
            for (int shift = 0; shift < 32; shift += 8) {
               if (Math.abs(((p >>> shift) & 255) - ((q >>> shift) & 255)) > 64) {
                  count++;
                  break;
               }
            }
         }
      }
      return count;
   }

   private static BorderStroke sides(CornerRadii radii, BorderWidths widths, BorderStrokeStyle style) {
      return new BorderStroke(Color.RED, Color.GREEN, Color.BLUE, Color.BLACK, style, style, style, style,
         radii, widths, Insets.EMPTY);
   }

   private static Region region(BackgroundFill fill, BorderStroke stroke) {
      Region region = new Region();
      region.resize(100, 60);
      if (fill != null) {
         region.setBackground(new Background(fill));
      }
      if (stroke != null) {
         region.setBorder(new Border(stroke));
      }
      return region;
   }

   // A region with a triangle -fx-shape, not scaled, and a 3 px black SOLID border
   private static Region shapeRegion() {
      Region region = new Region();
      region.resize(100, 60);
      SVGPath shape = new SVGPath();
      shape.setContent("M10,10 L90,10 L50,70 Z");
      region.shapeProperty().set(shape);
      region.setScaleShape(false);
      region.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID,
         CornerRadii.EMPTY, new BorderWidths(3))));
      return region;
   }
}
