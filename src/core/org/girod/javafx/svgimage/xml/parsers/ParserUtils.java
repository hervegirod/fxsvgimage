/*
Copyright (c) 2021, 2022, 2023, 2025, 2026 Hervé Girod, Per Nyfelt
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
package org.girod.javafx.svgimage.xml.parsers;

import org.girod.javafx.svgimage.xml.parsers.xmltree.XMLNode;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.Effect;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;
import org.girod.javafx.svgimage.GlobalConfig;
import org.girod.javafx.svgimage.LoaderContext;
import static org.girod.javafx.svgimage.xml.parsers.SVGTags.CLASS;
import static org.girod.javafx.svgimage.xml.parsers.SVGTags.FILL;
import static org.girod.javafx.svgimage.xml.parsers.SVGTags.STROKE;
import static org.girod.javafx.svgimage.xml.parsers.SVGTags.STROKE_WIDTH;
import static org.girod.javafx.svgimage.xml.parsers.SVGTags.STYLE;
import org.girod.javafx.svgimage.xml.specs.FilterSpec;
import org.girod.javafx.svgimage.xml.specs.Styles;
import org.girod.javafx.svgimage.Viewbox;
import org.girod.javafx.svgimage.Viewport;
import org.girod.javafx.svgimage.xml.builders.TextHBox;
import org.girod.javafx.svgimage.xml.parsers.xmltree.ElementNode;

/**
 * Several utilities for shape parsing.
 *
 * @version 1.9.3
 */
public class ParserUtils implements SVGTags {
   private static final double INCH_TO_MM = 25.4d;
   private static final Pattern ANGLE = Pattern.compile("(<value>?-?\\d+(\\.\\d+)?)(<unit>?[a-z]+)?");
   private static final Pattern ZERO = Pattern.compile("[\\-−+]?0+");
   private static final Pattern SIZE_PAT = Pattern.compile("(\\d+\\.?\\d*)([a-z]+)?");
   private static final Pattern FONT_SIZE_PAT = Pattern.compile("(\\d+\\.?\\d*)([a-z]+)?");
   private static final Pattern URL_PAT = Pattern.compile("url\\('?([^']+)'?\\)");
   private static final Pattern IMG_URL = Pattern.compile("data:image/(\\w+);base64,([^ ]+)\\s*");
   /**
    * The paint properties resolved from the parent node when propagating style attributes.
    */
   private static final String[] RESOLVED_PROPERTIES = {FILL, STROKE, STROKE_WIDTH, FILL_OPACITY, STROKE_OPACITY};

   private ParserUtils() {
   }

   /**
    * Return the color with a specified String value. Color specified as "none" will return a null color.
    *
    * @param value the color value
    * @return the color
    */
   public static Color getColor(String value) {
      if (value.equals(NONE)) {
         return null;
      }
      try {
         return Color.web(value);
      } catch (IllegalArgumentException ex) {
         GlobalConfig.getInstance().handleParsingError("Color " + value + " is illegal");
         return null;
      }
   }

   /**
    * Return an angle value in degrees.
    *
    * @param value the angle value as a sgring
    * @return the angle value in degrees
    */
   public static double getAngleDegrees(String value) {
      Matcher m = ANGLE.matcher(value);
      if (m.matches()) {
         String numericValue = m.group("value");
         double numValue = Double.parseDouble(numericValue);
         String unit = m.group("unit");
         if (unit == null) {
            return numValue;
         } else {
            switch (unit) {
               case "deg":
                  return numValue;
               case "rad":
                  return Math.toDegrees(numValue);
               default:
                  return numValue;
            }
         }
      } else {
         return 0;
      }
   }

   /**
    * Load an image from a URL or a data URI.
    *
    * @param url the base URL
    * @param href the href value
    * @param width the target width
    * @param height the target height
    * @return the loaded image, or null on error
    */
   public static Image getImage(URL url, String href, double width, double height) {
      Matcher m = IMG_URL.matcher(href);
      if (m.matches()) {
         String content = m.group(2);
         byte[] imgarray = Base64.getDecoder().decode(content);
         Image image;
         try ( InputStream stream = new ByteArrayInputStream(imgarray)) {
            image = new Image(stream, width, height, true, true);
            return image;
         } catch (IOException e) {
            GlobalConfig.getInstance().handleParsingError("Image base64 " + href + " is invalid");
            return null;
         }

      } else {
         URL imageUrl;
         try {
            imageUrl = new URL(href);
         } catch (MalformedURLException ex) {
            try {
               imageUrl = new URL(url, href);
            } catch (MalformedURLException ex1) {
               GlobalConfig.getInstance().handleParsingError("URL " + href + " is not well formed");
               return null;
            }
         }
         Image image = new Image(imageUrl.toString(), width, height, true, true);
         return image;
      }
   }

   /**
    * Return the color with a specified String value.
    *
    * @param value the color value
    * @return the color
    */
   public static String getURL(String value) {
      Matcher m = URL_PAT.matcher(value);
      if (m.matches()) {
         value = m.group(1);
      }
      if (value.startsWith("#")) {
         value = value.substring(1);
      }
      return value;
   }

   /**
    * Resolve a paint value, handling context and gradients.
    *
    * @param contextNode the context node for context-* paints
    * @param gradients the gradients map
    * @param value the paint value
    * @return the resolved paint, or null for none
    */
   public static Paint expressPaint(Node contextNode, Map<String, Paint> gradients, String value) {
      Paint paint = null;
      if (value.equals(CONTEXT_STROKE)) {
         if (contextNode instanceof Shape) {
            Shape shape = (Shape) contextNode;
            return shape.getStroke();
         }
      } else if (value.equals(CONTEXT_FILL)) {
         if (contextNode instanceof Shape) {
            Shape shape = (Shape) contextNode;
            return shape.getFill();
         }
      } else if (!value.equals(NONE)) {
         if (value.startsWith("url(")) {
            String id = getURL(value);
            paint = gradients.get(id);
         } else {
            paint = ParserUtils.getColor(value);
         }
      }

      return paint;
   }

   /**
    * Resolve a paint value without a context node.
    *
    * @param gradients the gradients map
    * @param value the paint value
    * @return the resolved paint, or null for none
    */
   public static Paint expressPaint(Map<String, Paint> gradients, String value) {
      return expressPaint(null, gradients, value);
   }

   /**
    * Return the clip rule defined on a node.
    *
    * @param node the XML node
    * @return the clip rule, or null if not defined
    */
   public static FillRule getClipRule(XMLNode node) {
      if (NativeInheritance.hasAttribute(node, CLIP_RULE)) {
         String value = NativeInheritance.getAttributeValue(node, CLIP_RULE);
         switch (value) {
            case NON_ZERO:
               return FillRule.NON_ZERO;
            case EVEN_ODD:
               return FillRule.EVEN_ODD;
            default:
               return null;
         }
      } else {
         return null;
      }
   }

   /**
    * Return the fill rule defined on a node.
    *
    * @param node the XML node
    * @return the fill rule, or null if not defined
    */
   public static FillRule getFillRule(XMLNode node) {
      if (NativeInheritance.hasAttribute(node, FILL_RULE)) {
         String value = NativeInheritance.getAttributeValue(node, FILL_RULE);
         switch (value) {
            case NON_ZERO:
               return FillRule.NON_ZERO;
            case EVEN_ODD:
               return FillRule.EVEN_ODD;
            default:
               return null;
         }
      } else {
         return null;
      }
   }

   /**
    * Parse a stroke-dasharray attribute into a list of lengths.
    *
    * @param value the dash array string
    * @param viewport the viewport
    * @return the list of dash lengths, or null if none
    */
   public static List<Double> parseDashArray(String value, Viewport viewport) {
      if (value == null || value.equals(NONE)) {
         return null;
      }
      List<Double> list = new ArrayList<>();
      StringTokenizer tokenizer = new StringTokenizer(value, " ,");
      while (tokenizer.hasMoreTokens()) {
         String dash = tokenizer.nextToken();
         list.add(parseLengthValue(dash, true, null, viewport));
      }
      return list;
   }

   /**
    * Return the color for a value with explicit opacity.
    *
    * @param value the color value
    * @param opacity the opacity
    * @return the color, or null on error
    */
   public static Color getColor(String value, double opacity) {
      try {
         return Color.web(value, opacity);
      } catch (IllegalArgumentException ex) {
         GlobalConfig.getInstance().handleParsingError("Color " + value + " is illegal");
         return null;
      }
   }

   /**
    * Parse a visibility value.
    *
    * @param value the visibility value
    * @return true if visible
    */
   public static boolean parseVisibility(String value) {
      if (value.equals(HIDDEN)) {
         return false;
      } else {
         return true;
      }
   }

   /**
    * Parse an opacity value, supporting percent values.
    *
    * @param value the opacity value
    * @return the opacity value, or -1 on error
    */
   public static double parseOpacity(String value) {
      boolean isPercent = false;
      if (value.endsWith("%")) {
         value = value.substring(0, value.length() - 1);
         isPercent = true;
      }
      try {
         double opacity = Double.parseDouble(value);
         if (isPercent) {
            opacity = opacity / 100d;
         }
         return opacity;
      } catch (NumberFormatException e) {
         GlobalConfig.getInstance().handleParsingError("Opacity " + value + " is not a number");
         return -1;
      }
   }

   /**
    * Apply a fill opacity override on a node.
    *
    * @param node the node to update
    * @param fillOpacity the fill opacity
    */
   public static void setFillOpacity(Node node, double fillOpacity) {
      if (node instanceof Shape && fillOpacity < 1d) {
         Shape shape = (Shape) node;
         Paint paint = shape.getFill();
         if (paint != null && paint instanceof Color) {
            Color fill = (Color) paint;
            fill = fill.deriveColor(0, 1, 1, fillOpacity);
            shape.setFill(fill);
         }
      }
   }
   
   /**
    * Apply a stroke opacity override on a node.
    *
    * @param node the node to update
    * @param strokeOpacity the stroke opacity
    */
   public static void setStrokeOpacity(Node node, double strokeOpacity) {
      if (node instanceof Shape && strokeOpacity < 1d) {
         Shape shape = (Shape) node;
         Paint paint = shape.getStroke();
         if (paint != null && paint instanceof Color) {
            Color stroke = (Color) paint;
            stroke = stroke.deriveColor(0, 1, 1, strokeOpacity);
            shape.setStroke(stroke);
         }
      }
   }   

   /**
    * Return the first token in a space-separated argument list.
    *
    * @param value the argument string
    * @return the first token
    */
   public static String parseFirstArgument(String value) {
      StringTokenizer tok = new StringTokenizer(value, " ");
      return tok.nextToken().trim();
   }

   /**
    * Parse an integer value with error handling.
    *
    * @param valueS the string value
    * @return the parsed integer, or 0 on error
    */
   public static int parseIntProtected(String valueS) {
      Matcher m = ZERO.matcher(valueS);
      if (m.matches()) {
         return 0;
      } else {
         try {
            int valueI = Integer.parseInt(valueS);
            return valueI;
         } catch (NumberFormatException e) {
            GlobalConfig.getInstance().handleParsingError("Value " + valueS + " is not a number");
            return 0;
         }
      }
   }

   /**
    * Parse a double value with error handling.
    *
    * @param dpi the dpi
    * @param valueS the string value
    * @return the parsed double, or 0 on error
    */
   public static double parseDoubleSizeProtected(double dpi, String valueS) {
      valueS = valueS.replace('−', '-');
      Matcher m = ZERO.matcher(valueS);
      if (m.matches()) {
         return 0d;
      } else {
         m = SIZE_PAT.matcher(valueS);
         if (m.matches()) {
            int groupCount = m.groupCount();
            if (groupCount == 1) {
               double size = Double.parseDouble(valueS);
               return size;
            } else {
               String value1 = m.group(1);
               double size = Double.parseDouble(value1);
               String unit = m.group(2);
               if (unit == null) {
                  return size;
               } else {
                  switch (unit) {
                     case "px":
                        return size;
                     case "mm":
                        return size / INCH_TO_MM * dpi;
                     case "cm":
                        return size / INCH_TO_MM * dpi * 10d;
                     default:
                        GlobalConfig.getInstance().handleParsingError("Unit " + unit + " not handled");
                        return size;
                  }
               }
            }
         } else {
            try {
               double valueD = Double.parseDouble(valueS);
               return valueD;
            } catch (NumberFormatException e) {
               GlobalConfig.getInstance().handleParsingError("Value " + valueS + " is not a number");
               return 0d;
            }
         }
      }
   }

   /**
    * Parse a double value with error handling.
    *
    * @param valueS the string value
    * @return the parsed double, or 0 on error
    */
   public static double parseDoubleProtected(String valueS) {
      valueS = valueS.replace('−', '-');
      Matcher m = ZERO.matcher(valueS);
      if (m.matches()) {
         return 0d;
      } else {
         try {
            double valueD = Double.parseDouble(valueS);
            return valueD;
         } catch (NumberFormatException e) {
            GlobalConfig.getInstance().handleParsingError("Value " + valueS + " is not a number");
            return 0d;
         }
      }
   }

   /**
    * Parse a font size value with optional unit conversion.
    *
    * @param dpi the dpi
    * @param valueS the font size string
    * @return the font size in pixels
    */
   public static double parseFontSize(double dpi, String valueS) {
      Matcher m = FONT_SIZE_PAT.matcher(valueS);
      if (m.matches()) {
         int groupCount = m.groupCount();
         if (groupCount == 1) {
            double size = Double.parseDouble(valueS);
            return size;
         } else {
            String value1 = m.group(1);
            double size = Double.parseDouble(value1);
            String unit = m.group(2);
            if (unit != null) {
               switch (unit) {
                  case "px":
                     // see https://stackoverflow.com/questions/12788422/svg-coordinate-system-points-vs-pixels
                     size = size * 1.25d;
                     return size;
                  case "mm":
                     return size / INCH_TO_MM * dpi * 1.25d;
                  case "cm":
                     return size / INCH_TO_MM * dpi * 10d * 1.25d;
                  default:
                     return size;
               }
            } else {
               return size;
            }
         }
      } else {
         return 12d;
      }
   }

   /**
    * Parse a position value.
    *
    * @param valueS thre value as a string
    * @param isWidth true if the position represents a width
    * @param bounds the optional bounds of the figure for which it is relative to
    * @param viewport the viewport
    * @return the distance
    */
   public static double parsePositionValue(String valueS, boolean isWidth, Bounds bounds, Viewport viewport) {
      valueS = valueS.replace('−', '-');
      Matcher m = ZERO.matcher(valueS);
      if (m.matches()) {
         return 0d;
      } else {
         return LengthParser.parsePosition(valueS, isWidth, bounds, viewport);
      }
   }

   /**
    * Parse a length value.
    *
    * @param valueS thre value as a string
    * @param isWidth true if the distance represents a width
    * @param bounds the optional bounds of the figure for which it is relative to
    * @param viewport the viewport
    * @return the distance
    */
   public static double parseLengthValue(String valueS, boolean isWidth, Bounds bounds, Viewport viewport) {
      valueS = valueS.replace('−', '-');
      Matcher m = ZERO.matcher(valueS);
      if (m.matches()) {
         return 0d;
      } else {
         return LengthParser.parseLength(valueS, isWidth, bounds, viewport);
      }
   }

   /**
    * Parse a length value and append it to the list.
    *
    * @param args the list to append to
    * @param value the length string
    * @param isWidth true if the value represents a width
    * @param bounds the optional bounds
    * @param viewport the viewport
    */
   public static void parseLengthValue(List<Double> args, String value, boolean isWidth, Bounds bounds, Viewport viewport) {
      value = value.replace('−', '-');
      double d = LengthParser.parseLength(value, isWidth, bounds, viewport);
      args.add(d);
   }

   /**
    * Parse a line width value.
    *
    * @param value the line width string
    * @param viewport the viewport
    * @return the line width
    */
   public static double parseLineWidth(String value, Viewport viewport) {
      value = value.replace('−', '-');
      double d = LengthParser.parseLineWidth(value, viewport);
      return d;
   }

   /**
    * Apply the appropriate filter on a node.
    *
    * @param filterSpecs the filters specifications
    * @param node the node
    * @param value the filter value
    * @return the effect to apply
    */
   public static Effect expressFilter(Map<String, FilterSpec> filterSpecs, Node node, String value) {
      Map<String, Effect> namedEffects = new HashMap<>();
      List<FilterSpec.AppliedEffect> appliedEffects = new ArrayList<>();
      Effect lastEffect = null;
      boolean useSourceAlpha = false;
      if (!value.equals(NONE)) {
         if (value.startsWith("url(")) {
            String id = ParserUtils.getURL(value);
            if (filterSpecs.containsKey(id)) {
               FilterSpec spec = filterSpecs.get(id);
               List<FilterSpec.FilterEffect> effects = spec.getEffects();
               for (int i = 0; i < effects.size(); i++) {
                  FilterSpec.FilterEffect filterEffect = effects.get(i);
                  if (filterEffect instanceof FilterSpec.FEComposite) {
                     FilterSpec.FEComposite feComposite = (FilterSpec.FEComposite) filterEffect;
                     boolean toApply = feComposite.shouldApply(appliedEffects, i);
                     if (!toApply) {
                        continue;
                     }
                  }
                  if (filterEffect.getInputType() == FilterSpec.SOURCE_ALPHA_EFFECT) {
                     useSourceAlpha = true;
                  }
                  String resultId = filterEffect.getResultId();
                  lastEffect = filterEffect.getEffect(node);
                  appliedEffects.add(new FilterSpec.AppliedEffect(filterEffect, lastEffect));
                  if (resultId != null && lastEffect != null) {
                     namedEffects.put(resultId, lastEffect);
                  }
               }
            }
         }
         /* If at least one of the filters use the source alpha, we create one
          * ColorAdjust effect to create this source alpha equivalent
          */
         ColorAdjust sourceAlpha = null;
         if (useSourceAlpha) {
            sourceAlpha = new ColorAdjust();
            // this works with the brightness. Interestingly, it does not work if we try to use the hue or the saturation
            sourceAlpha.setBrightness(-1d);
         }
         Effect previousEffect = null;
         Iterator<FilterSpec.AppliedEffect> it = appliedEffects.iterator();
         while (it.hasNext()) {
            FilterSpec.AppliedEffect appliedEffect = it.next();
            FilterSpec.FilterEffect spec = appliedEffect.getEffectSpec();
            Effect effect = appliedEffect.getEffect();
            spec.resolveEffect(effect, sourceAlpha, previousEffect, namedEffects);
            previousEffect = effect;
         }
      }

      return lastEffect;
   }

   /**
    * Apply a baseline shift to a node or its text children.
    *
    * @param node the node to update
    * @param value the baseline-shift value
    */
   public static void setBaselineShift(Node node, String value) {
      if (node instanceof Text) {
         setBaselineShift((Text) node, value);
      } else {
         Iterator<Text> it = ((TextHBox) node).getTextChildren().iterator();
         while (it.hasNext()) {
            Text text = it.next();
            setBaselineShift(text, value);
         }
      }
   }

   /**
    * Apply a baseline shift to a text node.
    *
    * @param text the text node
    * @param value the baseline-shift value
    */
   public static void setBaselineShift(Text text, String value) {
      // http://www.svgbasics.com/font_effects_italic.html
      // https://stackoverflow.com/questions/50295199/javafx-subscript-and-superscript-text-in-textflow
      switch (value) {
         case BASELINE_SUB:
            text.setTranslateY(text.getFont().getSize() * 0.3);
            break;
         case BASELINE_SUPER:
            text.setTranslateY(text.getFont().getSize() * -0.3);
            break;
         default:
            boolean isPercent = false;
            if (value.endsWith("%")) {
               isPercent = true;
               value = value.substring(0, value.length());
            }
            try {
               double shift = -Double.parseDouble(value);
               if (isPercent) {
                  shift = shift * 100d;
               }
               text.setTranslateY(text.getFont().getSize() * shift);
            } catch (NumberFormatException e) {
               GlobalConfig.getInstance().handleParsingError("Value " + value + " is not a number");
            }
            break;
      }
   }

   /**
    * Return true if the node specifies an x position.
    *
    * @param node the element node
    * @return true if x or dx is defined
    */
   public static boolean hasXPosition(ElementNode node) {
      if (node instanceof XMLNode) {
         XMLNode xmlNode = (XMLNode) node;
         return xmlNode.hasAttribute(X) || xmlNode.hasAttribute(DX);
      } else {
         return false;
      }
   }

   /**
    * Extract the style map from a style attribute.
    *
    * @param node the XML node
    * @return the style map
    */
   public static Map<String, String> getStyles(XMLNode node) {
      Map<String, String> styles = new HashMap<>();
      if (node.hasAttribute(STYLE)) {
         String styleValue = node.getAttributeValue(STYLE);
         StringTokenizer tok = new StringTokenizer(styleValue, ";");
         while (tok.hasMoreTokens()) {
            String tk = tok.nextToken().trim();
            if (tk.isEmpty()) {
               continue;
            }
            int index = tk.indexOf(':');
            if (index != -1) {
               String key = tk.substring(0, index);
               if (index < tk.length() - 1) {
                  String value = tk.substring(index + 1);
                  styles.put(key, value);
               }
            }
         }
      }
      return styles;
   }

   /**
    * Merge a style map with styles from the node and return a style string.
    *
    * @param styles the base styles
    * @param node the element node
    * @return the merged style string
    */
   public static String mergeStyles(Map<String, String> styles, ElementNode node) {
      if (node instanceof XMLNode) {
         XMLNode xmlNode = (XMLNode) node;
         styles = new HashMap<>(styles);
         if (xmlNode.hasAttribute(STYLE)) {
            String styleValue = xmlNode.getAttributeValue(STYLE);
            StringTokenizer tok = new StringTokenizer(styleValue, ";");
            while (tok.hasMoreTokens()) {
               String tk = tok.nextToken().trim();
               if (tk.isEmpty()) {
                  continue;
               }
               int index = tk.indexOf(':');
               if (index != -1) {
                  String key = tk.substring(0, index);
                  if (index < tk.length() - 1) {
                     String value = tk.substring(index + 1);
                     styles.put(key, value);
                  }
               }
            }
         }
      }
      StringBuilder buf = new StringBuilder();
      Iterator<Entry<String, String>> it = styles.entrySet().iterator();
      while (it.hasNext()) {
         Entry<String, String> entry = it.next();
         buf.append(entry.getKey()).append(":").append(entry.getValue()).append(";");
      }
      return buf.toString();
   }

   /**
    * Resolve the inherited style attributes of a node and of its descendants. The resolution walks
    * the tree from the root node, so the value resolved for a node is already available when its
    * children are resolved.
    *
    * @param xmlNode the node to resolve
    * @param context the loader context
    */
   public static void resolveInheritedStyles(XMLNode xmlNode, LoaderContext context) {
      for (XMLNode childNode : xmlNode.getChildren()) {
         propagateStyleAttributes(xmlNode, childNode, context);
         resolveInheritedStyles(childNode, context);
      }
   }

   /**
    * Propagate style attributes from a parent to a child node. The class attribute is copied as is
    * and marked as copied: a copied attribute is an inherited value, not a declaration of the child
    * node. The fill, stroke, stroke width, fill opacity and stroke opacity attributes are resolved
    * from the parent node, taking the style declaration of the parent first, then the style class
    * rules of the parent, then the attribute of the parent, so the child node receives an effective
    * value instead of a raw one. The child node keeps its own declarations, and a literal inherit
    * value is replaced by the value resolved from the parent node. A declaration of the child set
    * to inherit has the highest precedence: the attribute of the child is overwritten with the
    * value resolved from the parent node, whether the attribute is its own or copied, and it is
    * removed when the parent node resolves no value, so that the default value applies.
    *
    * @param parentNode the parent node
    * @param childNode the child node
    * @param context the loader context, may be null
    */
   public static void propagateStyleAttributes(XMLNode parentNode, XMLNode childNode, LoaderContext context) {
      if (childNode.getName().equals(TSPAN)) {
         return;
      }
      if (!childNode.hasAttribute(CLASS) && parentNode.hasAttribute(CLASS)) {
         childNode.addCopiedAttribute(CLASS, parentNode.getAttributeValue(CLASS));
      }
      for (String property : RESOLVED_PROPERTIES) {
         String value = resolveInheritedValue(parentNode, context, property);
         if (value == null) {
            if (styleInherits(getOwnStyleAttributeValue(childNode), property)) {
               childNode.removeAttribute(property);
            }
            continue;
         }
         if (childNode.hasAttribute(property)) {
            String childValue = childNode.getAttributeValue(property);
            if (childValue.equals(INHERIT)) {
               childNode.addAttribute(property, value);
            } else if ((childNode.isAttributeCopied(property)
               && getStylePropertyValue(getOwnStyleAttributeValue(childNode), property) == null)
               || styleInherits(getOwnStyleAttributeValue(childNode), property)) {
               childNode.addAttribute(property, value);
            }
         } else {
            childNode.addAttribute(property, value);
         }
      }
   }

   /**
    * Propagate style attributes from a parent to a child node, without style class resolution.
    *
    * @param parentNode the parent node
    * @param childNode the child node
    */
   public static void propagateStyleAttributes(XMLNode parentNode, XMLNode childNode) {
      propagateStyleAttributes(parentNode, childNode, null);
   }

   /**
    * Resolve the effective value of a property for a node: the style declaration of the node first,
    * then the style class rules of the node, then the attribute of the node. A style declaration set
    * to inherit skips the class rules: the attribute of the node already holds the value resolved
    * from the parent node.
    *
    * @param xmlNode the node
    * @param context the loader context, may be null
    * @param property the property name
    * @return the resolved value, or null if the node has no effective value for the property
    */
   private static String resolveInheritedValue(XMLNode xmlNode, LoaderContext context, String property) {
      String value = getStylePropertyValue(getOwnStyleAttributeValue(xmlNode), property);
      if (value != null) {
         return value;
      }
      Styles svgStyle = (context != null) ? context.svgStyle : null;
      if (svgStyle != null && !styleInherits(getOwnStyleAttributeValue(xmlNode), property)) {
         if (!xmlNode.hasAttribute(CLASS)) {
            value = rulePropertyValue(svgStyle.getRule(xmlNode.getName()), property);
            if (value != null) {
               return value;
            }
         } else if (!xmlNode.isAttributeCopied(CLASS)) {
            StringTokenizer tokenizer = new StringTokenizer(xmlNode.getAttributeValue(CLASS), " ");
            while (tokenizer.hasMoreTokens()) {
               String styleClass = tokenizer.nextToken();
               if (svgStyle.hasRule(styleClass)) {
                  value = rulePropertyValue(svgStyle.getRule(styleClass), property);
                  if (value != null) {
                     return value;
                  }
               }
            }
         }
      }
      if (xmlNode.hasAttribute(property)) {
         value = xmlNode.getAttributeValue(property);
         if (!value.equals(INHERIT)) {
            return value;
         }
         XMLNode parentNode = xmlNode.getParent();
         if (parentNode != null) {
            return resolveInheritedValue(parentNode, context, property);
         }
      }
      return null;
   }

   /**
    * Return the value of a property of a style class rule. A rule stores fill none and stroke none
    * as a null color; it resolves to NONE, as a rule applied to the element itself sets no paint
    * for a null color.
    *
    * @param rule the style class rule, may be null
    * @param property the property name
    * @return the value of the property as a string, or null if the rule does not set the property
    *    or the value cannot be expressed as a string
    */
   private static String rulePropertyValue(Styles.Rule rule, String property) {
      if (rule == null) {
         return null;
      }
      Styles.Property propertyDefinition = rule.getProperties().get(property);
      if (propertyDefinition == null) {
         return null;
      }
      Object value = propertyDefinition.value;
      if (value == null && (property.equals(FILL) || property.equals(STROKE))) {
         return NONE;
      }
      if (value instanceof Color || value instanceof Double) {
         return value.toString();
      }
      return null;
   }

   /**
    * Return the style attribute of a node if the node declares it. A style attribute copied from
    * the parent node is an inherited value, not a declaration of the node, and is not returned.
    *
    * @param xmlNode the XML node
    * @return the style attribute declared by the node, or null
    */
   public static String getOwnStyleAttributeValue(XMLNode xmlNode) {
      if (xmlNode.hasAttribute(STYLE) && !xmlNode.isAttributeCopied(STYLE)) {
         return xmlNode.getAttributeValue(STYLE);
      }
      return null;
   }

   /**
    * Return the value of a property in a style declaration. A declaration whose value is inherit
    * does not set the property: the value is inherited, and the caller falls back to the class
    * rules and the attribute of the node.
    *
    * @param styles the style declaration, may be null
    * @param property the property name
    * @return the value of the property, or null if the declaration does not set the property
    */
   public static String getStylePropertyValue(String styles, String property) {
      if (styles == null) {
         return null;
      }
      StringTokenizer tokenizer = new StringTokenizer(styles, ";");
      while (tokenizer.hasMoreTokens()) {
         String style = tokenizer.nextToken();
         int index = style.indexOf(':');
         if (index >= 0 && style.substring(0, index).trim().equals(property)) {
            String value = style.substring(index + 1).trim();
            if (!value.isEmpty() && !value.equals(INHERIT)) {
               return value;
            }
         }
      }
      return null;
   }

   /**
    * Apply visibility from an element node to a JavaFX node.
    *
    * @param node the JavaFX node
    * @param elementNode the element node
    * @return true if the node should remain visible
    */
   public static boolean setVisibility(Node node, ElementNode elementNode) {
      if (elementNode instanceof XMLNode) {
         XMLNode xmlNode = (XMLNode) elementNode;
         if (NativeInheritance.hasAttribute(xmlNode, VISIBILITY)) {
            String visibilityS = NativeInheritance.getAttributeValue(xmlNode, VISIBILITY);
            boolean visible = ParserUtils.parseVisibility(visibilityS);
            node.setVisible(visible);
            return visible;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   /**
    * Apply opacity, fill opacity and stroke opacity attributes to a node.
    *
    * @param node the JavaFX node
    * @param elementNode the element node
    */
   public static void setOpacity(Node node, ElementNode elementNode) {
      setOpacity(node, elementNode, null);
   }

   /**
    * Apply opacity, fill opacity and stroke opacity attributes to a node. The fill and stroke opacity
    * attributes are natively inherited, and are skipped when the style declaration of the node or one
    * of the style class rules of the node already sets the property, so that an attribute value cannot
    * multiply a value coming from a style. A declaration set to inherit applies the attribute,
    * whatever the class rules say: the value resolved from the parent node is in it.
    * A style or a class rule copied from an ancestor does not skip the attribute: the inherited value
    * is resolved into the attribute by
    * {@link #propagateStyleAttributes(XMLNode, XMLNode, LoaderContext)}.
    *
    * @param node the JavaFX node
    * @param elementNode the element node
    * @param context the loader context, may be null
    */
   public static void setOpacity(Node node, ElementNode elementNode, LoaderContext context) {
      if (elementNode instanceof XMLNode) {
         XMLNode xmlNode = (XMLNode) elementNode;
         if (xmlNode.hasAttribute(OPACITY)) {
            String opacityS = xmlNode.getAttributeValue(OPACITY);
            double opacity = ParserUtils.parseOpacity(opacityS);
            if (opacity >= 0) {
               node.setOpacity(opacity);
            }
         }
         if (node instanceof Shape) {
            String ownStyles = getOwnStyleAttributeValue(xmlNode);
            if (styleInherits(ownStyles, FILL_OPACITY)
               || (!styleSetsProperty(ownStyles, FILL_OPACITY) && !classSetsProperty(xmlNode, context, FILL_OPACITY))) {
               String fillOpacityS = NativeInheritance.getAttributeValue(xmlNode, FILL_OPACITY);
               if (fillOpacityS != null) {
                  double fillOpacity = ParserUtils.parseOpacity(fillOpacityS);
                  if (fillOpacity >= 0) {
                     ParserUtils.setFillOpacity(node, fillOpacity);
                  }
               }
            }
            if (styleInherits(ownStyles, STROKE_OPACITY)
               || (!styleSetsProperty(ownStyles, STROKE_OPACITY) && !classSetsProperty(xmlNode, context, STROKE_OPACITY))) {
               String strokeOpacityS = NativeInheritance.getAttributeValue(xmlNode, STROKE_OPACITY);
               if (strokeOpacityS != null) {
                  double strokeOpacity = ParserUtils.parseOpacity(strokeOpacityS);
                  if (strokeOpacity >= 0) {
                     ParserUtils.setStrokeOpacity(node, strokeOpacity);
                  }
               }
            }
         }
      }
   }

   /**
    * Return true if a style declaration sets a property. A declaration whose value is inherit does
    * not set the property: the value is inherited.
    *
    * @param styles the style declaration, may be null
    * @param property the property name
    * @return true if the style sets the property
    */
   private static boolean styleSetsProperty(String styles, String property) {
      if (styles == null) {
         return false;
      }
      StringTokenizer tokenizer = new StringTokenizer(styles, ";");
      while (tokenizer.hasMoreTokens()) {
         String style = tokenizer.nextToken();
         int index = style.indexOf(':');
         if (index >= 0 && style.substring(0, index).trim().equals(property)) {
            String value = style.substring(index + 1).trim();
            if (!value.equals(INHERIT)) {
               return true;
            }
         }
      }
      return false;
   }

   /**
    * Return true if a style declaration sets a property to inherit. Such a declaration has the
    * highest precedence: the value is the one resolved from the parent node, whatever the
    * attribute or the class rules of the node say.
    *
    * @param styles the style declaration, may be null
    * @param property the property name
    * @return true if the style declares the property as inherit
    */
   private static boolean styleInherits(String styles, String property) {
      if (styles == null) {
         return false;
      }
      StringTokenizer tokenizer = new StringTokenizer(styles, ";");
      while (tokenizer.hasMoreTokens()) {
         String style = tokenizer.nextToken();
         int index = style.indexOf(':');
         if (index >= 0 && style.substring(0, index).trim().equals(property)) {
            String value = style.substring(index + 1).trim();
            if (value.equals(INHERIT)) {
               return true;
            }
         }
      }
      return false;
   }

   /**
    * Return true if a style class rule of the node sets a property. As in
    * {@link org.girod.javafx.svgimage.xml.builders.SVGStyleBuilder}, the default style class of a node
    * without a class attribute is its tag name. A class attribute copied from the parent node is an
    * inherited value, not a declaration of the node: it does not set a property of the node.
    *
    * @param xmlNode the XML node
    * @param context the loader context, may be null
    * @param property the property name
    * @return true if a class rule of the node sets the property
    */
   private static boolean classSetsProperty(XMLNode xmlNode, LoaderContext context, String property) {
      if (context == null || context.svgStyle == null) {
         return false;
      }
      Styles svgStyle = context.svgStyle;
      if (xmlNode.hasAttribute(CLASS)) {
         if (xmlNode.isAttributeCopied(CLASS)) {
            return false;
         }
         StringTokenizer tokenizer = new StringTokenizer(xmlNode.getAttributeValue(CLASS), " ");
         while (tokenizer.hasMoreTokens()) {
            String styleClass = tokenizer.nextToken();
            if (svgStyle.hasRule(styleClass) && svgStyle.getRule(styleClass).getProperties().containsKey(property)) {
               return true;
            }
         }
      } else {
         String styleClass = xmlNode.getName();
         if (svgStyle.hasRule(styleClass) && svgStyle.getRule(styleClass).getProperties().containsKey(property)) {
            return true;
         }
      }
      return false;
   }

   /**
    * Parse the viewport from the root SVG node.
    *
    * @param dpi the dpi
    * @param xmlNode the SVG root node
    * @param isNested true if the viewport is nested
    * @return the viewport
    */
   public static Viewport parseViewport(double dpi, XMLNode xmlNode, boolean isNested) {
      // note: this is slightly incorrect. see http://tutorials.jenkov.com/svg/svg-viewport-view-box.html
      double viewboxX = 0;
      double viewboxY = 0;
      double width = 0;
      double height = 0;
      double viewboxWidth = 0;
      double viewboxHeight = 0;
      boolean hasWidthAndHeight = false;
      if (xmlNode.hasAttribute(VIEWBOX)) {
         String box = xmlNode.getAttributeValue(VIEWBOX);
         StringTokenizer tok = new StringTokenizer(box, " ,");
         if (tok.countTokens() >= 4) {
            viewboxX = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
            viewboxY = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
            viewboxWidth = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
            viewboxHeight = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
         }
      }
      if (xmlNode.hasAttribute(WIDTH) && xmlNode.hasAttribute(HEIGHT)) {
         String widthS = xmlNode.getAttributeValue(WIDTH);
         width = ParserUtils.parseDoubleSizeProtected(dpi, widthS);
         String heightS = xmlNode.getAttributeValue(HEIGHT);
         height = ParserUtils.parseDoubleSizeProtected(dpi, heightS);
         if (ParserUtils.isPercent(xmlNode, WIDTH)) {
            width = viewboxWidth * width / 100;
         }
         if (ParserUtils.isPercent(xmlNode, HEIGHT)) {
            height = viewboxHeight * height / 100;
         }
         hasWidthAndHeight = true;
      }
      Viewport theViewport;
      if (hasWidthAndHeight) {
         theViewport = new Viewport(dpi, width, height);
      } else {
         theViewport = new Viewport(dpi);
      }
      if (xmlNode.hasAttribute(PRESERVE_ASPECT_RATIO)) {
         boolean preserve = ParserUtils.getPreserveAspectRatio(xmlNode.getAttributeValue(PRESERVE_ASPECT_RATIO));
         theViewport.setPreserveAspectRatio(preserve);
      }
      if (xmlNode.hasAttribute(X) || xmlNode.hasAttribute(Y)) {
         double x = 0;
         double y = 0;
         if (xmlNode.hasAttribute(X)) {
            String xS = xmlNode.getAttributeValue(X);
            x = ParserUtils.parseDoubleSizeProtected(dpi, xS);
         }
         if (xmlNode.hasAttribute(Y)) {
            String yS = xmlNode.getAttributeValue(Y);
            y = ParserUtils.parseDoubleSizeProtected(dpi, yS);
         }
         theViewport.setPosition(x, y);
      }
      theViewport.setViewbox(viewboxX, viewboxY, viewboxWidth, viewboxHeight);
      return theViewport;
   }

   /**
    * Return true if the aspect ratio is preserved. It corresponds to a value different from NONE.
    *
    * @param value the attribute value
    * @return true if the aspect ratio is preserved
    */
   public static boolean getPreserveAspectRatio(String value) {
      if (!value.contains(" ")) {
         return !value.equals(NONE);
      } else {
         StringTokenizer tok = new StringTokenizer(value, " ");
         return !tok.nextToken().equals(NONE);
      }
   }

   /**
    * Parse a viewbox from width/height and viewBox attributes.
    *
    * @param xmlNode the XML node
    * @param viewport the viewport
    * @return the viewbox, or null if not available
    */
   public static Viewbox parseViewbox(XMLNode xmlNode, Viewport viewport) {
      if (xmlNode.hasAttribute(WIDTH) && xmlNode.hasAttribute(HEIGHT)) {
         double dpi = viewport.getDPI();
         double width = xmlNode.getLengthValue(WIDTH, viewport, 0);
         double height = xmlNode.getLengthValue(HEIGHT, viewport, 0);
         if (xmlNode.hasAttribute(VIEWBOX)) {
            String box = xmlNode.getAttributeValue(VIEWBOX);
            StringTokenizer tok = new StringTokenizer(box, " ,");
            if (tok.countTokens() >= 4) {
               double viewboxX = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
               double viewboxY = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
               double viewboxWidth = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
               double viewboxHeight = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
               Viewbox theViewbox = new Viewbox(width, height);
               theViewbox.setViewbox(viewboxX, viewboxY, viewboxWidth, viewboxHeight);
               return theViewbox;
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   /**
    * Parse a marker viewbox from marker attributes.
    *
    * @param xmlNode the XML node
    * @param viewport the viewport
    * @return the marker viewbox, or null if not available
    */
   public static Viewbox parseMarkerViewbox(XMLNode xmlNode, Viewport viewport) {
      if (xmlNode.hasAttribute(MARKER_WIDTH) && xmlNode.hasAttribute(MARKER_HEIGHT)) {
         double dpi = viewport.getDPI();
         double width = xmlNode.getLengthValue(MARKER_WIDTH, viewport, 0);
         double height = xmlNode.getLengthValue(MARKER_HEIGHT, viewport, 0);
         if (xmlNode.hasAttribute(VIEWBOX)) {
            String box = xmlNode.getAttributeValue(VIEWBOX);
            StringTokenizer tok = new StringTokenizer(box, " ,");
            if (tok.countTokens() >= 4) {
               double viewboxX = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
               double viewboxY = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
               double viewboxWidth = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
               double viewboxHeight = ParserUtils.parseDoubleSizeProtected(dpi, tok.nextToken());
               Viewbox theViewbox = new Viewbox(width, height);
               theViewbox.setViewbox(viewboxX, viewboxY, viewboxWidth, viewboxHeight);
               return theViewbox;
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   /**
    * Return true if the attribute value is expressed as a percent.
    *
    * @param xmlNode the XML node
    * @param attrname the attribute name
    * @return true if a percent value is defined
    */
   public static boolean isPercent(XMLNode xmlNode, String attrname) {
      if (xmlNode.hasAttribute(attrname)) {
         String value = xmlNode.getAttributeValue(attrname);
         return value.endsWith("%");
      } else {
         return true;
      }
   }

   /**
    * Wrap a node into a list when non-null.
    *
    * @param node the node
    * @return a list containing the node, or null if node is null
    */
   public static List<Node> createNodeList(Node node) {
      if (node == null) {
         return null;
      }
      List<Node> list = new ArrayList<>(1);
      list.add(node);
      return list;
   }
}
