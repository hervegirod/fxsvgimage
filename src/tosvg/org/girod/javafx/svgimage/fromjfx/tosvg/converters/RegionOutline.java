/*
Copyright (c) 2026 Hervé Girod, Per Nyfelt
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

import java.util.Locale;
import javafx.scene.layout.CornerRadii;

/**
 * The corner radii of a rectangular Region fill or stroke, and the SVG paths which follow them. The paths are
 * constructed in the same way as JavaFX constructs them to render a Region.
 * 
 * @since 1.9.3
 */
class RegionOutline {
   // Corners and sides are numbered clockwise, starting from the top left corner and the top side.
   private final double[] horizontal = new double[4];
   private final double[] vertical = new double[4];

   /**
    * Constructor. Resolve percentage radii against the size of the rectangle and apply the CSS overlap factor.
    *
    * @param radii the radii (can be null)
    * @param width the width of the rectangle
    * @param height the height of the rectangle
    */
   RegionOutline(CornerRadii radii, double width, double height) {
      if (radii == null) {
         return;
      }
      horizontal[0] = radii.getTopLeftHorizontalRadius() * (radii.isTopLeftHorizontalRadiusAsPercentage() ? width : 1);
      horizontal[1] = radii.getTopRightHorizontalRadius() * (radii.isTopRightHorizontalRadiusAsPercentage() ? width : 1);
      horizontal[2] = radii.getBottomRightHorizontalRadius() * (radii.isBottomRightHorizontalRadiusAsPercentage() ? width : 1);
      horizontal[3] = radii.getBottomLeftHorizontalRadius() * (radii.isBottomLeftHorizontalRadiusAsPercentage() ? width : 1);
      vertical[0] = radii.getTopLeftVerticalRadius() * (radii.isTopLeftVerticalRadiusAsPercentage() ? height : 1);
      vertical[1] = radii.getTopRightVerticalRadius() * (radii.isTopRightVerticalRadiusAsPercentage() ? height : 1);
      vertical[2] = radii.getBottomRightVerticalRadius() * (radii.isBottomRightVerticalRadiusAsPercentage() ? height : 1);
      vertical[3] = radii.getBottomLeftVerticalRadius() * (radii.isBottomLeftVerticalRadiusAsPercentage() ? height : 1);
      double[] sums = {horizontal[0] + horizontal[1], horizontal[3] + horizontal[2],
         vertical[0] + vertical[3], vertical[1] + vertical[2]};
      double factor = 1;
      for (int i = 0; i < sums.length; i++) {
         if (sums[i] > 0) {
            factor = Math.min(factor, (i < 2 ? width : height) / sums[i]);
         }
      }
      for (int i = 0; i < 4; i++) {
         horizontal[i] *= factor;
         vertical[i] *= factor;
      }
   }

   /** @return true if the four corners have the same radii */
   boolean isUniform() {
      for (int i = 1; i < 4; i++) {
         if (horizontal[i] != horizontal[0] || vertical[i] != vertical[0]) {
            return false;
         }
      }
      return true;
   }

   /** @return the horizontal radius of the top left corner */
   double getHorizontalRadius() {
      return horizontal[0];
   }

   /** @return the vertical radius of the top left corner */
   double getVerticalRadius() {
      return vertical[0];
   }

   /**
    * Return the approximate length of a side, used by JavaFX to fit dots and dashes to it.
    *
    * @param side the side
    * @param width the width of the Region
    * @param height the height of the Region
    * @return the length
    */
   double getSideLength(int side, double width, double height) {
      double[] radii = side % 2 == 0 ? horizontal : vertical;
      // the corners at both ends of the side
      int first = side;
      int second = (side + 1) % 4;
      double length = side % 2 == 0 ? width : height;
      return length + (radii[first] + radii[second]) * (Math.PI / 4 - 1);
   }

   /**
    * Return the closed path of the whole outline.
    *
    * @param left the left position
    * @param top the top position
    * @param right the right position
    * @param bottom the bottom position
    * @return the path content
    */
   String getPath(double left, double top, double right, double bottom) {
      StringBuilder buf = new StringBuilder();
      for (int corner = 0; corner < 4; corner++) {
         Corner c = new Corner(corner, left, top, right, bottom);
         buf.append(corner == 0 ? "M" : " L").append(point(c.startX, c.startY));
         if (c.isRounded()) {
            buf.append(c.arcTo(c.endX, c.endY));
         }
      }
      return buf.append(" Z").toString();
   }

   /**
    * Return the path of one side, from the middle of a corner to the middle of the next one.
    *
    * @param side the side
    * @param left the left position
    * @param top the top position
    * @param right the right position
    * @param bottom the bottom position
    * @return the path content
    */
   String getSidePath(int side, double left, double top, double right, double bottom) {
      Corner first = new Corner(side, left, top, right, bottom);
      Corner second = new Corner((side + 1) % 4, left, top, right, bottom);
      StringBuilder buf = new StringBuilder("M");
      if (first.isRounded()) {
         buf.append(point(first.middleX(), first.middleY())).append(first.arcTo(first.endX, first.endY));
      } else {
         buf.append(point(first.startX, first.startY));
      }
      buf.append(" L").append(point(second.startX, second.startY));
      if (second.isRounded()) {
         buf.append(second.arcTo(second.middleX(), second.middleY()));
      }
      return buf.toString();
   }

   private static String point(double x, double y) {
      return String.format(Locale.ROOT, "%.1f,%.1f", x, y);
   }

   private class Corner {
      private final double radiusX;
      private final double radiusY;
      private final double x;
      private final double y;
      private double startX;
      private double startY;
      private double endX;
      private double endY;

      private Corner(int corner, double left, double top, double right, double bottom) {
         x = corner == 0 || corner == 3 ? left : right;
         y = corner < 2 ? top : bottom;
         boolean rounded = horizontal[corner] > 0 && vertical[corner] > 0;
         radiusX = rounded ? horizontal[corner] : 0;
         radiusY = rounded ? vertical[corner] : 0;
         startX = x;
         startY = y;
         endX = x;
         endY = y;
         switch (corner) {
            case 0:
               startY += radiusY;
               endX += radiusX;
               break;
            case 1:
               startX -= radiusX;
               endY += radiusY;
               break;
            case 2:
               startY -= radiusY;
               endX -= radiusX;
               break;
            default:
               startX += radiusX;
               endY -= radiusY;
               break;
         }
      }

      private boolean isRounded() {
         return radiusX > 0;
      }

      // the point of the elliptic quadrant halfway between its ends
      private double middleX() {
         double center = startX + endX - x;
         return center + (x - center) * Math.sqrt(0.5);
      }

      private double middleY() {
         double center = startY + endY - y;
         return center + (y - center) * Math.sqrt(0.5);
      }

      private String arcTo(double toX, double toY) {
         return " A" + point(radiusX, radiusY) + " 0 0 1 " + point(toX, toY);
      }
   }
}
