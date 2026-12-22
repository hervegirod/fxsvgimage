package org.girod.javafx.compat;

import java.io.File;
import javafx.scene.Group;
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
import javafx.scene.text.Text;
import javax.xml.parsers.DocumentBuilderFactory;
import org.girod.javafx.svgimage.SVGLoader;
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
         for (int i = 0; i < 2; i++) {
            Element rectangle = (Element) document.getElementsByTagName("rect").item(i);
            assertEquals("100.0", rectangle.getAttribute("width"));
            assertEquals("60.0", rectangle.getAttribute("height"));
            assertEquals("8.0", rectangle.getAttribute("rx"));
            assertEquals("8.0", rectangle.getAttribute("ry"));
         }
         Element border = (Element) document.getElementsByTagName("rect").item(1);
         assertEquals("stroke:rgb(0,0,0);stroke-width:2.0;fill:none;", border.getAttribute("style"));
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
