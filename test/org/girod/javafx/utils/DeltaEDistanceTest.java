package org.girod.javafx.utils;

import java.awt.Color;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeltaEDistanceTest {
   @Test
   public void preservesFractionalChannelDifferences() {
      Color first = new Color(128.1f / 255, 128.1f / 255, 128.1f / 255);
      Color second = new Color(128.4f / 255, 128.4f / 255, 128.4f / 255);
      assertEquals("Whole-byte conversion would lose this difference", first.getRGB(), second.getRGB());
      assertTrue(DeltaEDistance.deltaE(first, second) > 0);
      assertEquals(DeltaEDistance.deltaE(first, second), DeltaEDistance.deltaE(second, first), 0.000001d);
   }

   @Test
   public void retainsBlackWhiteAndIdenticalColorDistances() {
      assertEquals(0d, DeltaEDistance.deltaE(Color.RED, Color.RED), 0d);
      assertEquals(100d, DeltaEDistance.deltaE(Color.BLACK, Color.WHITE), 0.001d);
   }
}
