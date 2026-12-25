package org.girod.javafx.tosvg;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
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
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;
import javax.xml.parsers.DocumentBuilderFactory;
import org.girod.javafx.svgimage.SVGLoader;
import org.girod.javafx.svgimage.fromjfx.ConverterParameters;
import org.girod.javafx.svgimage.fromjfx.tosvg.SVGConverter;
import org.girod.javafx.svgimage.fromjfx.tosvg.converters.GradientConstructor;
import org.girod.javafx.svgimage.fromjfx.tosvg.xml.XMLNode;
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
      assertEquals("0.73", exported.getAttribute("stroke-opacity"));
      assertFalse(exported.hasAttribute("opacity"));
   }

   @Test
   public void exportsPolylineAlphaOnce() throws Exception {
      Polyline polyline = new Polyline(5, 5, 40, 5, 40, 30);
      polyline.setStroke(STROKE);
      Element exported = export(polyline, "polyline", 0);
      assertEquals("rgb(20,60,180)", exported.getAttribute("stroke"));
      assertEquals("0.73", exported.getAttribute("stroke-opacity"));
      assertFalse(exported.hasAttribute("opacity"));
   }

   @Test
   public void exportsTextAlphaOnce() throws Exception {
      Text text = new Text(10, 20, "Hello");
      text.setFill(FILL);
      Element exported = export(text, "text", 0);
      assertEquals("rgb(200,40,40)", exported.getAttribute("fill"));
      assertEquals("0.25", exported.getAttribute("fill-opacity"));
      assertFalse(exported.hasAttribute("opacity"));
   }

   @Test
   public void exportsCircleAlphaOnce() throws Exception {
      Circle circle = new Circle(20, 20, 10);
      circle.setFill(FILL);
      circle.setStroke(STROKE);
      Element exported = export(circle, "circle", 0);
      assertEquals("rgb(200,40,40)", exported.getAttribute("fill"));
      assertEquals("0.25", exported.getAttribute("fill-opacity"));
      assertEquals("rgb(20,60,180)", exported.getAttribute("stroke"));
      assertEquals("0.73", exported.getAttribute("stroke-opacity"));
      assertFalse(exported.hasAttribute("opacity"));
   }

   @Test
   public void exportsEllipseAlphaOnce() throws Exception {
      Ellipse ellipse = new Ellipse(20, 20, 12, 8);
      ellipse.setFill(FILL);
      ellipse.setStroke(STROKE);
      Element exported = export(ellipse, "ellipse", 0);
      assertEquals("rgb(200,40,40)", exported.getAttribute("fill"));
      assertEquals("0.25", exported.getAttribute("fill-opacity"));
      assertEquals("rgb(20,60,180)", exported.getAttribute("stroke"));
      assertEquals("0.73", exported.getAttribute("stroke-opacity"));
      assertFalse(exported.hasAttribute("opacity"));
   }

   @Test
   public void exportsPathAlphaOnce() throws Exception {
      Path path = new Path();
      path.getElements().add(new MoveTo(0, 0));
      path.getElements().add(new LineTo(10, 0));
      path.getElements().add(new LineTo(10, 10));
      path.getElements().add(new ClosePath());
      path.setFill(FILL);
      path.setStroke(STROKE);
      Element exported = export(path, "path", 0);
      assertEquals("rgb(200,40,40)", exported.getAttribute("fill"));
      assertEquals("0.25", exported.getAttribute("fill-opacity"));
      assertEquals("rgb(20,60,180)", exported.getAttribute("stroke"));
      assertEquals("0.73", exported.getAttribute("stroke-opacity"));
      assertFalse(exported.hasAttribute("opacity"));
   }

   @Test
   public void exportsSvgPathAlphaOnce() throws Exception {
      SVGPath svgPath = new SVGPath();
      svgPath.setContent("M0 0 L10 0 L10 10 Z");
      svgPath.setFill(FILL);
      svgPath.setStroke(STROKE);
      Element exported = export(svgPath, "path", 0);
      assertEquals("M0 0 L10 0 L10 10 Z", exported.getAttribute("d"));
      assertEquals("rgb(200,40,40)", exported.getAttribute("fill"));
      assertEquals("0.25", exported.getAttribute("fill-opacity"));
      assertEquals("rgb(20,60,180)", exported.getAttribute("stroke"));
      assertEquals("0.73", exported.getAttribute("stroke-opacity"));
      assertFalse(exported.hasAttribute("opacity"));
   }

   @Test
   public void exportsArcAlphaOnce() throws Exception {
      Arc arc = new Arc(10, 10, 8, 6, 0, 90);
      arc.setFill(FILL);
      arc.setStroke(STROKE);
      Element exported = export(arc, "path", 0);
      assertEquals("rgb(200,40,40)", exported.getAttribute("fill"));
      assertEquals("0.25", exported.getAttribute("fill-opacity"));
      assertEquals("rgb(20,60,180)", exported.getAttribute("stroke"));
      assertEquals("0.73", exported.getAttribute("stroke-opacity"));
      assertFalse(exported.hasAttribute("opacity"));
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
   public void exportsRegionShapeFillPathAlphaOnce() throws Exception {
      Region region = new Region();
      region.resize(100, 60);
      SVGPath shape = new SVGPath();
      shape.setContent("M0 0 L100 0 L100 60 L0 60 Z");
      region.shapeProperty().set(shape);
      region.setScaleShape(true);
      region.setBackground(new Background(new BackgroundFill(FILL, CornerRadii.EMPTY, Insets.EMPTY)));
      Element path = export(region, "path", 0);
      assertEquals("rgb(200,40,40)", path.getAttribute("fill"));
      assertEquals("0.25", path.getAttribute("fill-opacity"));
   }

   @Test
   public void omitsRedundantOpacityForNearlyOpaquePaints() throws Exception {
      Rectangle rectangle = new Rectangle(10, 10, 40, 30);
      rectangle.setFill(Color.rgb(1, 2, 3, 0.996));
      rectangle.setStroke(Color.rgb(4, 5, 6, 0.997));
      Element rect = export(rectangle, "rect", 0);
      assertEquals("rgb(1,2,3)", rect.getAttribute("fill"));
      assertFalse(rect.hasAttribute("fill-opacity"));
      assertEquals("rgb(4,5,6)", rect.getAttribute("stroke"));
      assertFalse(rect.hasAttribute("stroke-opacity"));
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
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<rect width=\"10\" height=\"10\" stroke=\"rgb(0,0,0)\" stroke-opacity=\"0.5\"/></svg>", node -> {
            Shape shape = (Shape) node;
            assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderAppliesFillOpacityAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<rect width=\"10\" height=\"10\" fill=\"rgb(0,0,0)\" fill-opacity=\"0.5\"/></svg>", node -> {
            Shape shape = (Shape) node;
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderStyleOverridesStrokeOpacityAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<rect width=\"10\" height=\"10\" stroke=\"rgb(0,0,0)\" stroke-opacity=\"0.8\""
         + " style=\"stroke-opacity:0.5\"/></svg>", node -> {
            Shape shape = (Shape) node;
            assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderStyleOverridesFillOpacityAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<rect width=\"10\" height=\"10\" fill=\"rgb(0,0,0)\" fill-opacity=\"0.8\""
         + " style=\"fill-opacity:0.5\"/></svg>", node -> {
            Shape shape = (Shape) node;
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderClassRuleOverridesOpacityAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<style>.cls { stroke-opacity: 0.5; }</style>"
         + "<rect class=\"cls\" width=\"10\" height=\"10\" stroke=\"rgb(0,0,0)\" stroke-opacity=\"0.8\"/></svg>", node -> {
            Shape shape = (Shape) node;
            assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderInheritsStrokeOpacityFromGroup() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g stroke=\"rgb(0,0,0)\" stroke-opacity=\"0.5\"><rect width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderInheritsFillOpacityFromGroup() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g fill=\"rgb(0,0,0)\" fill-opacity=\"0.5\"><rect width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderOwnOpacityAttributeBeatsInherited() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g stroke=\"rgb(0,0,0)\" stroke-opacity=\"0.5\">"
         + "<rect width=\"10\" height=\"10\" stroke=\"rgb(255,0,0)\" stroke-opacity=\"0.8\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            Color stroke = (Color) shape.getStroke();
            assertEquals(1.0, stroke.getRed(), 0.01);
            assertEquals(0.8, stroke.getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderInheritsStrokeOpacityFromNestedGroup() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g stroke-opacity=\"0.5\"><g><rect stroke=\"rgb(0,0,0)\" width=\"10\" height=\"10\"/></g></g></svg>",
         node -> {
            Shape shape = shapeAt((Group) node, 2);
            assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderInheritsFillOpacityFromNestedGroup() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g fill-opacity=\"0.5\"><g><rect fill=\"rgb(0,0,0)\" width=\"10\" height=\"10\"/></g></g></svg>",
         node -> {
            Shape shape = shapeAt((Group) node, 2);
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderNestedOwnOpacityAttributeBeatsInherited() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g stroke-opacity=\"0.5\"><g><rect stroke=\"rgb(255,0,0)\" stroke-opacity=\"0.8\""
         + " width=\"10\" height=\"10\"/></g></g></svg>", node -> {
            Shape shape = shapeAt((Group) node, 2);
            Color stroke = (Color) shape.getStroke();
            assertEquals(1.0, stroke.getRed(), 0.01);
            assertEquals(0.8, stroke.getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderAncestorClassRuleDoesNotOverrideOwnOpacityAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<style>.c { fill-opacity: 0.8; }</style>"
         + "<g class=\"c\"><rect fill=\"rgb(0,0,0)\" fill-opacity=\"0.5\""
         + " width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderParentStyleDoesNotOverrideOwnOpacityAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g style=\"stroke-opacity:0.8\"><rect stroke=\"rgb(0,0,0)\" stroke-opacity=\"0.5\""
         + " width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderResolvesOpacityThroughParentStyle() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g stroke-opacity=\"0.5\"><g style=\"stroke-opacity:0.8\">"
         + "<rect stroke=\"rgb(0,0,0)\" width=\"10\" height=\"10\"/></g></g></svg>", node -> {
            Shape shape = shapeAt((Group) node, 2);
            assertEquals(0.8, ((Color) shape.getStroke()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderInheritKeywordTakesParentValue() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g fill-opacity=\"0.5\"><g fill-opacity=\"inherit\">"
         + "<rect fill=\"rgb(0,0,0)\" width=\"10\" height=\"10\"/></g></g></svg>", node -> {
            Shape shape = shapeAt((Group) node, 2);
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderInheritsFillOpacityFromClassRule() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<style>.c { fill-opacity: 0.8; }</style>"
         + "<g class=\"c\"><rect fill=\"rgb(0,0,0)\" width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.8, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderInheritsFillOpacityFromStyle() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g style=\"fill-opacity:0.8\"><rect fill=\"rgb(0,0,0)\" width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.8, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderNoneFillFromClassRuleBeatsAncestorAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<style>.c { fill: none; }</style>"
         + "<g class=\"c\" fill=\"red\"><rect width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertNull(shape.getFill());
         });
   }

   @Test
   public void loaderNoneFillFromClassRuleOnNestedGroup() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<style>.c { fill: none; }</style>"
         + "<g fill=\"red\"><g class=\"c\"><rect width=\"10\" height=\"10\"/></g></g></svg>", node -> {
            Shape shape = shapeAt((Group) node, 2);
            assertNull(shape.getFill());
         });
   }

   @Test
   public void loaderNoneStrokeFromClassRuleOnNestedGroup() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<style>.o { stroke: none; }</style>"
         + "<g stroke=\"black\"><g class=\"o\"><rect width=\"10\" height=\"10\"/></g></g></svg>", node -> {
            Shape shape = shapeAt((Group) node, 2);
            assertNull(shape.getStroke());
         });
   }

   @Test
   public void loaderInheritInOwnStyleTakesParentFill() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g fill=\"red\"><rect style=\"fill:inherit\" width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            Color fill = (Color) shape.getFill();
            assertEquals(1.0, fill.getRed(), 0.01);
            assertEquals(0.0, fill.getGreen(), 0.01);
            assertEquals(0.0, fill.getBlue(), 0.01);
         });
   }

   @Test
   public void loaderInheritInOwnStyleTakesParentFillOpacity() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g fill-opacity=\"0.5\"><rect fill=\"black\" style=\"fill-opacity:inherit\""
         + " width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritFillBeatsClassRule() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<style>.c { fill: #0000ff; }</style>"
         + "<g fill=\"red\"><rect class=\"c\" style=\"fill:inherit\" width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            Color fill = (Color) shape.getFill();
            assertEquals(1.0, fill.getRed(), 0.01);
            assertEquals(0.0, fill.getGreen(), 0.01);
            assertEquals(0.0, fill.getBlue(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritFillBeatsOwnAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g fill=\"red\"><rect fill=\"#0000ff\" style=\"fill:inherit\" width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            Color fill = (Color) shape.getFill();
            assertEquals(1.0, fill.getRed(), 0.01);
            assertEquals(0.0, fill.getGreen(), 0.01);
            assertEquals(0.0, fill.getBlue(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritFillResolvesThroughNestedGroup() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g fill=\"red\"><g fill=\"#0000ff\" style=\"fill:inherit\">"
         + "<rect width=\"10\" height=\"10\"/></g></g></svg>", node -> {
            Shape shape = shapeAt((Group) node, 2);
            Color fill = (Color) shape.getFill();
            assertEquals(1.0, fill.getRed(), 0.01);
            assertEquals(0.0, fill.getGreen(), 0.01);
            assertEquals(0.0, fill.getBlue(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritFillOpacityBeatsOwnAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g fill-opacity=\"0.5\"><rect fill=\"black\" fill-opacity=\"0.8\" style=\"fill-opacity:inherit\""
         + " width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritFillOpacityBeatsClassRule() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<style>.c { fill-opacity: 0.8; }</style>"
         + "<g fill-opacity=\"0.5\"><rect class=\"c\" fill=\"black\" style=\"fill-opacity:inherit\""
         + " width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritStrokeWidthBeatsOwnAttribute() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g stroke-width=\"3\"><rect stroke=\"black\" stroke-width=\"1\" style=\"stroke-width:inherit\""
         + " width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(3.0, shape.getStrokeWidth(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritFillWithoutAncestorValueUsesDefault() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g><rect fill=\"#0000ff\" style=\"fill:inherit\" width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            Color fill = (Color) shape.getFill();
            assertEquals(0.0, fill.getRed(), 0.01);
            assertEquals(0.0, fill.getGreen(), 0.01);
            assertEquals(0.0, fill.getBlue(), 0.01);
            assertEquals(1.0, fill.getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritFillUnderSvgRootUsesDefault() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<rect fill=\"#0000ff\" style=\"fill:inherit\" width=\"10\" height=\"10\"/></svg>", node -> {
            assertTrue(node instanceof Shape);
            Color fill = (Color) ((Shape) node).getFill();
            assertEquals(0.0, fill.getRed(), 0.01);
            assertEquals(0.0, fill.getGreen(), 0.01);
            assertEquals(0.0, fill.getBlue(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritFillOpacityWithoutAncestorValueUsesDefault() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g><rect fill=\"black\" fill-opacity=\"0.5\" style=\"fill-opacity:inherit\""
         + " width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(1.0, ((Color) shape.getFill()).getOpacity(), 0.01);
         });
   }

   @Test
   public void loaderStyleInheritStrokeWidthWithoutAncestorValueUsesDefault() throws Exception {
      assertLoaderShape("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"20\" height=\"20\">"
         + "<g><rect stroke=\"black\" stroke-width=\"4\" style=\"stroke-width:inherit\""
         + " width=\"10\" height=\"10\"/></g></svg>", node -> {
            Shape shape = firstShape((Group) node);
            assertEquals(1.0, shape.getStrokeWidth(), 0.01);
         });
   }

   @Test
   public void exportsLinearGradientStopsAsOpaqueColorWithOpacity() throws Exception {
      Rectangle rectangle = new Rectangle(10, 10, 40, 30);
      rectangle.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
         new Stop(0, FILL), new Stop(1, Color.BLUE)));
      Element stop = export(rectangle, "stop", 0);
      assertEquals("rgb(200,40,40)", stop.getAttribute("stop-color"));
      assertEquals("0.25", stop.getAttribute("stop-opacity"));
      Element opaqueStop = export(rectangle, "stop", 1);
      assertEquals("rgb(0,0,255)", opaqueStop.getAttribute("stop-color"));
      assertFalse(opaqueStop.hasAttribute("stop-opacity"));
   }

   @Test
   public void exportsRadialGradientStopsAsOpaqueColorWithOpacity() throws Exception {
      Rectangle rectangle = new Rectangle(10, 10, 40, 30);
      rectangle.setFill(new RadialGradient(0.5, 0.5, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
         new Stop(0, FILL), new Stop(1, Color.BLUE)));
      Element stop = export(rectangle, "stop", 0);
      assertEquals("rgb(200,40,40)", stop.getAttribute("stop-color"));
      assertEquals("0.25", stop.getAttribute("stop-opacity"));
      Element opaqueStop = export(rectangle, "stop", 1);
      assertEquals("rgb(0,0,255)", opaqueStop.getAttribute("stop-color"));
      assertFalse(opaqueStop.hasAttribute("stop-opacity"));
   }

   @Test
   public void exportsDisabledGradientStopsWithStopOpacity() {
      LinearGradient gradient = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
         new Stop(0, FILL), new Stop(1, Color.BLUE));
      XMLNode gradientNode = new GradientConstructor().createGradient(gradient, true, 40);
      XMLNode stop = gradientNode.getChildren().get(0);
      assertEquals("rgb(200,40,40)", stop.getAttributeValue("stop-color"));
      assertEquals("0.40", stop.getAttributeValue("stop-opacity"));
      // the disabled gray scale replaces the opacity of every stop, as before
      XMLNode opaqueStop = gradientNode.getChildren().get(1);
      assertEquals("rgb(0,0,255)", opaqueStop.getAttributeValue("stop-color"));
      assertEquals("0.40", opaqueStop.getAttributeValue("stop-opacity"));
   }

   @Test
   @SuppressWarnings("deprecation")
   public void convertsDisabledAwareColors() {
      assertEquals("rgba(200,40,40,0.25)", Utilities.convertColor(FILL, false, 0));
      assertEquals("rgb(200,40,40)", Utilities.convertOpaqueColor(FILL));
      assertEquals("rgb(0,0,0)", Utilities.convertOpaqueColor(Color.TRANSPARENT));
   }

   @Test
   public void formatsOpacityWithTwoDecimals() {
      assertEquals("0.73", Utilities.formatOpacity(STROKE));
      assertEquals("1.00", Utilities.formatOpacity(0.996));
      assertEquals("0.00", Utilities.formatOpacity(0.004));
   }

   private static Region translucentRegion() {
      Region region = new Region();
      region.resize(100, 60);
      region.setBackground(new Background(new BackgroundFill(FILL, CornerRadii.EMPTY, new Insets(4))));
      region.setBorder(new Border(new BorderStroke(STROKE, BorderStrokeStyle.SOLID, CornerRadii.EMPTY,
         new BorderWidths(4))));
      return region;
   }

   private static Shape firstShape(Group group) {
      return shapeAt(group, 1);
   }

   private static Shape shapeAt(Group group, int depth) {
      Node node = group;
      for (int i = 0; i < depth; i++) {
         node = ((Group) node).getChildrenUnmodifiable().get(0);
      }
      assertTrue(node instanceof Shape);
      return (Shape) node;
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
         Element element = (Element) DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            .getElementsByTagName(tag).item(index);
         assertNotNull("No <" + tag + "> element at index " + index + " in the exported SVG", element);
         return element;
      } finally {
         file.delete();
      }
   }

   private static void assertLoaderShape(String svg, ShapeAssertion assertion) throws Exception {
      File file = File.createTempFile("alpha-loader", ".svg");
      try {
         Files.write(file.toPath(), svg.getBytes(StandardCharsets.UTF_8));
         JFXInvoker.getInstance().invokeBlocking(() -> {
            try {
               assertion.accept(SVGLoader.load(file).getChildren().get(0));
            } catch (Exception ex) {
               throw new RuntimeException(ex);
            }
         });
      } finally {
         file.delete();
      }
   }

   private interface ShapeAssertion {
      void accept(Node node) throws Exception;
   }
}