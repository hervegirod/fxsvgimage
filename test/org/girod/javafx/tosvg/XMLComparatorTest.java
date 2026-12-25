package org.girod.javafx.tosvg;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageOutputStream;
import org.girod.javafx.svgimage.xml.parsers.xmltree.XMLNode;
import org.girod.javafx.svgimage.xml.parsers.xmltree.XMLRoot;
import org.junit.Test;
import static org.junit.Assert.*;

public class XMLComparatorTest {
   private String png(BufferedImage image, String comment) throws Exception {
      ImageWriter writer = ImageIO.getImageWritersByFormatName("png").next();
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      try (ImageOutputStream output = ImageIO.createImageOutputStream(bytes)) {
         writer.setOutput(output);
         IIOMetadata metadata = writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(image), null);
         IIOMetadataNode root = new IIOMetadataNode("javax_imageio_png_1.0");
         IIOMetadataNode text = new IIOMetadataNode("tEXt");
         IIOMetadataNode entry = new IIOMetadataNode("tEXtEntry");
         entry.setAttribute("keyword", "fixture");
         entry.setAttribute("value", comment);
         text.appendChild(entry);
         root.appendChild(text);
         metadata.mergeTree("javax_imageio_png_1.0", root);
         writer.write(null, new IIOImage(image, null, metadata), null);
      } finally {
         writer.dispose();
      }
      return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes.toByteArray());
   }

   private XMLRoot svg(String png) {
      XMLRoot root = new XMLRoot("svg");
      XMLNode image = new XMLNode("image");
      image.addAttribute("xlink:href", png);
      root.addChild(image);
      return root;
   }

   @Test
   public void comparesPixelsInsteadOfPngMetadata() throws Exception {
      BufferedImage image = new BufferedImage(3, 3, BufferedImage.TYPE_INT_ARGB);
      String first = png(image, "first encoding");
      String second = png(image, "different encoding");
      assertNotEquals(first, second);
      assertTrue(new XMLComparator(svg(first), svg(second)).compare());
   }

   @Test
   public void rejectsChangedColorAlphaAndDimensions() throws Exception {
      BufferedImage first = new BufferedImage(3, 3, BufferedImage.TYPE_INT_ARGB);
      first.setRGB(1, 1, 0x40ff0000);
      String reference = png(first, "reference");
      BufferedImage second = new BufferedImage(3, 3, BufferedImage.TYPE_INT_ARGB);
      second.setRGB(1, 1, 0x400000ff);
      assertFalse(new XMLComparator(svg(reference), svg(png(second, "color changed"))).compare());
      second.setRGB(1, 1, 0x80ff0000);
      assertFalse(new XMLComparator(svg(reference), svg(png(second, "alpha changed"))).compare());
      BufferedImage resized = new BufferedImage(4, 3, BufferedImage.TYPE_INT_ARGB);
      assertFalse(new XMLComparator(svg(reference), svg(png(resized, "size changed"))).compare());
   }

   @Test
   public void rejectsUnexpectedRootTransforms() {
      XMLRoot expected = new XMLRoot("svg");
      XMLRoot actual = new XMLRoot("svg");
      actual.addAttribute("transform", "translate(1 2)");
      assertFalse(new XMLComparator(expected, actual).compare());
   }
}
