package org.girod.javafx.utils;

import java.awt.Color;
import java.awt.image.BufferedImage;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImagesComparatorTest {
   @Test
   public void summedAreaAveragesMatchDirectAveragesAtEdgesAndLargeRadii() {
      BufferedImage first = new BufferedImage(10, 9, BufferedImage.TYPE_INT_RGB);
      BufferedImage second = new BufferedImage(10, 9, BufferedImage.TYPE_INT_RGB);
      for (int x = 0; x < 10; x++) {
         for (int y = 0; y < 9; y++) {
            Color original = new Color(x * 10, y * 12, 70);
            first.setRGB(x, y, original.getRGB());
            second.setRGB(x, y, (x >= 4 && x <= 7 && y >= 3 && y <= 6
               ? new Color(180, 20, 90) : original).getRGB());
         }
      }
      for (int radius : new int[] {1, 2, 3, 1000}) {
         int expectedDifferences = 0;
         for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 9; y++) {
               if (DeltaEDistance.deltaE(directAverage(first, x, y, radius),
                       directAverage(second, x, y, radius)) > 1.5d) {
                  expectedDifferences++;
               }
            }
         }
         ImagesComparator comparator = new ImagesComparator();
         comparator.getParams().colorSpread = radius;
         comparator.getParams().deltaERGB = 1.5d;
         assertEquals("Radius " + radius, expectedDifferences,
            comparator.compareImages(first, second).countDiffPixels());
      }
   }

   private Color directAverage(BufferedImage image, int x, int y, int radius) {
      long red = 0, green = 0, blue = 0;
      int count = 0;
      for (int px = Math.max(0, x - radius); px <= Math.min(image.getWidth() - 1, x + radius); px++) {
         for (int py = Math.max(0, y - radius); py <= Math.min(image.getHeight() - 1, y + radius); py++) {
            Color color = new Color(image.getRGB(px, py));
            red += color.getRed();
            green += color.getGreen();
            blue += color.getBlue();
            count++;
         }
      }
      return new Color(red / (count * 255f), green / (count * 255f), blue / (count * 255f));
   }

   private BufferedImage edge(int position, Color edgeColor) {
      BufferedImage image = new BufferedImage(12, 12, BufferedImage.TYPE_INT_RGB);
      for (int x = 0; x < image.getWidth(); x++) {
         for (int y = 0; y < image.getHeight(); y++) {
            image.setRGB(x, y, (x < position ? Color.BLACK : x == position ? edgeColor : Color.WHITE).getRGB());
         }
      }
      return image;
   }

   @Test
   public void directComparisonRemainsStrict() {
      assertFalse(new ImagesComparator().compareImages(edge(5, Color.GRAY), edge(5, new Color(144, 144, 144))).isEquals());
   }

   @Test
   public void toleratesSmallEdgeShadingDifferencesInBothDirections() {
      ImagesComparator comparator = new ImagesComparator();
      comparator.getParams().colorSpread = 6;
      comparator.getParams().deltaERGB = 1.5d;
      BufferedImage first = edge(5, Color.GRAY);
      BufferedImage second = edge(5, new Color(144, 144, 144));
      assertTrue(comparator.compareImages(first, second).isEquals());
      assertTrue(comparator.compareImages(second, first).isEquals());
   }

   @Test
   public void rejectsDisplacedEdges() {
      ImagesComparator comparator = new ImagesComparator();
      comparator.getParams().colorSpread = 6;
      comparator.getParams().deltaERGB = 1.5d;
      assertFalse(comparator.compareImages(edge(3, Color.GRAY), edge(7, Color.GRAY)).isEquals());
   }

   @Test
   public void rejectsMissingThinStrokesAndChangedFills() {
      ImagesComparator comparator = new ImagesComparator();
      comparator.getParams().colorSpread = 6;
      comparator.getParams().deltaERGB = 1.5d;
      BufferedImage blank = edge(-1, Color.WHITE);
      BufferedImage stroke = edge(-1, Color.WHITE);
      for (int y = 0; y < stroke.getHeight(); y++) {
         stroke.setRGB(6, y, Color.BLACK.getRGB());
      }
      assertFalse(comparator.compareImages(stroke, blank).isEquals());
      assertFalse(comparator.compareImages(blank, stroke).isEquals());
      assertFalse(comparator.compareImages(edge(20, Color.BLACK), blank).isEquals());
   }

   @Test
   public void rejectsDifferentDimensions() {
      ImagesComparator comparator = new ImagesComparator();
      comparator.getParams().colorSpread = 6;
      comparator.getParams().deltaERGB = 1.5d;
      assertFalse(comparator.compareImages(new BufferedImage(12, 12, BufferedImage.TYPE_INT_RGB),
         new BufferedImage(13, 12, BufferedImage.TYPE_INT_RGB)).isEquals());
   }
}
