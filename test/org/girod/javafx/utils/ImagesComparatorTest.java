package org.girod.javafx.utils;

import java.awt.Color;
import java.awt.image.BufferedImage;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImagesComparatorTest {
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
