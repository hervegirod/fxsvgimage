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
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.paint.Paint;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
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
      Border border = getBorder();
      return border == null ? null : Utilities.getPaintList(region, border);
   }

   private Border getBorder() {
      if (allProperties.containsKey(REGION_BORDER)) {
         return (Border) allProperties.get(REGION_BORDER);
      } else {
         return region.getBorder();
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
      RegionOutline outline = new RegionOutline(wrapper.getRadii(), width, height);
      XMLNode node;
      if (outline.isUniform()) {
         node = new XMLNode("rect");
         node.addAttribute("width", width);
         node.addAttribute("height", height);
         node.addAttribute("x", x);
         node.addAttribute("y", y);
         if (outline.getHorizontalRadius() != 0) {
            node.addAttribute("rx", outline.getHorizontalRadius());
         }
         if (outline.getVerticalRadius() != 0) {
            node.addAttribute("ry", outline.getVerticalRadius());
         }
      } else {
         node = new XMLNode("path");
         node.addAttribute("d", outline.getPath(x, y, x + width, y + height));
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
    * Convert the border of the Region.
    *
    * @param node the node
    * @param path the SVGPath (or null if there is no path)
    * @param isScaled true if the SVGPath is scaled
    */
   private void convertBorder(XMLNode node, SVGPath path, boolean isScaled) {
      double width = region.getWidth();
      double height = region.getHeight();
      if (width <= 0 || height <= 0) {
         return;
      }
      if (path == null) {
         Border border = getBorder();
         if (border != null) {
            for (BorderStroke stroke : border.getStrokes()) {
               convertRectangleStroke(node, stroke, width, height);
            }
         }
         return;
      }
      List<BorderWrapper> bWrappers = this.getRegionBorder();
      if (bWrappers != null) {
         for (BorderWrapper wrapper : bWrappers) {
            if (wrapper.getPaint() != null) {
               strokePath(node, path, wrapper, isScaled ? getScale(path, width, height) : null);
            }
         }
      }
   }

   // Follows the choices made by JavaFX to render the strokes of a rectangular Region. Sides are in CSS order.
   private void convertRectangleStroke(XMLNode gNode, BorderStroke stroke, double width, double height) {
      BorderWidths widths = stroke.getWidths();
      double[] sideWidths = {
         widths.isTopAsPercentage() ? height * widths.getTop() : widths.getTop(),
         widths.isRightAsPercentage() ? width * widths.getRight() : widths.getRight(),
         widths.isBottomAsPercentage() ? height * widths.getBottom() : widths.getBottom(),
         widths.isLeftAsPercentage() ? width * widths.getLeft() : widths.getLeft()
      };
      BorderStrokeStyle[] styles = {stroke.getTopStyle(), stroke.getRightStyle(), stroke.getBottomStyle(), stroke.getLeftStyle()};
      Paint[] paints = {stroke.getTopStroke(), stroke.getRightStroke(), stroke.getBottomStroke(), stroke.getLeftStroke()};
      Insets insets = stroke.getInsets();
      double[] sideInsets = {insets.getTop(), insets.getRight(), insets.getBottom(), insets.getLeft()};
      // distance of the centerline of each side from the edge of the Region
      double[] offsets = new double[4];
      for (int i = 0; i < 4; i++) {
         StrokeType type = styles[i].getType();
         offsets[i] = sideInsets[i] + (type == StrokeType.INSIDE ? sideWidths[i] / 2
            : type == StrokeType.OUTSIDE ? -sideWidths[i] / 2 : 0);
      }
      double top = offsets[0];
      double right = width - offsets[1];
      double bottom = height - offsets[2];
      double left = offsets[3];
      RegionOutline outline = new RegionOutline(stroke.getRadii(),
         width - insets.getLeft() - insets.getRight(), height - insets.getTop() - insets.getBottom());

      if (stroke.isStrokeUniform()) {
         if (isVisible(paints[0], styles[0], sideWidths[0]) && right > left && bottom > top) {
            strokeOutline(gNode, outline, paints[0], styles[0], sideWidths[0], left, top, right - left, bottom - top);
         }
         return;
      }
      for (int side = 0; side < 4; side++) {
         if (!isVisible(paints[side], styles[side], sideWidths[side])) {
            continue;
         }
         XMLNode node;
         // JavaFX strokes one path per side unless the radii are uniform and the top left
         // horizontal radius is 0
         if (!(outline.isUniform() && outline.getHorizontalRadius() == 0)) {
            node = new XMLNode("path");
            node.addAttribute("d", outline.getSidePath(side, left, top, right, bottom));
         } else if (styles[side] == BorderStrokeStyle.SOLID) {
            fillSide(gNode, side, paints[side], sideWidths[side], insets, width, height);
            continue;
         } else {
            node = new XMLNode("line");
            node.addAttribute("x1", side == 1 ? right : left);
            node.addAttribute("y1", side == 2 ? bottom : top);
            node.addAttribute("x2", side == 3 ? left : right);
            node.addAttribute("y2", side == 0 ? top : bottom);
         }
         // JavaFX fits the dashes of a square side to the whole width or height of the Region
         double length = outline.getSideLength(side, width, height);
         addStrokeStyle(node, paints[side], styles[side], sideWidths[side], length);
         gNode.addChild(node);
      }
   }

   private static boolean isVisible(Paint paint, BorderStrokeStyle style, double width) {
      boolean transparent = paint instanceof Color && ((Color) paint).getOpacity() == 0;
      return paint != null && !transparent && style != BorderStrokeStyle.NONE && width > 0;
   }

   private void fillSide(XMLNode gNode, int side, Paint paint, double sideWidth, Insets insets, double width, double height) {
      double x = side == 1 ? width - insets.getRight() - sideWidth : insets.getLeft();
      double y = side == 2 ? height - insets.getBottom() - sideWidth : insets.getTop();
      double w = side % 2 == 0 ? width - insets.getLeft() - insets.getRight() : sideWidth;
      double h = side % 2 == 0 ? sideWidth : height - insets.getTop() - insets.getBottom();
      if (w <= 0 || h <= 0) {
         return;
      }
      XMLNode node = new XMLNode("rect");
      node.addAttribute("x", x);
      node.addAttribute("y", y);
      node.addAttribute("width", w);
      node.addAttribute("height", h);
      StringBuilder buf = new StringBuilder();
      addFill(node, w, h, paint, buf);
      setFillOpacity(paint, node);
      if (buf.length() > 0) {
         node.addAttribute("style", buf.toString());
      }
      gNode.addChild(node);
   }

   private void strokeOutline(XMLNode gNode, RegionOutline outline, Paint paint, BorderStrokeStyle style, double strokeWidth,
      double x, double y, double width, double height) {
      XMLNode node;
      if (outline.isUniform() && isUniformForJavaFx(outline.getHorizontalRadius(), outline.getVerticalRadius())) {
         // JavaFX renders uniform border corners as circles, capped to the centerline rectangle.
         double radius = Math.min(outline.getHorizontalRadius(), Math.min(width, height) / 2);
         node = new XMLNode("rect");
         node.addAttribute("width", width);
         node.addAttribute("height", height);
         node.addAttribute("x", x);
         node.addAttribute("y", y);
         if (radius != 0) {
            node.addAttribute("rx", radius);
            node.addAttribute("ry", radius);
         }
      } else {
         node = new XMLNode("path");
         node.addAttribute("d", outline.getPath(x, y, x + width, y + height));
      }
      double diameter = 2 * outline.getHorizontalRadius();
      double length = diameter * Math.PI + 2 * (width - diameter) + 2 * (height - diameter);
      addStrokeStyle(node, paint, style, strokeWidth, length);
      gNode.addChild(node);
   }

   // JavaFX decides how to stroke a border from the resolved radii. Before JavaFX 23, four identical corners are
   // uniform; since JavaFX 23 their horizontal and vertical radii must also be equal. Ask the running version.
   private static boolean isUniformForJavaFx(double radiusX, double radiusY) {
      return new CornerRadii(radiusX, radiusY, radiusY, radiusX, radiusX, radiusY, radiusY, radiusX,
         false, false, false, false, false, false, false, false).isUniform();
   }

   private void addStrokeStyle(XMLNode node, Paint paint, BorderStrokeStyle style, double strokeWidth, double length) {
      StringBuilder buf = new StringBuilder();
      addStroke(paint, buf);
      buf.append("stroke-width:").append(strokeWidth).append(";");
      buf.append("fill:none;");
      addDashes(style, strokeWidth, length, buf);
      if (style.getLineJoin() != StrokeLineJoin.MITER) {
         buf.append("stroke-linejoin:").append(style.getLineJoin().name().toLowerCase(java.util.Locale.ROOT)).append(";");
      }
      setStrokeOpacity(paint, node);
      node.addAttribute("style", buf.toString());
   }

   // Computes the dash pattern in the same way as JavaFX, which fits dots and dashes to the length of the line.
   private static void addDashes(BorderStrokeStyle style, double strokeWidth, double length, StringBuilder buf) {
      List<Double> dashes = style.getDashArray();
      if (dashes.isEmpty()) {
         return;
      }
      double[] array;
      double offset = 0;
      if (dashes == BorderStrokeStyle.DOTTED.getDashArray()) {
         double space = strokeWidth * 2;
         if (length > 0) {
            space += length % space / (length / space);
         }
         array = new double[]{0, space};
      } else if (dashes == BorderStrokeStyle.DASHED.getDashArray()) {
         double dash = strokeWidth * 2;
         double gap = strokeWidth * 1.4;
         if (length > 0) {
            int segments = (int) (length / (dash + gap));
            if (segments > 0) {
               gap = (length - segments * dash) / segments;
            }
            offset = dash * 0.6;
         }
         array = new double[]{dash, gap};
      } else {
         array = dashes.stream().mapToDouble(Double::doubleValue).toArray();
         offset = style.getDashOffset();
      }
      buf.append("stroke-dasharray:");
      for (int i = 0; i < array.length; i++) {
         buf.append(i == 0 ? "" : ",").append(array[i]);
      }
      buf.append(";");
      if (offset != 0) {
         buf.append("stroke-dashoffset:").append(offset).append(";");
      }
      if (style.getLineCap() != StrokeLineCap.BUTT) {
         buf.append("stroke-linecap:").append(style.getLineCap().name().toLowerCase(java.util.Locale.ROOT)).append(";");
      }
   }

   private void strokePath(XMLNode gNode, SVGPath path, BorderWrapper wrapper, Scale scale) {
      XMLNode node = new XMLNode("path");
      node.addAttribute("d", path.getContent());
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
      if (scale != null) {
         node.addAttribute("transform", Utilities.getScale(scale));
      }
      gNode.addChild(node);
   }
}
