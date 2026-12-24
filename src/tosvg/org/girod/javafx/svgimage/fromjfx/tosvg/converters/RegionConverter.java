/*
Copyright (c) 2022, 2026 Hervé Girod
All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

1. Redistributions of source code must retain the above copyright notice, this
   list of conditions and the following disclaimer.

2. Redistributions in binary form must reproduce the above copyright notice,
   this list of conditions and the following disclaimer in the documentation
   and/or other materials provided with the distribution.

3. Neither the name of the copyright holder nor the names of its
   contributors may be used to endorse or promote products derived from
   this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

Alternatively if you have any questions about this project, you can visit
the project website at the project page on https://github.com/hervegirod/fxsvgimage
 */
package org.girod.javafx.svgimage.fromjfx.tosvg.converters;

import java.net.URL;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.ImagePattern;
import javafx.scene.paint.Paint;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeType;
import javafx.scene.transform.Scale;
import org.girod.javafx.svgimage.fromjfx.css.StyleConverter;
import org.girod.javafx.svgimage.fromjfx.css.StyleResult;
import org.girod.javafx.svgimage.fromjfx.utils.Utilities;
import org.girod.javafx.svgimage.fromjfx.tosvg.wrappers.BackgroundWrapper;
import org.girod.javafx.svgimage.fromjfx.tosvg.wrappers.BorderWrapper;
import org.girod.javafx.svgimage.fromjfx.tosvg.xml.XMLNode;

/**
 * A converter which converts Regions.
 *
 * @version 1.9.2
 */
public class RegionConverter extends AbstractSVGConverter {
   /**
    * The region being converted.
    */
   protected Region region = null;

   /**
    * Constructor.
    *
    * @param delegate the SVGConverterDelegate
    * @param region the Region
    * @param xmlParent the parent node
    */
   public RegionConverter(SVGConverterDelegate delegate, Region region, XMLNode xmlParent) {
      super(delegate, region, xmlParent);
      this.region = region;
   }

   /**
    * Return the converter Region Node.
    *
    * @return the converter Region Node
    */
   @Override
   public Parent getParent() {
      return region;
   }

   @Override
   public StyleResult applyStyle(XMLNode node, Map<String, String> parentProperties, String style) {
      if (style != null) {
         if (!style.isEmpty()) {
            StyleResult styleResult = StyleConverter.convertStyle(region, parentProperties, style);
            if (styleResult != null) {
               node.addAttribute("style", styleResult.style);
               return styleResult;
            }
         }
      }
      return new StyleResult();
   }

   /**
    * Return the SVGPath associated with the Region (may be null). Correspond to the "-fx-shape" CSS property.
    *
    * @return the SVGPath associated with the Region
    */
   private SVGPath getSVGPath() {
      if (allProperties.containsKey(SHAPE)) {
         return (SVGPath) allProperties.get(SHAPE);
      } else {
         return null;
      }
   }

   /**
    * Return the Region Background associated with the Region (may be null). Correspond to the "-fx-region-background" CSS property.
    *
    * @return the Region Background associated with the Region
    * @see org.jfxconverter.utils.CSSProperties#REGION_BACKGROUND
    */
   private List<BackgroundWrapper> getRegionBackground() {
      double opacity = this.getOpacity();
      if (allProperties.containsKey(REGION_BACKGROUND)) {
         Background background = (Background) allProperties.get(REGION_BACKGROUND);
         List<BackgroundWrapper> awtPaints = Utilities.getPaintList(region, background, this, opacity);
         return awtPaints;
      } else if (region.getBackground() != null) {
         List<BackgroundWrapper> awtPaints = Utilities.getPaintList(region, region.getBackground(), this, opacity);
         return awtPaints;
      } else {
         return null;
      }
   }

   /**
    * Return the Region Border associated with the Region (may be null). Correspond to the "-fx-region-border" CSS property.
    *
    * @return the Region Border associated with ther Region
    * @see org.jfxconverter.utils.CSSProperties#REGION_BORDER
    */
   private List<BorderWrapper> getRegionBorder() {
      if (allProperties.containsKey(REGION_BORDER)) {
         Border border = (Border) allProperties.get(REGION_BORDER);
         List<BorderWrapper> paints = Utilities.getPaintList(region, border);
         return paints;
      } else if (region.getBorder() != null) {
         List<BorderWrapper> paints = Utilities.getPaintList(region, region.getBorder());
         return paints;
      } else {
         return null;
      }
   }

   /**
    * Return true if the Region associated shape is scaled. Correspond to the "-fx-scale-shape" CSS property.
    *
    * @return true if the Region associated shape is scaled
    * @see org.jfxconverter.utils.CSSProperties#SCALE_SHAPE
    */
   private boolean isScaleShape() {
      if (allProperties.containsKey(SCALE_SHAPE)) {
         return (Boolean) allProperties.get(SCALE_SHAPE);
      } else {
         return false;
      }
   }

   /**
    * Return the Background Paint of the Region. Correspond to the "-fx-background-color" and "-fx-background-image" CSS properties.
    *
    * @return the Background Paint of the Region
    * @see org.jfxconverter.utils.CSSProperties#BACKGROUND_COLOR
    * @see org.jfxconverter.utils.CSSProperties#BACKGROUND_IMAGE
    */
   private Paint getBackground() {
      if (allProperties.containsKey(BACKGROUND_COLOR)) {
         Paint paint = (javafx.scene.paint.Paint) allProperties.get(BACKGROUND_COLOR);
         return paint;
      }
      if (allProperties.containsKey(BACKGROUND_IMAGE)) {
         URL url = (URL) allProperties.get(BACKGROUND_IMAGE);
         Image image = new Image(url.toExternalForm());
         ImagePattern pattern = new ImagePattern(image);
         return pattern;
      } else {
         return null;
      }
   }

   /**
    * Convert the Region.
    *
    * @param isDisabled true if the element is disabled
    * @return the xml node
    */
   @Override
   public XMLNode convert(boolean isDisabled) {
      SVGPath path = getSVGPath();
      boolean isScaled = isScaleShape();
      XMLNode node = new XMLNode("g");
      if (isDisabled && delegate.hasGrayScale()) {
         int grayScale = delegate.getGrayScale();
         String opacityS = String.format(java.util.Locale.US, "%.2f", (float) grayScale / 100f);
         node.addAttribute("opacity", opacityS);
      }
      convertBackground(node, path, isDisabled, isScaled);
      convertBorder(node, path, isScaled);
      xmlParent.addChild(node);
      return node;
   }

   private Scale getScale(SVGPath path, double width, double height) {
      Bounds rec = path.getBoundsInLocal();
      double scaleX = width / rec.getWidth();
      double scaleY = height / rec.getHeight();
      return new Scale(scaleX, scaleY);
   }

   /**
    * Convert the background of the Region.
    *
    * @param node the node
    * @param path the SVGPath (or null if there is no path)
    * @param isScaled true if the SVGPath is scaled
    */
   private void convertBackground(XMLNode node, SVGPath path, boolean isDisabled, boolean isScaled) {
      List<BackgroundWrapper> wrappers = getRegionBackground();
      if (wrappers != null && !wrappers.isEmpty()) {
         Iterator<BackgroundWrapper> it = wrappers.iterator();
         while (it.hasNext()) {
            BackgroundWrapper wrapper = it.next();
            if (wrapper.getPaint() == null) {
               continue;
            }
            double width = wrapper.getWidth();
            double height = wrapper.getHeight();
            if (width > 0 && height > 0) {
               if (path == null) {
                  double x = wrapper.getX();
                  double y = wrapper.getY();
                  fillRect(node, wrapper, x, y, width, height);
               } else if (isScaled) {
                  Scale scale = getScale(path, width, height);
                  fillPath(node, path, wrapper, isDisabled, scale);
               }
            }
         }
      }

      Paint paint = getBackground();
      if (paint != null) {
         fillRect(node, null, region.getLayoutX(), region.getLayoutY(), region.getPrefWidth(), region.getPrefHeight());
      }
   }

   private void fillPath(XMLNode gNode, SVGPath path, BackgroundWrapper wrapper, boolean isDisabled, Scale scale) {
      XMLNode node = new XMLNode("path");
      double x = path.getLayoutX();
      double y = path.getLayoutY();
      node.addAttribute("x", x);
      node.addAttribute("y", y);
      node.addAttribute("d", path.getContent());
      StringBuilder buf = new StringBuilder();
      Paint paint = wrapper.getPaint();
      Bounds bounds = path.getBoundsInLocal();
      addFill(node, bounds.getWidth(), bounds.getHeight(), paint, buf);
      addFilter(node, path);
      setFillOpacity(paint, node);
      String style = buf.toString();
      if (!style.isEmpty()) {
         node.addAttribute("style", style);
      }
      if (scale != null) {
         node.addAttribute("transform", Utilities.getScale(scale));
      }
      gNode.addChild(node);
   }

   private void fillRect(XMLNode gNode, BackgroundWrapper wrapper, double x, double y, double width, double height) {
      double[] radii = getMeanRadii(wrapper.getRadii(), width, height);
      double radiusX = radii[0];
      double radiusY = radii[1];
      XMLNode node = new XMLNode("rect");
      node.addAttribute("width", width);
      node.addAttribute("height", height);
      node.addAttribute("x", x);
      node.addAttribute("y", y);
      if (radiusX != 0) {
         node.addAttribute("rx", radiusX);
      }
      if (radiusY != 0) {
         node.addAttribute("ry", radiusY);
      }
      StringBuilder buf = new StringBuilder();
      Paint paint = wrapper.getPaint();
      addFill(node, width, height, paint, buf);
      addFilter(node, region);
      setFillOpacity(paint, node);
      String style = buf.toString();
      if (!style.isEmpty()) {
         node.addAttribute("style", style);
      }
      gNode.addChild(node);
   }

   /**
    * Convert the background of the Region.
    *
    * @param node the node
    * @param path the SVGPath (or null if there is no path)
    * @param isScaled true if the SVGPath is scaled
    */
   private void convertBorder(XMLNode node, SVGPath path, boolean isScaled) {
      List<BorderWrapper> bWrappers = this.getRegionBorder();
      if (bWrappers != null && !bWrappers.isEmpty()) {
         Iterator<BorderWrapper> it = bWrappers.iterator();
         while (it.hasNext()) {
            BorderWrapper wrapper = it.next();
            if (wrapper.getPaint() == null) {
               continue;
            }
            double width = region.getWidth();
            double height = region.getHeight();
            if (width > 0 && height > 0) {
               if (path == null) {
                  Insets insets = wrapper.getInsets();
                  width -= insets.getLeft() + insets.getRight();
                  height -= insets.getTop() + insets.getBottom();
                  if (width > 0 && height > 0) {
                     strokeRect(node, wrapper, insets.getLeft(), insets.getTop(), width, height);
                  }
               } else if (isScaled) {
                  Scale scale = getScale(path, width, height);
                  strokePath(node, path, wrapper, scale);
               } else {
                  strokePath(node, path, wrapper, null);
               }
            }
         }
      }
   }

   private void strokeRect(XMLNode gNode, BorderWrapper wrapper, double x, double y, double width, double height) {
      double[] radii = getMeanRadii(wrapper.getRadii(), width, height);
      StrokeType type = wrapper.getStrokeStyle() == null ? StrokeType.INSIDE : wrapper.getStrokeStyle().getType();
      double offset = type == StrokeType.INSIDE ? wrapper.getWidth() / 2
         : type == StrokeType.OUTSIDE ? -wrapper.getWidth() / 2 : 0;
      x += offset;
      y += offset;
      width -= 2 * offset;
      height -= 2 * offset;
      if (width <= 0 || height <= 0) {
         return;
      }
      double radiusX = radii[0];
      double radiusY = radii[1];
      boolean uniform = wrapper.getRadii() != null && wrapper.getRadii().isUniform();
      XMLNode node;
      if (uniform && !isUniformForJavaFx(radiusX, radiusY)) {
         node = new XMLNode("path");
         node.addAttribute("d", getEllipticalCornersPath(x, y, width, height, radiusX, radiusY));
      } else {
         // JavaFX renders uniform border corners as circles, capped to the centerline rectangle.
         if (uniform) {
            radiusX = Math.min(radiusX, Math.min(width, height) / 2);
            radiusY = radiusX;
         }
         node = new XMLNode("rect");
         node.addAttribute("width", width);
         node.addAttribute("height", height);
         node.addAttribute("x", x);
         node.addAttribute("y", y);
         if (wrapper.hasRadii()) {
            node.addAttribute("rx", radiusX);
            node.addAttribute("ry", radiusY);
         }
      }
      StringBuilder buf = new StringBuilder();
      Paint paint = wrapper.getPaint();
      addStroke(paint, buf);
      buf.append("stroke-width:").append(wrapper.getWidth()).append(";");
      buf.append("fill:none;");
      setStrokeOpacity(paint, node);
      String style = buf.toString();
      if (!style.isEmpty()) {
         node.addAttribute("style", style);
      }
      gNode.addChild(node);
   }

   // JavaFX decides how to stroke a border from the resolved radii. Before JavaFX 23, four identical corners are
   // uniform; since JavaFX 23 their horizontal and vertical radii must also be equal. Ask the running version.
   private static boolean isUniformForJavaFx(double radiusX, double radiusY) {
      return new CornerRadii(radiusX, radiusY, radiusY, radiusX, radiusX, radiusY, radiusY, radiusX,
         false, false, false, false, false, false, false, false).isUniform();
   }

   // The path JavaFX strokes for non uniform radii. It does not reduce the radii to fit the centerline rectangle.
   private static String getEllipticalCornersPath(double x, double y, double width, double height,
      double radiusX, double radiusY) {
      double right = x + width;
      double bottom = y + height;
      String arc = String.format(java.util.Locale.ROOT, "A%.1f,%.1f 0 0 1", radiusX, radiusY);
      return String.format(java.util.Locale.ROOT,
         "M%.1f,%.1f %s %.1f,%.1f L%.1f,%.1f %s %.1f,%.1f L%.1f,%.1f %s %.1f,%.1f L%.1f,%.1f %s %.1f,%.1f Z",
         x, y + radiusY, arc, x + radiusX, y,
         right - radiusX, y, arc, right, y + radiusY,
         right, bottom - radiusY, arc, right - radiusX, bottom,
         x + radiusX, bottom, arc, x, bottom - radiusY);
   }

   // Resolve percentages and apply the CSS overlap factor before averaging corners for SVG's single rx/ry pair.
   private double[] getMeanRadii(CornerRadii radii, double width, double height) {
      if (radii == null) {
         return new double[]{0, 0};
      }
      // Clockwise from the top left.
      double[] horizontal = {
         radii.getTopLeftHorizontalRadius() * (radii.isTopLeftHorizontalRadiusAsPercentage() ? width : 1),
         radii.getTopRightHorizontalRadius() * (radii.isTopRightHorizontalRadiusAsPercentage() ? width : 1),
         radii.getBottomRightHorizontalRadius() * (radii.isBottomRightHorizontalRadiusAsPercentage() ? width : 1),
         radii.getBottomLeftHorizontalRadius() * (radii.isBottomLeftHorizontalRadiusAsPercentage() ? width : 1)
      };
      double[] vertical = {
         radii.getTopLeftVerticalRadius() * (radii.isTopLeftVerticalRadiusAsPercentage() ? height : 1),
         radii.getTopRightVerticalRadius() * (radii.isTopRightVerticalRadiusAsPercentage() ? height : 1),
         radii.getBottomRightVerticalRadius() * (radii.isBottomRightVerticalRadiusAsPercentage() ? height : 1),
         radii.getBottomLeftVerticalRadius() * (radii.isBottomLeftVerticalRadiusAsPercentage() ? height : 1)
      };
      double[] sums = {horizontal[0] + horizontal[1], horizontal[3] + horizontal[2],
         vertical[0] + vertical[3], vertical[1] + vertical[2]};
      double factor = 1;
      for (int i = 0; i < sums.length; i++) {
         if (sums[i] > 0) {
            factor = Math.min(factor, (i < 2 ? width : height) / sums[i]);
         }
      }
      return new double[]{(horizontal[0] + horizontal[1] + horizontal[2] + horizontal[3]) * factor / 4,
         (vertical[0] + vertical[1] + vertical[2] + vertical[3]) * factor / 4};
   }

   private void strokePath(XMLNode gNode, SVGPath path, BorderWrapper wrapper, Scale scale) {
      XMLNode node = new XMLNode("path");
      node.addAttribute("d", path.getContent());
      StringBuilder buf = new StringBuilder();
      Paint paint = wrapper.getPaint();
      addStroke(paint, buf);
      buf.append("stroke-width:").append(wrapper.getWidth()).append(";");
      setStrokeOpacity(paint, node);
      String style = buf.toString();
      if (!style.isEmpty()) {
         node.addAttribute("style", style);
      }
      if (scale != null) {
         node.addAttribute("transform", Utilities.getScale(scale));
      }
      gNode.addChild(node);
   }
}
