package org.girod.javafx.compat;

import java.io.File;
import java.util.Locale;
import javafx.scene.Group;
import javafx.scene.image.WritableImage;
import javafx.geometry.Insets;
import javafx.scene.layout.Region;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Text;
import javax.xml.parsers.DocumentBuilderFactory;
import org.girod.javafx.svgimage.SVGLoader;
import org.girod.javafx.svgimage.SVGImage;
import org.girod.javafx.svgimage.fromjfx.ConverterParameters;
import org.girod.javafx.svgimage.fromjfx.tosvg.SVGConverter;
import org.girod.javafx.tosvg.JFXInvoker;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import static org.junit.Assert.*;

/** Exercises converter and loader linkage when newer-JDK jars run on Java 8. */
public class Java8CompatibilityTest {
   @Test
   public void insetPercentageBorderRoundTripMatchesJavaFx() throws Exception {
      File file = File.createTempFile("inset-percentage-border", ".svg");
      try {
         for (double percentage : new double[]{0.25, 0.5}) {
            JFXInvoker.getInstance().invokeBlocking(() -> {
               Region region = new Region();
               region.resize(100, 60);
               region.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID,
                  new CornerRadii(percentage, true), new BorderWidths(4), new Insets(15))));
               ConverterParameters parameters = new ConverterParameters();
               parameters.width = 100;
               parameters.height = 60;
               parameters.allowTransformForRoot = false;
               try {
                  new SVGConverter(parameters).convert(region, file);
                  // Software pipelines differ at 2–4 capsule-edge pixels (at most 39/255 per channel).
                  assertRegionRoundTripPixels(region, file, 4, 40);
                  if (ellipticalCornersAreStroked()) {
                     assertRoundTripRejectsCircularCorners(region, file);
                  } else {
                     assertRoundTripRejectsWrongBorderRadius(region, file);
                  }
               } catch (Exception ex) {
                  throw new RuntimeException(ex);
               }
            });
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            if (ellipticalCornersAreStroked()) {
               assertEquals(0, document.getElementsByTagName("rect").getLength());
               Element path = (Element) document.getElementsByTagName("path").item(0);
               String start = percentage == 0.25 ? "M17.0,24.5 A17.5,7.5 " : "M17.0,32.0 A35.0,15.0 ";
               assertTrue(path.getAttribute("d"), path.getAttribute("d").startsWith(start));
               continue;
            }
            assertEquals(1, document.getElementsByTagName("rect").getLength());
            Element border = (Element) document.getElementsByTagName("rect").item(0);
            assertEquals("17.0", border.getAttribute("x"));
            assertEquals("17.0", border.getAttribute("y"));
            assertEquals("66.0", border.getAttribute("width"));
            assertEquals("26.0", border.getAttribute("height"));
            assertEquals("13.0", border.getAttribute("rx"));
            assertEquals("13.0", border.getAttribute("ry"));
         }
      } finally {
         file.delete();
      }
   }

   @Test
   public void insetPercentageBackgroundRoundTripMatchesJavaFx() throws Exception {
      File file = File.createTempFile("inset-percentage-background", ".svg");
      double[] percentages = {0.25, 0.5};
      String[] expectedX = {"17.5", "35.0"};
      String[] expectedY = {"7.5", "15.0"};
      try {
         for (int i = 0; i < percentages.length; i++) {
            final double percentage = percentages[i];
            JFXInvoker.getInstance().invokeBlocking(() -> {
               Region region = new Region();
               region.resize(100, 60);
               region.setBackground(new Background(new BackgroundFill(Color.GREEN,
                  new CornerRadii(percentage, true), new Insets(15))));
               ConverterParameters parameters = new ConverterParameters();
               parameters.width = 100;
               parameters.height = 60;
               parameters.allowTransformForRoot = false;
               try {
                  new SVGConverter(parameters).convert(region, file);
                  assertRegionRoundTripPixels(region, file);
               } catch (Exception ex) {
                  throw new RuntimeException(ex);
               }
            });
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            assertEquals(1, document.getElementsByTagName("rect").getLength());
            Element background = (Element) document.getElementsByTagName("rect").item(0);
            assertEquals("15.0", background.getAttribute("x"));
            assertEquals("15.0", background.getAttribute("y"));
            assertEquals("70.0", background.getAttribute("width"));
            assertEquals("30.0", background.getAttribute("height"));
            assertEquals(expectedX[i], background.getAttribute("rx"));
            assertEquals(expectedY[i], background.getAttribute("ry"));
         }
      } finally {
         file.delete();
      }
   }

   @Test
   public void roundedBorderRoundTripMatchesJavaFxForEveryAlignment() throws Exception {
      File file = File.createTempFile("rounded-border-alignment", ".svg");
      try {
         for (StrokeType type : StrokeType.values()) {
            JFXInvoker.getInstance().invokeBlocking(() -> {
               Region region = new Region();
               region.resize(100, 60);
               BorderStrokeStyle style = new BorderStrokeStyle(type, StrokeLineJoin.MITER,
                  StrokeLineCap.BUTT, 10, 0, java.util.Collections.emptyList());
               region.setBorder(new Border(new BorderStroke(Color.BLACK, style,
                  new CornerRadii(12), new BorderWidths(4))));
               ConverterParameters parameters = new ConverterParameters();
               parameters.width = 100;
               parameters.height = 60;
               parameters.allowTransformForRoot = false;
               try {
                  new SVGConverter(parameters).convert(region, file);
                  assertRegionRoundTripPixels(region, file);
               } catch (Exception ex) {
                  throw new RuntimeException(ex);
               }
            });
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            assertEquals(1, document.getElementsByTagName("rect").getLength());
            Element border = (Element) document.getElementsByTagName("rect").item(0);
            assertEquals("12.0", border.getAttribute("rx"));
            assertEquals("12.0", border.getAttribute("ry"));
         }
      } finally {
         file.delete();
      }
   }

   private static void assertRegionRoundTripPixels(Region region, File file) throws Exception {
      assertRegionRoundTripPixels(region, file, 0, 0);
   }

   private static void assertRoundTripRejectsWrongBorderRadius(Region region, File file) throws Exception {
      byte[] original = java.nio.file.Files.readAllBytes(file.toPath());
      String xml = new String(original, java.nio.charset.StandardCharsets.UTF_8);
      String wrong = xml.replace("rx=\"13.0\"", "rx=\"11.0\"").replace("ry=\"13.0\"", "ry=\"11.0\"");
      assertNotEquals("The negative control must change the border radius", xml, wrong);
      AssertionError failure = null;
      try {
         java.nio.file.Files.write(file.toPath(), wrong.getBytes(java.nio.charset.StandardCharsets.UTF_8));
         try {
            assertRegionRoundTripPixels(region, file, 4, 40);
         } catch (AssertionError expected) {
            failure = expected;
         }
      } finally {
         java.nio.file.Files.write(file.toPath(), original);
      }
      assertNotNull("The rendering check must reject an incorrect border radius", failure);
   }

   // JavaFX 23 and later stroke uniform corners whose radii differ as ellipses, earlier versions as circles.
   private static boolean ellipticalCornersAreStroked() {
      return !new CornerRadii(2, 1, 1, 2, 2, 1, 1, 2, false, false, false, false, false, false, false, false).isUniform();
   }

   private static void assertRoundTripRejectsCircularCorners(Region region, File file) throws Exception {
      byte[] original = java.nio.file.Files.readAllBytes(file.toPath());
      String xml = new String(original, java.nio.charset.StandardCharsets.UTF_8);
      String wrong = xml.replaceFirst("<path d=\"[^\"]*\"",
         "<rect x=\"17.0\" y=\"17.0\" width=\"66.0\" height=\"26.0\" rx=\"13.0\" ry=\"13.0\"");
      assertNotEquals("The negative control must change the border corners", xml, wrong);
      AssertionError failure = null;
      try {
         java.nio.file.Files.write(file.toPath(), wrong.getBytes(java.nio.charset.StandardCharsets.UTF_8));
         try {
            assertRegionRoundTripPixels(region, file, 4, 40);
         } catch (AssertionError expected) {
            failure = expected;
         }
      } finally {
         java.nio.file.Files.write(file.toPath(), original);
      }
      assertNotNull("The rendering check must reject circular corners", failure);
   }

   private static void assertRegionRoundTripPixels(Region region, File file, int maximumDifferentPixels,
      int maximumChannelDifference) throws Exception {
      javafx.scene.SnapshotParameters snapshot = new javafx.scene.SnapshotParameters();
      // Include outside strokes and preserve the coordinates of inset fills.
      snapshot.setViewport(new javafx.geometry.Rectangle2D(-5, -5, 110, 70));
      WritableImage original = region.snapshot(snapshot, null);
      WritableImage exported = SVGLoader.load(file).snapshot(snapshot, null);
      assertEquals(original.getWidth(), exported.getWidth(), 0d);
      assertEquals(original.getHeight(), exported.getHeight(), 0d);
      int differentPixels = 0;
      for (int y = 0; y < 70; y++) {
         for (int x = 0; x < 110; x++) {
            int expected = original.getPixelReader().getArgb(x, y);
            int actual = exported.getPixelReader().getArgb(x, y);
            if (expected != actual) {
               differentPixels++;
               assertTrue("Too many differing pixels at " + x + "," + y, differentPixels <= maximumDifferentPixels);
               for (int shift = 0; shift < 32; shift += 8) {
                  int difference = Math.abs(((expected >>> shift) & 255) - ((actual >>> shift) & 255));
                  assertTrue("Pixel " + x + "," + y + " channel difference " + difference,
                     difference <= maximumChannelDifference);
               }
            }
         }
      }
   }

   @Test
   public void normalizesOversizedBackgroundAndBorderRadii() throws Exception {
      File file = File.createTempFile("oversized-corner-radii", ".svg");
      double[][] sizes = {{100, 60}, {60, 100}, {100, 60}};
      Insets[] insets = {Insets.EMPTY, Insets.EMPTY, new Insets(5)};
      String[] backgroundRadii = {"30.0", "30.0", "25.0"};
      // Uniform borders also cap their circular radius to half the centerline's shorter side.
      String[] borderRadii = {"29.0", "29.0", "24.0"};
      try {
         for (int i = 0; i < sizes.length; i++) {
            final double width = sizes[i][0];
            final double height = sizes[i][1];
            final Insets inset = insets[i];
            JFXInvoker.getInstance().invokeBlocking(() -> {
               Region region = new Region();
               region.resize(width, height);
               CornerRadii radii = new CornerRadii(40);
               region.setBackground(new Background(new BackgroundFill(Color.GREEN, radii, inset)));
               region.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID,
                  radii, new BorderWidths(2), inset)));
               ConverterParameters parameters = new ConverterParameters();
               parameters.width = width;
               parameters.height = height;
               parameters.allowTransformForRoot = false;
               try {
                  new SVGConverter(parameters).convert(region, file);
               } catch (Exception ex) {
                  throw new RuntimeException(ex);
               }
            });
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            assertEquals(2, document.getElementsByTagName("rect").getLength());
            Element background = (Element) document.getElementsByTagName("rect").item(0);
            Element border = (Element) document.getElementsByTagName("rect").item(1);
            assertEquals(backgroundRadii[i], background.getAttribute("rx"));
            assertEquals(backgroundRadii[i], background.getAttribute("ry"));
            assertEquals(borderRadii[i], border.getAttribute("rx"));
            assertEquals(borderRadii[i], border.getAttribute("ry"));
         }
      } finally {
         file.delete();
      }
   }

   @Test
   public void oversizedCornerRoundTripMatchesJavaFx() throws Exception {
      File file = File.createTempFile("oversized-corners-round-trip", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = new Region();
            region.resize(100, 60);
            region.setBackground(new Background(new BackgroundFill(Color.GREEN, new CornerRadii(40), Insets.EMPTY)));
            ConverterParameters parameters = new ConverterParameters();
            parameters.width = 100;
            parameters.height = 60;
            parameters.allowTransformForRoot = false;
            try {
               new SVGConverter(parameters).convert(region, file);
               WritableImage original = region.snapshot(null, null);
               WritableImage exported = SVGLoader.load(file).snapshot(new javafx.scene.SnapshotParameters(), null);
               assertEquals(100d, exported.getWidth(), 0d);
               assertEquals(60d, exported.getHeight(), 0d);
               assertEquals(Color.GREEN, exported.getPixelReader().getColor(25, 1));
               for (int y = 0; y < 60; y++) {
                  for (int x = 0; x < 100; x++) {
                     assertEquals("Pixel " + x + "," + y, original.getPixelReader().getArgb(x, y),
                        exported.getPixelReader().getArgb(x, y));
                  }
               }
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsPercentageCornerRadii() throws Exception {
      File file = File.createTempFile("percentage-corner-radii", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = new Region();
            region.resize(100, 60);
            CornerRadii radii = new CornerRadii(0.5, true);
            region.setBackground(new Background(new BackgroundFill(Color.GREEN, radii, Insets.EMPTY)));
            region.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID,
               radii, new BorderWidths(2))));
            ConverterParameters parameters = new ConverterParameters();
            parameters.width = 100;
            parameters.height = 60;
            parameters.allowTransformForRoot = false;
            try {
               new SVGConverter(parameters).convert(region, file);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
         Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
         Element background = (Element) document.getElementsByTagName("rect").item(0);
         assertEquals("50.0", background.getAttribute("rx"));
         assertEquals("30.0", background.getAttribute("ry"));
         if (ellipticalCornersAreStroked()) {
            assertEquals(1, document.getElementsByTagName("rect").getLength());
            Element border = (Element) document.getElementsByTagName("path").item(0);
            assertTrue(border.getAttribute("d"), border.getAttribute("d").startsWith("M1.0,31.0 A50.0,30.0 "));
         } else {
            assertEquals(2, document.getElementsByTagName("rect").getLength());
            Element border = (Element) document.getElementsByTagName("rect").item(1);
            assertEquals("29.0", border.getAttribute("rx"));
            assertEquals("29.0", border.getAttribute("ry"));
         }
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsValidSvgNumbersWithPersianLocale() throws Exception {
      File file = File.createTempFile("persian-locale-region", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Locale previous = Locale.getDefault();
            Locale previousFormat = Locale.getDefault(Locale.Category.FORMAT);
            Locale previousDisplay = Locale.getDefault(Locale.Category.DISPLAY);
            try {
               Locale.setDefault(Locale.forLanguageTag("fa-IR"));
               Region region = new Region();
               region.resize(100, 60);
               region.setBackground(new Background(new BackgroundFill(Color.RED, new CornerRadii(2.5), Insets.EMPTY)));
               ConverterParameters parameters = new ConverterParameters();
               parameters.width = 100;
               parameters.height = 60;
               parameters.allowTransformForRoot = false;
               new SVGConverter(parameters).convert(region, file);
               Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
               Element rectangle = (Element) document.getElementsByTagName("rect").item(0);
               assertEquals("100.0", rectangle.getAttribute("width"));
               assertEquals("60.0", rectangle.getAttribute("height"));
               assertEquals("2.5", rectangle.getAttribute("rx"));
               assertEquals("2.5", rectangle.getAttribute("ry"));
               assertEquals("0.0", rectangle.getAttribute("x"));
               assertEquals("0.0", rectangle.getAttribute("y"));
               SVGImage loaded = SVGLoader.load(file);
               assertEquals(100d, loaded.getLayoutBounds().getWidth(), 0.001d);
               assertEquals(60d, loaded.getLayoutBounds().getHeight(), 0.001d);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            } finally {
               Locale.setDefault(previous);
               Locale.setDefault(Locale.Category.FORMAT, previousFormat);
               Locale.setDefault(Locale.Category.DISPLAY, previousDisplay);
            }
         });
      } finally {
         file.delete();
      }
   }

   @Test
   public void omitsNoneBorderStrokesWithoutDroppingVisibleLayers() throws Exception {
      File file = File.createTempFile("none-border-strokes", ".svg");
      try {
         for (int layers = 1; layers <= 2; layers++) {
            final boolean includeVisible = layers == 2;
            JFXInvoker.getInstance().invokeBlocking(() -> {
               Region region = new Region();
               region.resize(100, 60);
               BorderStroke invisible = new BorderStroke(Color.BLACK, BorderStrokeStyle.NONE,
                  CornerRadii.EMPTY, new BorderWidths(4));
               BorderStroke visible = new BorderStroke(Color.RED, BorderStrokeStyle.SOLID,
                  CornerRadii.EMPTY, new BorderWidths(2));
               region.setBorder(includeVisible ? new Border(invisible, visible) : new Border(invisible));
               ConverterParameters parameters = new ConverterParameters();
               parameters.width = 100;
               parameters.height = 60;
               parameters.allowTransformForRoot = false;
               try {
                  new SVGConverter(parameters).convert(region, file);
               } catch (Exception ex) {
                  throw new RuntimeException(ex);
               }
            });
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            assertEquals(includeVisible ? 1 : 0, document.getElementsByTagName("rect").getLength());
            if (includeVisible) {
               Element border = (Element) document.getElementsByTagName("rect").item(0);
               assertEquals("stroke:rgb(255,0,0);stroke-width:2.0;fill:none;", border.getAttribute("style"));
            }
         }
      } finally {
         file.delete();
      }
   }

   @Test
   public void preservesFractionalBackgroundAndBorderRadii() throws Exception {
      File file = File.createTempFile("fractional-corner-radii", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = new Region();
            region.resize(100, 60);
            CornerRadii radii = new CornerRadii(3.3);
            region.setBackground(new Background(new BackgroundFill(Color.GREEN, radii, Insets.EMPTY)));
            region.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID,
               radii, new BorderWidths(2))));
            ConverterParameters parameters = new ConverterParameters();
            parameters.width = 100;
            parameters.height = 60;
            parameters.allowTransformForRoot = false;
            try {
               new SVGConverter(parameters).convert(region, file);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
         Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
         assertEquals(2, document.getElementsByTagName("rect").getLength());
         Element background = (Element) document.getElementsByTagName("rect").item(0);
         Element border = (Element) document.getElementsByTagName("rect").item(1);
         assertEquals("3.3", background.getAttribute("rx"));
         assertEquals("3.3", background.getAttribute("ry"));
         assertEquals("3.3", border.getAttribute("rx"));
         assertEquals("3.3", border.getAttribute("ry"));
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsMatchingBackgroundAndBorderRadii() throws Exception {
      File file = File.createTempFile("rounded-region-border", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = new Region();
            region.resize(100, 60);
            CornerRadii radii = new CornerRadii(8);
            region.setBackground(new Background(new BackgroundFill(Color.GREEN, radii, Insets.EMPTY)));
            region.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID,
               radii, new BorderWidths(2))));
            ConverterParameters parameters = new ConverterParameters();
            parameters.width = 100;
            parameters.height = 60;
            parameters.allowTransformForRoot = false;
            try {
               new SVGConverter(parameters).convert(region, file);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
         Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
         assertEquals("Both background and border must be exported", 2, document.getElementsByTagName("rect").getLength());
         Element background = (Element) document.getElementsByTagName("rect").item(0);
         assertEquals("100.0", background.getAttribute("width"));
         assertEquals("60.0", background.getAttribute("height"));
         assertEquals("8.0", background.getAttribute("rx"));
         assertEquals("8.0", background.getAttribute("ry"));
         Element border = (Element) document.getElementsByTagName("rect").item(1);
         assertEquals("1.0", border.getAttribute("x"));
         assertEquals("1.0", border.getAttribute("y"));
         assertEquals("98.0", border.getAttribute("width"));
         assertEquals("58.0", border.getAttribute("height"));
         assertEquals("8.0", border.getAttribute("rx"));
         assertEquals("8.0", border.getAttribute("ry"));
         assertEquals("stroke:rgb(0,0,0);stroke-width:2.0;fill:none;", border.getAttribute("style"));
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsBorderStrokeAlignments() throws Exception {
      StrokeType[] types = {StrokeType.INSIDE, StrokeType.CENTERED, StrokeType.OUTSIDE};
      String[][] expected = {{"2.0", "2.0", "96.0", "56.0", "8.0"},
         {"0.0", "0.0", "100.0", "60.0", "8.0"},
         {"-2.0", "-2.0", "104.0", "64.0", "8.0"}};
      for (int i = 0; i < types.length; i++) {
         BorderStrokeStyle style = new BorderStrokeStyle(types[i], StrokeLineJoin.MITER,
            StrokeLineCap.BUTT, 10, 0, java.util.Collections.emptyList());
         Element border = exportBorder(100, 60, style, 8, Insets.EMPTY);
         assertBorderGeometry(border, expected[i]);
      }
   }

   @Test
   public void exportsFractionalBorderSizesAndInsets() throws Exception {
      Element positive = exportBorder(100.5, 60.5, BorderStrokeStyle.SOLID, 8,
         new Insets(2.5, 5, 11, 7.5));
      assertBorderGeometry(positive, new String[]{"9.5", "4.5", "84.0", "43.0", "8.0"});
      Element negative = exportBorder(100.5, 60.5, BorderStrokeStyle.SOLID, 1,
         new Insets(-2, -5, -4, -3));
      assertBorderGeometry(negative, new String[]{"-1.0", "0.0", "104.5", "62.5", "1.0"});
   }

   @Test
   public void insideBorderRoundTripKeepsBoundsAndVisibleWidth() throws Exception {
      File file = File.createTempFile("inside-border-round-trip", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = new Region();
            region.resize(100, 60);
            region.setBackground(new Background(new BackgroundFill(Color.GREEN, CornerRadii.EMPTY, Insets.EMPTY)));
            region.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID,
               CornerRadii.EMPTY, new BorderWidths(4))));
            ConverterParameters parameters = new ConverterParameters();
            parameters.width = 100;
            parameters.height = 60;
            parameters.allowTransformForRoot = false;
            try {
               new SVGConverter(parameters).convert(region, file);
               SVGImage loaded = SVGLoader.load(file);
               assertEquals(100d, loaded.getLayoutBounds().getWidth(), 0.001d);
               assertEquals(60d, loaded.getLayoutBounds().getHeight(), 0.001d);
               WritableImage original = region.snapshot(null, null);
               WritableImage exported = loaded.snapshot(new javafx.scene.SnapshotParameters(), null);
               assertEquals(100d, exported.getWidth(), 0d);
               assertEquals(60d, exported.getHeight(), 0d);
               int[] columns = {0, 1, 2, 3, 4, 95, 96, 97, 98, 99};
               for (int x : columns) {
                  Color expected = x < 4 || x >= 96 ? Color.BLACK : Color.GREEN;
                  assertEquals("JavaFX column " + x, expected, original.getPixelReader().getColor(x, 30));
                  assertEquals("SVG column " + x, expected, exported.getPixelReader().getColor(x, 30));
               }
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
      } finally {
         file.delete();
      }
   }

   private static void assertBorderGeometry(Element border, String[] expected) {
      String[] attributes = {"x", "y", "width", "height", "rx"};
      for (int i = 0; i < attributes.length; i++) {
         assertEquals(attributes[i], expected[i], border.getAttribute(attributes[i]));
      }
      assertEquals("ry", expected[4], border.getAttribute("ry"));
      assertEquals("stroke:rgb(0,0,0);stroke-width:4.0;fill:none;", border.getAttribute("style"));
   }

   private static Element exportBorder(double width, double height, BorderStrokeStyle style,
      double radius, Insets insets) throws Exception {
      File file = File.createTempFile("border-geometry", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = new Region();
            region.resize(width, height);
            region.setBorder(new Border(new BorderStroke(Color.BLACK, style,
               new CornerRadii(radius), new BorderWidths(4), insets)));
            ConverterParameters parameters = new ConverterParameters();
            parameters.width = 120;
            parameters.height = 80;
            parameters.allowTransformForRoot = false;
            try {
               new SVGConverter(parameters).convert(region, file);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
         Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
         assertEquals(1, document.getElementsByTagName("rect").getLength());
         return (Element) document.getElementsByTagName("rect").item(0);
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsNegativeBackgroundInsets() throws Exception {
      File file = File.createTempFile("negative-background-insets", ".svg");
      Insets[] insets = {new Insets(0, 0, -1, 0), new Insets(-2, -5, -4, -3)};
      String[][] expected = {{"0.0", "0.0", "100.0", "61.0"}, {"-3.0", "-2.0", "108.0", "66.0"}};
      try {
         for (int i = 0; i < insets.length; i++) {
            final Insets input = insets[i];
            JFXInvoker.getInstance().invokeBlocking(() -> {
               Region region = new Region();
               region.resize(100, 60);
               region.setBackground(new Background(new BackgroundFill(Color.RED, CornerRadii.EMPTY, input)));
               ConverterParameters parameters = new ConverterParameters();
               parameters.width = 120;
               parameters.height = 80;
               parameters.allowTransformForRoot = false;
               try {
                  new SVGConverter(parameters).convert(region, file);
               } catch (Exception ex) {
                  throw new RuntimeException(ex);
               }
            });
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            assertEquals(1, document.getElementsByTagName("rect").getLength());
            Element rectangle = (Element) document.getElementsByTagName("rect").item(0);
            assertEquals(expected[i][0], rectangle.getAttribute("x"));
            assertEquals(expected[i][1], rectangle.getAttribute("y"));
            assertEquals(expected[i][2], rectangle.getAttribute("width"));
            assertEquals(expected[i][3], rectangle.getAttribute("height"));
         }
      } finally {
         file.delete();
      }
   }

   @Test
   public void exportsAsymmetricBackgroundGeometry() throws Exception {
      File file = File.createTempFile("background-insets", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Region region = new Region();
            region.resize(100, 80);
            region.setBackground(new Background(new BackgroundFill(Color.RED,
               new CornerRadii(4), new Insets(2.5, 5, 11, 7.5))));
            ConverterParameters parameters = new ConverterParameters();
            parameters.width = 100;
            parameters.height = 80;
            parameters.allowTransformForRoot = false;
            try {
               new SVGConverter(parameters).convert(region, file);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
         Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
         assertEquals(1, document.getElementsByTagName("rect").getLength());
         Element rectangle = (Element) document.getElementsByTagName("rect").item(0);
         assertEquals("7.5", rectangle.getAttribute("x"));
         assertEquals("2.5", rectangle.getAttribute("y"));
         assertEquals("87.5", rectangle.getAttribute("width"));
         assertEquals("66.5", rectangle.getAttribute("height"));
         assertEquals("4.0", rectangle.getAttribute("rx"));
         assertEquals("4.0", rectangle.getAttribute("ry"));
         assertEquals("rgb(255,0,0)", rectangle.getAttribute("fill"));
      } finally {
         file.delete();
      }
   }

   @Test
   public void nullConstructorParametersUseDefaults() throws Exception {
      File first = File.createTempFile("default-parameters", ".svg");
      File second = File.createTempFile("null-parameters", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            try {
               new SVGConverter().convert(new Rectangle(10, 10), first);
               new SVGConverter(null).convert(new Rectangle(10, 10), second);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
         assertArrayEquals(java.nio.file.Files.readAllBytes(first.toPath()), java.nio.file.Files.readAllBytes(second.toPath()));
      } finally {
         first.delete();
         second.delete();
      }
   }

   @Test
   public void honorsConstructorParameters() throws Exception {
      File file = File.createTempFile("converter-parameters", ".svg");
      try {
         for (boolean allowTransform : new boolean[] {false, true}) {
            ConverterParameters parameters = new ConverterParameters();
            parameters.width = 120;
            parameters.height = 80;
            parameters.allowTransformForRoot = allowTransform;
            JFXInvoker.getInstance().invokeBlocking(() -> {
               Rectangle rectangle = new Rectangle(20, 30);
               rectangle.setTranslateX(12);
               rectangle.setTranslateY(7);
               try {
                  new SVGConverter(parameters).convert(rectangle, file);
               } catch (Exception ex) {
                  throw new RuntimeException(ex);
               }
            });
            Element svg = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getDocumentElement();
            assertEquals(120d, Double.parseDouble(svg.getAttribute("width")), 0.001d);
            assertEquals(80d, Double.parseDouble(svg.getAttribute("height")), 0.001d);
            assertEquals(allowTransform ? "translate(12.0 7.0)" : "", svg.getAttribute("transform"));
         }
      } finally {
         file.delete();
      }
   }

   @Test
   public void preservesLinkageErrorsFromTheFxThread() throws Exception {
      Error[] errors = {
         new NoSuchMethodError("missing.method()"),
         new NoClassDefFoundError("missing/Class")
      };
      for (Error error : errors) {
         Error actual = null;
         try {
            JFXInvoker.getInstance().invokeBlocking(() -> { throw error; });
         } catch (Error caught) {
            actual = caught;
         }
         assertNotNull("Expected the original linkage error", actual);
         assertSame("The error identifying the missing API must be preserved", error, actual);
      }
   }

   @Test
   public void preservesExceptionsFromTheFxThread() throws Exception {
      RuntimeException exception = new IllegalStateException("converter failed");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> { throw exception; });
         fail("Expected the original exception");
      } catch (Exception actual) {
         assertSame(exception, actual);
      }
   }

   @Test
   public void convertsShapesAndTextAndLoadsTheResult() throws Exception {
      File file = File.createTempFile("java8-compatibility", ".svg");
      try {
         JFXInvoker.getInstance().invokeBlocking(() -> {
            Rectangle rectangle = new Rectangle(10, 10, 20, 30);
            rectangle.setFill(Color.GREEN);
            rectangle.setStroke(Color.RED);
            Text text = new Text(10, 60, "Java 8 compatibility");
            Group group = new Group(rectangle, text);
            try {
               new SVGConverter().convert(group, file);
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });

         Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
         assertEquals("svg", document.getDocumentElement().getTagName());
         assertEquals(1, document.getElementsByTagName("rect").getLength());
         Element rectangle = (Element) document.getElementsByTagName("rect").item(0);
         assertEquals(20d, Double.parseDouble(rectangle.getAttribute("width")), 0.001d);
         assertEquals(30d, Double.parseDouble(rectangle.getAttribute("height")), 0.001d);
         assertEquals(1, document.getElementsByTagName("text").getLength());
         assertEquals("Java 8 compatibility", document.getElementsByTagName("text").item(0).getTextContent());
         assertNotNull("The exported SVG should load on the same runtime", SVGLoader.load(file));
      } finally {
         file.delete();
      }
   }
}
